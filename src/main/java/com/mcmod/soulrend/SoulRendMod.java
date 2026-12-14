package com.mcmod.soulrend;

import com.mcmod.soulrend.event.SoulEventHandler;
import com.mcmod.soulrend.network.MessageSoulSync;
import com.mcmod.soulrend.proxy.CommonProxy;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(modid = SoulRendMod.MODID, name = SoulRendMod.NAME, version = SoulRendMod.VERSION)
public class SoulRendMod {
    public static final String MODID = "soulrend";
    public static final String NAME = "SoulRend";
    public static final String VERSION = "1.0.0";

    @SidedProxy(clientSide = "com.mcmod.soulrend.proxy.ClientProxy",
            serverSide = "com.mcmod.soulrend.proxy.CommonProxy")
    public static CommonProxy proxy;

    public static SimpleNetworkWrapper NETWORK;
    private static final Logger LOGGER = LogManager.getLogger(MODID);

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        ModConfig.load(event.getSuggestedConfigurationFile());

        NETWORK = NetworkRegistry.INSTANCE.newSimpleChannel(MODID);
        NETWORK.registerMessage(MessageSoulSync.Handler.class, MessageSoulSync.class, 0, Side.CLIENT);

        ModItems.register();
        ModBlocks.register();
        SoulRecipes.register();
        MinecraftForge.EVENT_BUS.register(new SoulEventHandler());
        proxy.preInit(event);
        LOGGER.info("SoulRend {} pre-initialised.", VERSION);
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        proxy.init(event);
    }
}
