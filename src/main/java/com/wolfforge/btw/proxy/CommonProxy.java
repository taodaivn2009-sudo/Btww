package com.wolfforge.btw.proxy;

import com.wolfforge.btw.BtwForgeMod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

import java.lang.reflect.Method;

public class CommonProxy {
    public void preInit(FMLPreInitializationEvent event) {
        bootstrapServerModulesIfPresent();
    }

    public void init(FMLInitializationEvent event) {}

    public void postInit(FMLPostInitializationEvent event) {}

    private void bootstrapServerModulesIfPresent() {
        try {
            Class<?> bootstrap = Class.forName("com.wolfforge.btw.server.ServerModuleBootstrap");
            Method registerMethod = bootstrap.getMethod("registerAll");
            registerMethod.invoke(null);
            BtwForgeMod.LOGGER.info("[{}] Server-Full gameplay engines registered.", BtwForgeMod.MOD_NAME);
        } catch (ClassNotFoundException ignored) {
            BtwForgeMod.LOGGER.info("[{}] Running in Client-Slim distribution.", BtwForgeMod.MOD_NAME);
        } catch (Exception ex) {
            BtwForgeMod.LOGGER.error("Failed to initialize ServerModuleBootstrap", ex);
        }
    }
}
