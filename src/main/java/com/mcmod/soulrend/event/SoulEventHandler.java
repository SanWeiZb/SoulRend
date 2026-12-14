package com.mcmod.soulrend.event;

import com.mcmod.soulrend.ModConfig;
import com.mcmod.soulrend.ModItems;
import com.mcmod.soulrend.SoulData;
import com.mcmod.soulrend.SoulMath;
import com.mcmod.soulrend.SoulRendMod;
import com.mcmod.soulrend.item.ItemSoulBlade;
import com.mcmod.soulrend.network.MessageSoulSync;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class SoulEventHandler {
    @SubscribeEvent
    public void onLivingDeath(LivingDeathEvent event) {
        EntityLivingBase victim = event.entityLiving;
        if (victim == null || victim.worldObj == null || victim.worldObj.isRemote) {
            return;
        }
        if (!victim.isCreatureType(EnumCreatureType.MONSTER, false)) {
            return;
        }

        Entity killer = event.source == null ? null : event.source.getEntity();
        if (!(killer instanceof EntityPlayer)) {
            return;
        }
        EntityPlayer player = (EntityPlayer) killer;
        ItemStack held = player.getHeldItem();
        if (held == null || !(held.getItem() instanceof ItemSoulBlade)) {
            return;
        }

        int gained = SoulData.addSouls(held, ModConfig.SOUL_GAIN_PER_KILL);
        if (gained <= 0) {
            return;
        }

        if (player instanceof EntityPlayerMP) {
            SoulRendMod.NETWORK.sendTo(new MessageSoulSync(SoulData.getSouls(held), player.inventory.currentItem),
                    (EntityPlayerMP) player);
        }

        World world = victim.worldObj;
        world.playSoundEffect(victim.posX, victim.posY, victim.posZ, "random.orb",
                0.35F, 0.7F + world.rand.nextFloat() * 0.6F);
        for (int i = 0; i < 8; i++) {
            world.spawnParticle(EnumParticleTypes.PORTAL,
                    victim.posX + (world.rand.nextDouble() - 0.5D) * 1.2D,
                    victim.posY + world.rand.nextDouble() * (double) victim.height,
                    victim.posZ + (world.rand.nextDouble() - 0.5D) * 1.2D,
                    0.0D, 0.05D, 0.0D);
        }
    }

    @SubscribeEvent
    public void onLivingHurt(LivingHurtEvent event) {
        EntityLivingBase victim = event.entityLiving;
        if (victim == null || victim.worldObj == null || victim.worldObj.isRemote) {
            return;
        }
        if (event.source == null || !"player".equals(event.source.damageType)) {
            return;
        }
        Entity attacker = event.source.getEntity();
        if (!(attacker instanceof EntityPlayer)) {
            return;
        }
        EntityPlayer player = (EntityPlayer) attacker;
        ItemStack held = player.getHeldItem();
        if (held == null || !(held.getItem() instanceof ItemSoulBlade)) {
            return;
        }
        int souls = SoulData.getSouls(held);
        float bonus = (float) SoulMath.bonusDamage(souls, ModConfig.BONUS_DAMAGE_PER_SOUL, ModConfig.SOUL_CAP);
        if (bonus > 0.0F) {
            event.ammount += bonus;
        }
    }

    @SubscribeEvent
    public void onLivingDrops(LivingDropsEvent event) {
        EntityLivingBase victim = event.entityLiving;
        if (victim == null || victim.worldObj == null || victim.worldObj.isRemote) {
            return;
        }
        if (!victim.isCreatureType(EnumCreatureType.MONSTER, false)) {
            return;
        }

        double chance = SoulMath.dropChance(ModConfig.SHARD_DROP_CHANCE,
                ModConfig.SHARD_DROP_LOOTING_BONUS, event.lootingLevel);
        if (victim.worldObj.rand.nextDouble() >= chance) {
            return;
        }

        EntityItem drop = new EntityItem(victim.worldObj, victim.posX, victim.posY, victim.posZ,
                new ItemStack(ModItems.soulShard));
        drop.setDefaultPickupDelay();
        event.drops.add(drop);
    }
}
