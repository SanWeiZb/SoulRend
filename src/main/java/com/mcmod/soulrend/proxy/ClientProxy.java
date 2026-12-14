package com.mcmod.soulrend.proxy;

import com.mcmod.soulrend.ModBlocks;
import com.mcmod.soulrend.ModItems;
import com.mcmod.soulrend.SoulData;
import com.mcmod.soulrend.SoulRendMod;
import com.mcmod.soulrend.item.ItemSoulBlade;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class ClientProxy extends CommonProxy {
    @Override
    public void preInit(FMLPreInitializationEvent event) {
        registerModel(ModItems.soulShard, "soul_shard");
        registerModel(ModItems.soulBlade, "soul_blade");
        registerModel(ModItems.soulfireCharge, "soulfire_charge");
        registerModel(Item.getItemFromBlock(ModBlocks.soulCrystal), "soul_crystal_block");
        registerModel(Item.getItemFromBlock(ModBlocks.soulLamp), "soul_lamp");
    }

    @Override
    public void handleSoulSync(final int souls, final int slot) {
        Minecraft.getMinecraft().addScheduledTask(new Runnable() {
            @Override
            public void run() {
                EntityPlayer player = Minecraft.getMinecraft().thePlayer;
                if (player == null) {
                    return;
                }
                ItemStack stack = player.inventory.getStackInSlot(slot);
                if (stack != null && stack.getItem() instanceof ItemSoulBlade) {
                    SoulData.setSouls(stack, souls);
                }
            }
        });
    }

    private void registerModel(Item item, String name) {
        ModelLoader.setCustomModelResourceLocation(item, 0,
                new ModelResourceLocation(SoulRendMod.MODID + ":" + name, "inventory"));
    }
}
