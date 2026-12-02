package com.wolfforge.btw.server;

import com.wolfforge.btw.common.BtwConfig;
import com.wolfforge.btw.common.SurvivalPenaltyMath;
import com.wolfforge.btw.registry.BtwRegistry;
import net.minecraft.block.Block;
import net.minecraft.block.BlockLog;
import net.minecraft.block.BlockTallGrass;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemPickaxe;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.player.FillBucketEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/**
 * Age 1 Core Hardcore Survival:
 * - No punching trees barehanded
 * - Hardcore Stumps (bottom log takes 2.5x longer)
 * - Hardcore Wood Yield (early axes splinter logs into Bark + Sawdust + Planks)
 * - Hardcore Strata (3 Y-depth stone hardness tiers)
 * - Hardcore Stone (early stone breaks into Loose Stone + Sharp Stone)
 * - Hardcore Grass drops (Plant Fiber + Hemp Seeds)
 * - Hardcore Buckets (no infinite water scooping)
 */
public class HardcoreSurvivalHandler {

    @SubscribeEvent
    public void onBreakSpeed(PlayerEvent.BreakSpeed event) {
        EntityPlayer player = event.getEntityPlayer();
        if (player == null || player.isCreative()) {
            return;
        }
        Block block = event.getState().getBlock();
        ItemStack held = player.getHeldItemMainhand();
        BlockPos pos = event.getPos();

        // 1. No punching trees
        if (BtwConfig.noPunchTrees && block instanceof BlockLog && !(held.getItem() instanceof ItemAxe)) {
            event.setNewSpeed(0.0f);
            event.setCanceled(true);
            return;
        }

        // 2. Hardcore Tree Stump: bottom-most log resting on dirt/grass takes much longer
        if (BtwConfig.hardcoreWoodYield && block instanceof BlockLog) {
            Block below = player.world.getBlockState(pos.down()).getBlock();
            if (below == Blocks.DIRT || below == Blocks.GRASS) {
                event.setNewSpeed(event.getNewSpeed() * 0.40f);
            }
        }

        // 3. Hardcore 3-Tier Stone Strata by Y-level
        if (BtwConfig.hardcoreStrata && (block == Blocks.STONE || block == Blocks.COAL_ORE
            || block == Blocks.IRON_ORE || block == Blocks.GOLD_ORE || block == Blocks.DIAMOND_ORE
            || block == Blocks.REDSTONE_ORE || block == Blocks.LIT_REDSTONE_ORE)) {
            int harvestLevel = 0;
            if (held.getItem() instanceof ItemPickaxe) {
                harvestLevel = held.getItem().getHarvestLevel(held, "pickaxe", player, event.getState());
            }
            float strataMult = SurvivalPenaltyMath.computeStrataSpeedMultiplier(pos.getY(), harvestLevel);
            if (strataMult < 1.0f) {
                event.setNewSpeed(event.getNewSpeed() * strataMult);
            }
        }
    }

    @SubscribeEvent
    public void onHarvestDrops(BlockEvent.HarvestDropsEvent event) {
        if (event.getWorld().isRemote || event.getHarvester() == null || event.getHarvester().isCreative()) {
            return;
        }
        Block block = event.getState().getBlock();
        EntityPlayer harvester = event.getHarvester();
        ItemStack held = harvester.getHeldItemMainhand();

        // Logs drop Bark, Sawdust, and primitive axes splinter logs into 2 Planks instead of whole logs
        if (block instanceof BlockLog) {
            int axeLevel = held.getItem().getHarvestLevel(held, "axe", harvester, event.getState());
            if (BtwConfig.hardcoreWoodYield && axeLevel < 2) {
                event.getDrops().clear();
                event.getDrops().add(new ItemStack(Blocks.PLANKS, 2));
                event.getDrops().add(new ItemStack(BtwRegistry.BARK, 1));
                event.getDrops().add(new ItemStack(BtwRegistry.SAWDUST, 2));
            } else {
                if (event.getWorld().rand.nextFloat() < BtwConfig.barkDropChance) {
                    event.getDrops().add(new ItemStack(BtwRegistry.BARK, 1));
                }
                if (event.getWorld().rand.nextFloat() < 0.65f) {
                    event.getDrops().add(new ItemStack(BtwRegistry.SAWDUST, 1));
                }
            }
            return;
        }

        // Stone mined with tier < 2 (Stone/Wood pickaxe) crumbles into Loose Stone + occasional Sharp Stone
        if (block == Blocks.STONE && !event.isSilkTouching()) {
            int pickLevel = held.getItem().getHarvestLevel(held, "pickaxe", harvester, event.getState());
            if (pickLevel < 2) {
                event.getDrops().clear();
                event.getDrops().add(new ItemStack(BtwRegistry.LOOSE_STONE, 2 + event.getWorld().rand.nextInt(2)));
                if (event.getWorld().rand.nextFloat() < 0.35f) {
                    event.getDrops().add(new ItemStack(BtwRegistry.SHARP_STONE, 1));
                }
            }
            return;
        }

        // Gravel drops Sharp Stone / Flint more reliably in Age 1
        if (block == Blocks.GRAVEL && event.getWorld().rand.nextFloat() < 0.30f) {
            event.getDrops().add(new ItemStack(BtwRegistry.SHARP_STONE, 1));
            return;
        }

        // Tall grass drops Plant Fiber and Hemp Seeds
        if (block instanceof BlockTallGrass) {
            if (event.getWorld().rand.nextFloat() < 0.40f) {
                event.getDrops().add(new ItemStack(BtwRegistry.PLANT_FIBER, 1));
            }
            if (event.getWorld().rand.nextFloat() < 0.14f) {
                event.getDrops().add(new ItemStack(BtwRegistry.HEMP_SEEDS, 1));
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
