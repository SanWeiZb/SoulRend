package com.mcmod.soulrend;

import com.mcmod.soulrend.block.BlockSoulCrystal;
import com.mcmod.soulrend.block.BlockSoulLamp;
import net.minecraft.block.Block;
import net.minecraftforge.fml.common.registry.GameRegistry;

public final class ModBlocks {
    public static Block soulCrystal;
    public static Block soulLamp;

    private ModBlocks() {
    }

    public static void register() {
        soulCrystal = new BlockSoulCrystal()
                .setUnlocalizedName("soulrend.soul_crystal_block")
                .setRegistryName(SoulRendMod.MODID, "soul_crystal_block");
        GameRegistry.registerBlock(soulCrystal);

        soulLamp = new BlockSoulLamp()
                .setUnlocalizedName("soulrend.soul_lamp")
                .setRegistryName(SoulRendMod.MODID, "soul_lamp");
        GameRegistry.registerBlock(soulLamp);
    }
}
