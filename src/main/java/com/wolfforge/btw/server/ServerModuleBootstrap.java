package com.wolfforge.btw.server;

import com.wolfforge.btw.common.BtwConfig;
import net.minecraftforge.common.MinecraftForge;

public final class ServerModuleBootstrap {
    private ServerModuleBootstrap() {}

    public static void registerAll() {
        if (BtwConfig.age1StoneEnabled) {
            MinecraftForge.EVENT_BUS.register(new HardcoreSurvivalHandler());
            MinecraftForge.EVENT_BUS.register(new SurvivalPenaltyHandler());
            MinecraftForge.EVENT_BUS.register(new GloomSystemHandler());
            MinecraftForge.EVENT_BUS.register(new HardcoreSpawnHandler());
            MinecraftForge.EVENT_BUS.register(new HardcorePhysicsHandler());
        }
        if (BtwConfig.age2PotteryEnabled || BtwConfig.age4SteelEnabled) {
            MinecraftForge.EVENT_BUS.register(new HardcoreFarmingAndMobHandler());
        }
        if (BtwConfig.age3MechanicalEnabled) {
            MinecraftForge.EVENT_BUS.register(new MechanicalNetworkEngine());
        }
        if (BtwConfig.age4SteelEnabled) {
            MinecraftForge.EVENT_BUS.register(new HardcoreEndgameHandler());
        }
    }
}
