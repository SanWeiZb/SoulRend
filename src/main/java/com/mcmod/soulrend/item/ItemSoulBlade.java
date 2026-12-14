package com.mcmod.soulrend.item;

import com.mcmod.soulrend.ModConfig;
import com.mcmod.soulrend.ModItems;
import com.mcmod.soulrend.SoulData;
import com.mcmod.soulrend.SoulMath;
import com.mcmod.soulrend.SoulRendMod;
import com.mcmod.soulrend.SoulTabs;
import com.mcmod.soulrend.network.MessageSoulSync;
import java.util.List;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.EntityDamageSource;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/**
 * The signature weapon of the mod. It has diamond-tier base stats (the sword
 * material is EMERALD, which is Forge/MCP's diamond material) and grows
 * stronger as souls accumulate in its NBT.
 */
public class ItemSoulBlade extends ItemSword {
    public ItemSoulBlade() {
        super(Item.ToolMaterial.EMERALD);
        this.setMaxDamage(1600);
        this.setCreativeTab(SoulTabs.TAB);
    }

    @Override
    public boolean hitEntity(ItemStack stack, EntityLivingBase target, EntityLivingBase attacker) {
        boolean result = super.hitEntity(stack, target, attacker);
        if (attacker != null && !attacker.worldObj.isRemote) {
            int souls = SoulData.getSouls(stack);
            if (souls >= ModConfig.IGNITE_SOUL_THRESHOLD && !target.isImmuneToFire()) {
                target.setFire(ModConfig.IGNITE_SECONDS);
            }
            if (souls >= ModConfig.LIFESTEAL_SOUL_THRESHOLD && attacker.getHealth() < attacker.getMaxHealth()) {
                attacker.heal(ModConfig.LIFESTEAL_HEAL);
            }
        }
        return result;
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World worldIn, EntityPlayer playerIn) {
        if (!playerIn.isSneaking()) {
            // Keep the vanilla sword blocking behaviour on a normal right click.
            return super.onItemRightClick(stack, worldIn, playerIn);
        }
        if (worldIn.isRemote) {
            return stack;
        }

        int souls = SoulData.getSouls(stack);
        if (souls < ModConfig.NOVA_SOUL_COST) {
            playerIn.addChatMessage(new ChatComponentText(StatCollector.translateToLocalFormatted(
                    "chat.soulrend.nova_not_enough", ModConfig.NOVA_SOUL_COST)));
            worldIn.playSoundAtEntity(playerIn, "random.click", 0.5F, 0.6F);
            return stack;
        }

        long now = worldIn.getTotalWorldTime();
        long readyAt = SoulData.getNovaReadyAt(stack);
        if (now < readyAt) {
            float seconds = (readyAt - now) / 20.0F;
            playerIn.addChatMessage(new ChatComponentText(StatCollector.translateToLocalFormatted(
                    "chat.soulrend.nova_cooldown", String.format("%.1f", seconds))));
            worldIn.playSoundAtEntity(playerIn, "random.click", 0.5F, 0.6F);
            return stack;
        }

        SoulData.consumeSouls(stack, ModConfig.NOVA_SOUL_COST);
        SoulData.setNovaReadyAt(stack, now + ModConfig.NOVA_COOLDOWN_TICKS);

        double radius = ModConfig.NOVA_RADIUS;
        AxisAlignedBB area = playerIn.getEntityBoundingBox().expand(radius, radius, radius);
        List<EntityLivingBase> targets = worldIn.getEntitiesWithinAABB(EntityLivingBase.class, area);
        DamageSource nova = new EntityDamageSource("soulrend.nova", playerIn);

        for (EntityLivingBase target : targets) {
            if (target == playerIn || !target.isEntityAlive()) {
                continue;
            }
            if (!target.isCreatureType(EnumCreatureType.MONSTER, false)) {
                continue;
            }

            double dx = target.posX - playerIn.posX;
            double dz = target.posZ - playerIn.posZ;
            double distance = Math.sqrt(dx * dx + dz * dz);
            if (distance < 0.001D) {
                distance = 1.0D;
            }

            target.attackEntityFrom(nova, ModConfig.NOVA_DAMAGE);
            target.motionX += dx / distance * 0.7D;
            target.motionY += 0.35D;
            target.motionZ += dz / distance * 0.7D;
            target.velocityChanged = true;

            for (int i = 0; i < 5; i++) {
                worldIn.spawnParticle(EnumParticleTypes.PORTAL,
                        target.posX + (worldIn.rand.nextDouble() - 0.5D) * 1.2D,
                        target.posY + 0.5D + worldIn.rand.nextDouble() * 0.5D,
                        target.posZ + (worldIn.rand.nextDouble() - 0.5D) * 1.2D,
                        0.0D, 0.05D, 0.0D);
            }
        }

        for (int i = 0; i < 48; i++) {
            double angle = worldIn.rand.nextDouble() * Math.PI * 2.0D;
            double distance = radius * (0.35D + worldIn.rand.nextDouble() * 0.65D);
            worldIn.spawnParticle(EnumParticleTypes.CRIT_MAGIC,
                    playerIn.posX + Math.cos(angle) * distance,
                    playerIn.posY + 0.2D + worldIn.rand.nextDouble() * 1.6D,
                    playerIn.posZ + Math.sin(angle) * distance,
                    0.0D, 0.08D, 0.0D);
        }

        worldIn.playSoundEffect(playerIn.posX, playerIn.posY, playerIn.posZ, "mob.wither.spawn", 0.6F, 1.4F);
        worldIn.playSoundEffect(playerIn.posX, playerIn.posY, playerIn.posZ, "random.explode", 0.35F, 1.3F);
        playerIn.addChatMessage(new ChatComponentText(StatCollector.translateToLocalFormatted(
                "chat.soulrend.nova_cast", ModConfig.NOVA_SOUL_COST, SoulData.getSouls(stack),
                ModConfig.SOUL_CAP)));

        if (playerIn instanceof EntityPlayerMP) {
            SoulRendMod.NETWORK.sendTo(new MessageSoulSync(SoulData.getSouls(stack),
                    playerIn.inventory.currentItem), (EntityPlayerMP) playerIn);
        }
        return stack;
    }

    @Override
    public boolean getIsRepairable(ItemStack toRepair, ItemStack repair) {
        return repair != null && repair.getItem() == ModItems.soulShard;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean hasEffect(ItemStack stack) {
        return SoulData.getSouls(stack) >= ModConfig.SOUL_CAP || super.hasEffect(stack);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer playerIn, List<String> tooltip, boolean advanced) {
        int souls = SoulData.getSouls(stack);
        tooltip.add(EnumChatFormatting.AQUA + StatCollector.translateToLocalFormatted(
                "tooltip.soulrend.soul_blade.souls", souls, ModConfig.SOUL_CAP));
        tooltip.add(EnumChatFormatting.GRAY + StatCollector.translateToLocalFormatted(
                "tooltip.soulrend.soul_blade.bonus",
                SoulMath.bonusDamage(souls, ModConfig.BONUS_DAMAGE_PER_SOUL, ModConfig.SOUL_CAP)));

        if (souls >= ModConfig.LIFESTEAL_SOUL_THRESHOLD) {
            tooltip.add(EnumChatFormatting.LIGHT_PURPLE + StatCollector.translateToLocal(
                    "tooltip.soulrend.soul_blade.lifesteal"));
        } else {
            tooltip.add(EnumChatFormatting.DARK_GRAY + StatCollector.translateToLocalFormatted(
                    "tooltip.soulrend.soul_blade.lifesteal_locked", ModConfig.LIFESTEAL_SOUL_THRESHOLD));
        }

        if (souls >= ModConfig.IGNITE_SOUL_THRESHOLD) {
            tooltip.add(EnumChatFormatting.LIGHT_PURPLE + StatCollector.translateToLocal(
                    "tooltip.soulrend.soul_blade.ignite"));
        } else {
            tooltip.add(EnumChatFormatting.DARK_GRAY + StatCollector.translateToLocalFormatted(
                    "tooltip.soulrend.soul_blade.ignite_locked", ModConfig.IGNITE_SOUL_THRESHOLD));
        }

        if (souls >= ModConfig.NOVA_SOUL_COST) {
            tooltip.add(EnumChatFormatting.GRAY + StatCollector.translateToLocalFormatted(
                    "tooltip.soulrend.soul_blade.nova", ModConfig.NOVA_SOUL_COST));
        } else {
            tooltip.add(EnumChatFormatting.DARK_GRAY + StatCollector.translateToLocalFormatted(
                    "tooltip.soulrend.soul_blade.nova_locked", ModConfig.NOVA_SOUL_COST));
        }
    }
}
