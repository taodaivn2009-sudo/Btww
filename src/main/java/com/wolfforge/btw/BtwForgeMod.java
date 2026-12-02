package com.wolfforge.btw;

import com.wolfforge.btw.common.BtwConfig;
import com.wolfforge.btw.gui.BtwGuiHandler;
import com.wolfforge.btw.network.BtwNetwork;
import com.wolfforge.btw.proxy.CommonProxy;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(
    modid = BtwForgeMod.MOD_ID,
    name = BtwForgeMod.MOD_NAME,
    version = BtwForgeMod.VERSION,
    acceptedMinecraftVersions = "[1.12.2]"
)
public class BtwForgeMod {
    public static final String MOD_ID = "wolfforge";
    public static final String MOD_NAME = "WolfForge BTW 1.12.2";
    public static final String VERSION = "2.0.0";

    public static final Logger LOGGER = LogManager.getLogger(MOD_ID);

    @Mod.Instance(MOD_ID)
    public static BtwForgeMod instance;

    @SidedProxy(
        clientSide = "com.wolfforge.btw.proxy.ClientProxy",
        serverSide = "com.wolfforge.btw.proxy.CommonProxy"
    )
    public static CommonProxy proxy;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        BtwConfig.load(event.getSuggestedConfigurationFile());
        BtwNetwork.registerPackets();
        proxy.preInit(event);
        LOGGER.info("[{}] v{} Pre-init complete.", MOD_NAME, VERSION);
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        NetworkRegistry.INSTANCE.registerGuiHandler(instance, new BtwGuiHandler());
        proxy.init(event);
    }

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        proxy.postInit(event);
    }
}
