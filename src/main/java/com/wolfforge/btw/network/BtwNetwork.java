package com.wolfforge.btw.network;

import com.wolfforge.btw.BtwForgeMod;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;

public final class BtwNetwork {
    public static final SimpleNetworkWrapper CHANNEL = NetworkRegistry.INSTANCE.newSimpleChannel(BtwForgeMod.MOD_ID);
    private static int nextPacketId = 0;

    private BtwNetwork() {}

    public static void registerPackets() {
        CHANNEL.registerMessage(
            PacketSyncSurvivalState.Handler.class,
            PacketSyncSurvivalState.class,
            nextPacketId++,
            Side.CLIENT
        );
    }

    public static void sendSurvivalState(
        EntityPlayerMP player,
        int gloomTicks,
        float moveMult,
        float mineMult,
        int hungerStage,
        int injuryStage,
        int armorWeight
    ) {
        CHANNEL.sendTo(
            new PacketSyncSurvivalState(gloomTicks, moveMult, mineMult, hungerStage, injuryStage, armorWeight),
            player
        );
    }
}
