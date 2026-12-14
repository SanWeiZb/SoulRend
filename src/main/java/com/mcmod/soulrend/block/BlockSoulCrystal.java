package com.mcmod.soulrend.block;

import com.mcmod.soulrend.SoulTabs;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;

public class BlockSoulCrystal extends Block {
    public BlockSoulCrystal() {
        super(Material.rock);
        this.setHardness(3.0F);
        this.setResistance(5.0F);
        this.setStepSound(Block.soundTypeStone);
        this.setHarvestLevel("pickaxe", 2);
        this.setCreativeTab(SoulTabs.TAB);
    }
}
