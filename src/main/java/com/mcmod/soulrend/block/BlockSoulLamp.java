package com.mcmod.soulrend.block;

import com.mcmod.soulrend.SoulTabs;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;

public class BlockSoulLamp extends Block {
    public BlockSoulLamp() {
        super(Material.rock);
        this.setHardness(0.5F);
        this.setResistance(2.0F);
        this.setStepSound(Block.soundTypeGlass);
        this.setLightLevel(1.0F);
        this.setHarvestLevel("pickaxe", 0);
        this.setCreativeTab(SoulTabs.TAB);
    }
}
