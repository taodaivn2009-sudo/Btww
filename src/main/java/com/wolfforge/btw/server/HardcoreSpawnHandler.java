package com.wolfforge.btw.server;

import com.wolfforge.btw.common.BtwConfig;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.player.PlayerSleepInBedEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;

import java.util.Random;

/**
 * BTW Hardcore Spawn (scattered respawn on death) + Hardcore Sleep (beds cannot skip night).
 */
public class HardcoreSpawnHandler {

    @SubscribeEvent
    public void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (!BtwConfig.hardcoreSpawn || event.isEndConquered() || event.player.world.isRemote) {
            return;
        }
        EntityPlayer player = event.player;
        World world = player.world;
        Random rand = world.rand;
        int radius = BtwConfig.hardcoreSpawnRadius;
        double angle = rand.nextDouble() * Math.PI * 2.0;
        double dist = (0.35 + rand.nextDouble() * 0.65) * radius;
        int targetX = world.getSpawnPoint().getX() + (int) Math.round(Math.cos(angle) * dist);
        int targetZ = world.getSpawnPoint().getZ() + (int) Math.round(Math.sin(angle) * dist);
        BlockPos top = world.getTopSolidOrLiquidBlock(new BlockPos(targetX, 64, targetZ));
        player.setPositionAndUpdate(top.getX() + 0.5, top.getY() + 1.0, top.getZ() + 0.5);
    }

    @SubscribeEvent
    public void onPlayerSleep(PlayerSleepInBedEvent event) {
        if (!BtwConfig.hardcoreSleep) {
            return;
        }
        EntityPlayer player = event.getEntityPlayer();
        event.setResult(EntityPlayer.SleepResult.OTHER_PROBLEM);
        if (!player.world.isRemote) {
            player.sendStatusMessage(
                new TextComponentString("Hardcore Sleep: Beds cannot skip the night or set your spawn."),
                true
            );
        }
    }
}
