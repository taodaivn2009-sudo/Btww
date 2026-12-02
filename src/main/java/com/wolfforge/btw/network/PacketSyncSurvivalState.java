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

    public PacketSyncSurvivalState() {}

    public PacketSyncSurvivalState(int gloomTicks, float moveMultiplier, float mineMultiplier) {
        this.gloomTicks = gloomTicks;
        this.moveMultiplier = moveMultiplier;
        this.mineMultiplier = mineMultiplier;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.gloomTicks = buf.readInt();
        this.moveMultiplier = buf.readFloat();
        this.mineMultiplier = buf.readFloat();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(this.gloomTicks);
        buf.writeFloat(this.moveMultiplier);
        buf.writeFloat(this.mineMultiplier);
    }

    public static class Handler implements IMessageHandler<PacketSyncSurvivalState, IMessage> {
        @Override
        public IMessage onMessage(PacketSyncSurvivalState message, MessageContext ctx) {
            try {
                Class<?> cache = Class.forName("com.wolfforge.btw.client.ClientSurvivalCache");
                Method update = cache.getMethod("update", int.class, float.class, float.class);
                update.invoke(null, message.gloomTicks, message.moveMultiplier, message.mineMultiplier);
            } catch (Exception ignored) {
                // Ignored safely on server side
            }
            return null;
        }
    }
}
