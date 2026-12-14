package com.mcmod.soulrend.item;

import com.mcmod.soulrend.SoulTabs;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class ItemSoulShard extends Item {
    public ItemSoulShard() {
        this.setCreativeTab(SoulTabs.TAB);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer playerIn, List<String> tooltip, boolean advanced) {
        tooltip.add(EnumChatFormatting.DARK_AQUA + StatCollector.translateToLocal("tooltip.soulrend.soul_shard"));
    }
}
