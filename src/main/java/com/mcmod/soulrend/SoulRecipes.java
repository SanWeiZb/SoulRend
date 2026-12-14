package com.mcmod.soulrend;

import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.registry.GameRegistry;
import net.minecraftforge.oredict.OreDictionary;

public final class SoulRecipes {
    private SoulRecipes() {
    }

    public static void register() {
        // Upgrade a diamond sword with four Soul Shards.
        GameRegistry.addShapelessRecipe(new ItemStack(ModItems.soulBlade),
                new ItemStack(Items.diamond_sword, 1, OreDictionary.WILDCARD_VALUE),
                new ItemStack(ModItems.soulShard, 4));

        // Two Soulfire Charges from a shard, blaze powder and gunpowder.
        GameRegistry.addShapelessRecipe(new ItemStack(ModItems.soulfireCharge, 2),
                new ItemStack(ModItems.soulShard), new ItemStack(Items.blaze_powder),
                new ItemStack(Items.gunpowder));

        // Nine shards compress into a decorative storage block and back.
        GameRegistry.addShapedRecipe(new ItemStack(ModBlocks.soulCrystal),
                "SSS", "SSS", "SSS", 'S', ModItems.soulShard);
        GameRegistry.addShapelessRecipe(new ItemStack(ModItems.soulShard, 9),
                new ItemStack(ModBlocks.soulCrystal));

        // A lamp: four shards around glowstone dust.
        GameRegistry.addShapedRecipe(new ItemStack(ModBlocks.soulLamp),
                " S ", "SGS", " S ", 'S', ModItems.soulShard, 'G', Items.glowstone_dust);
    }
}
