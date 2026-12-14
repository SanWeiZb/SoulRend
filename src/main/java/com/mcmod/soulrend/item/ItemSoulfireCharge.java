package com.mcmod.soulrend.item;

import com.mcmod.soulrend.SoulTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntitySmallFireball;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

/**
 * Throws a small fireball. Terrain damage follows the vanilla mobGriefing
 * gamerule, because the projectile is a regular EntitySmallFireball.
 */
public class ItemSoulfireCharge extends Item {
    public ItemSoulfireCharge() {
        this.setMaxStackSize(16);
        this.setCreativeTab(SoulTabs.TAB);
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World worldIn, EntityPlayer playerIn) {
        worldIn.playSoundAtEntity(playerIn, "mob.ghast.fireball", 0.7F, 1.0F + itemRand.nextFloat() * 0.2F);

        if (!worldIn.isRemote) {
            Vec3 look = playerIn.getLookVec();
            EntitySmallFireball fireball = new EntitySmallFireball(worldIn, playerIn,
                    look.xCoord, look.yCoord, look.zCoord);
            double spawnX = playerIn.posX + look.xCoord * 0.6D;
            double spawnY = playerIn.posY + playerIn.getEyeHeight() - 0.1D + look.yCoord * 0.3D;
            double spawnZ = playerIn.posZ + look.zCoord * 0.6D;
            fireball.setPosition(spawnX, spawnY, spawnZ);
            worldIn.spawnEntityInWorld(fireball);

            if (!playerIn.capabilities.isCreativeMode) {
                --stack.stackSize;
            }
        }
        return stack;
    }
}
