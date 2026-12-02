package com.wolfforge.btw.network;

import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

import java.lang.reflect.Method;

public class PacketSyncSurvivalState implements IMessage {
    public int gloomTicks;
    public float moveMultiplier;
    public float mineMultiplier;
    public int hungerStage;
    public int injuryStage;
    public int armorWeight;

    public PacketSyncSurvivalState() {}

    public PacketSyncSurvivalState(
        int gloomTicks,
        float moveMultiplier,
        float mineMultiplier,
        int hungerStage,
        int injuryStage,
        int armorWeight
    ) {
        this.gloomTicks = gloomTicks;
        this.moveMultiplier = moveMultiplier;
        this.mineMultiplier = mineMultiplier;
        this.hungerStage = hungerStage;
        this.injuryStage = injuryStage;
        this.armorWeight = armorWeight;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.gloomTicks = buf.readInt();
        this.moveMultiplier = buf.readFloat();
        this.mineMultiplier = buf.readFloat();
        this.hungerStage = buf.readByte();
        this.injuryStage = buf.readByte();
        this.armorWeight = buf.readByte();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(this.gloomTicks);
        buf.writeFloat(this.moveMultiplier);
        buf.writeFloat(this.mineMultiplier);
        buf.writeByte(this.hungerStage);
        buf.writeByte(this.injuryStage);
        buf.writeByte(this.armorWeight);
    }

    public static class Handler implements IMessageHandler<PacketSyncSurvivalState, IMessage> {
        @Override
        public IMessage onMessage(PacketSyncSurvivalState message, MessageContext ctx) {
            try {
                Class<?> cache = Class.forName("com.wolfforge.btw.client.ClientSurvivalCache");
                Method update = cache.getMethod(
                    "update",
                    int.class,
                    float.class,
                    float.class,
                    int.class,
                    int.class,
                    int.class
                );
                update.invoke(
                    null,
                    message.gloomTicks,
                    message.moveMultiplier,
                    message.mineMultiplier,
                    message.hungerStage,
                    message.injuryStage,
                    message.armorWeight
                );
            } catch (Exception ignored) {
                // Ignored safely on server side
            }
            return null;
        }
    }
}
