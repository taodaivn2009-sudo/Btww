package com.wolfforge.btw.proxy;

import com.wolfforge.btw.block.TileBellows;
import com.wolfforge.btw.block.TileBtwProcessor;
import com.wolfforge.btw.block.TileMechanicalAxle;
import com.wolfforge.btw.block.TileWaterWheelAnchor;
import com.wolfforge.btw.block.TileWindmillAnchor;
import com.wolfforge.btw.client.ClientModelRegistrar;
import com.wolfforge.btw.client.HudPenaltyOverlay;
import com.wolfforge.btw.client.RenderAxleTesr;
import com.wolfforge.btw.client.RenderBellowsTesr;
import com.wolfforge.btw.client.RenderProcessorContentsTesr;
import com.wolfforge.btw.client.RenderWaterWheelTesr;
import com.wolfforge.btw.client.RenderWindmillTesr;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

public class ClientProxy extends CommonProxy {
    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        MinecraftForge.EVENT_BUS.register(new ClientModelRegistrar());
        MinecraftForge.EVENT_BUS.register(new HudPenaltyOverlay());
    }

    @Override
    public void init(FMLInitializationEvent event) {
        super.init(event);
        ClientRegistry.bindTileEntitySpecialRenderer(TileWindmillAnchor.class, new RenderWindmillTesr());
        ClientRegistry.bindTileEntitySpecialRenderer(TileWaterWheelAnchor.class, new RenderWaterWheelTesr());
        ClientRegistry.bindTileEntitySpecialRenderer(TileMechanicalAxle.class, new RenderAxleTesr());
        ClientRegistry.bindTileEntitySpecialRenderer(TileBellows.class, new RenderBellowsTesr());
        ClientRegistry.bindTileEntitySpecialRenderer(TileBtwProcessor.class, new RenderProcessorContentsTesr());
    }
}
