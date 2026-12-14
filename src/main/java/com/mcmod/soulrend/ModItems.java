package com.mcmod.soulrend;

import com.mcmod.soulrend.item.ItemSoulBlade;
import com.mcmod.soulrend.item.ItemSoulShard;
import com.mcmod.soulrend.item.ItemSoulfireCharge;
import net.minecraft.item.Item;
import net.minecraftforge.fml.common.registry.GameRegistry;

public final class ModItems {
    public static Item soulShard;
    public static Item soulBlade;
    public static Item soulfireCharge;

    private ModItems() {
    }

    public static void register() {
        soulShard = new ItemSoulShard()
                .setUnlocalizedName("soulrend.soul_shard")
                .setRegistryName(SoulRendMod.MODID, "soul_shard");
        GameRegistry.registerItem(soulShard);

        soulBlade = new ItemSoulBlade()
                .setUnlocalizedName("soulrend.soul_blade")
                .setRegistryName(SoulRendMod.MODID, "soul_blade");
        GameRegistry.registerItem(soulBlade);

        soulfireCharge = new ItemSoulfireCharge()
                .setUnlocalizedName("soulrend.soulfire_charge")
                .setRegistryName(SoulRendMod.MODID, "soulfire_charge");
        GameRegistry.registerItem(soulfireCharge);
    }
}
