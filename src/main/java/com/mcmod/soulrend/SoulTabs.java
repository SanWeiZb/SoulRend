package com.mcmod.soulrend;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public final class SoulTabs {
    public static final CreativeTabs TAB = new CreativeTabs("soulrend") {
        @Override
        @SideOnly(Side.CLIENT)
        public Item getTabIconItem() {
            return ModItems.soulBlade;
        }
    };

    private SoulTabs() {
    }
}
