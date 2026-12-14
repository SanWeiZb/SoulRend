package com.mcmod.soulrend.proxy;

import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

public class CommonProxy {
    public void preInit(FMLPreInitializationEvent event) {
    }

    public void init(FMLInitializationEvent event) {
    }

    /** Client-only implementation lives in {@link ClientProxy}. */
    public void handleSoulSync(int souls, int slot) {
    }
}
