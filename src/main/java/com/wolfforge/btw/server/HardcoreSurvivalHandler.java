package com.wolfforge.btw.server;

import com.wolfforge.btw.common.BtwConfig;
import com.wolfforge.btw.registry.BtwRegistry;
import net.minecraft.block.Block;
import net.minecraft.block.BlockLog;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.player.FillBucketEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class HardcoreSurvivalHandler {
    @SubscribeEvent
    public void onBreakSpeed(PlayerEvent.BreakSpeed event) {
        EntityPlayer player = event.getEntityPlayer();
        if (player == null || player.isCreative()) {
            return;
        }
        Block block = event.getState().getBlock();
        ItemStack held = player.getHeldItemMainhand();
        if (BtwConfig.noPunchTrees && block instanceof BlockLog && !(held.getItem() instanceof ItemAxe)) {
            event.setNewSpeed(0.0f);
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onHarvestDrops(BlockEvent.HarvestDropsEvent event) {
        if (event.getWorld().isRemote) {
            return;
        }
        Block block = event.getState().getBlock();
        if (block instanceof BlockLog && event.getHarvester() != null) {
            if (event.getWorld().rand.nextFloat() < BtwConfig.barkDropChance) {
                event.getDrops().add(new ItemStack(BtwRegistry.BARK, 1));
            }
            if (event.getWorld().rand.nextFloat() < 0.5f) {
                event.getDrops().add(new ItemStack(BtwRegistry.SAWDUST, 1));
            }
        }
    }

    @SubscribeEvent
    public void onFillBucket(FillBucketEvent event) {
        if (!BtwConfig.hardcoreBuckets || event.getWorld().isRemote) {
            return;
        }
        RayTraceResult target = event.getTarget();
        if (target == null || target.typeOfHit != RayTraceResult.Type.BLOCK) {
            return;
        }
        World world = event.getWorld();
        BlockPos pos = target.getBlockPos();
        if (world.getBlockState(pos).getMaterial() == Material.WATER) {
            event.setCanceled(true);
        }
    }
}
