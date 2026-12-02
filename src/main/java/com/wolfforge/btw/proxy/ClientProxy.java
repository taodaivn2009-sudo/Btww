package com.wolfforge.btw.proxy;

import com.wolfforge.btw.client.ClientModelRegistrar;
import com.wolfforge.btw.client.HudPenaltyOverlay;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

public class ClientProxy extends CommonProxy {
    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        MinecraftForge.EVENT_BUS.register(new ClientModelRegistrar());
        MinecraftForge.EVENT_BUS.register(new HudPenaltyOverlay());
    }
}
