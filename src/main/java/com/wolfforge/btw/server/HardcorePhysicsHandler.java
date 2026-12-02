package com.wolfforge.btw.server;

import com.wolfforge.btw.block.BlockUnlitTorch;
import com.wolfforge.btw.common.BtwConfig;
import com.wolfforge.btw.registry.BtwRegistry;
import net.minecraft.block.Block;
import net.minecraft.block.BlockTorch;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/**
 * BTW Hardcore Buoyancy (light items float, metal/stone sink), Hardcore Torches Burnout,
 * and Stoked Fire superheated burn damage.
 */
public class HardcorePhysicsHandler {

    @SubscribeEvent
    public void onLivingUpdate(LivingEvent.LivingUpdateEvent event) {
        if (event.getEntityLiving().world.isRemote) {
            return;
        }
        if (event.getEntityLiving().ticksExisted % 10 != 0) {
            return;
        }
        BlockPos feet = new BlockPos(
            event.getEntityLiving().posX,
            event.getEntityLiving().posY,
            event.getEntityLiving().posZ
        );
        if (event.getEntityLiving().world.getBlockState(feet).getBlock() == BtwRegistry.STOKED_FIRE) {
            event.getEntityLiving().setFire(6);
            event.getEntityLiving().attackEntityFrom(DamageSource.IN_FIRE, 2.0f);
        }
    }

    @SubscribeEvent
    public void onWorldTick(TickEvent.WorldTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.world.isRemote) {
            return;
        }
        World world = event.world;

        // 1. Hardcore Buoyancy for dropped items in water
        if (BtwConfig.hardcoreBuoyancy && world.getTotalWorldTime() % 4 == 0) {
            for (int i = 0; i < world.loadedEntityList.size(); i++) {
                Entity entity = world.loadedEntityList.get(i);
                if (!(entity instanceof EntityItem) || !entity.isInWater()) {
                    continue;
                }
                EntityItem ei = (EntityItem) entity;
                Item item = ei.getItem().getItem();
                if (isBuoyant(item)) {
                    ei.motionY = Math.min(0.10D, ei.motionY + 0.045D);
                } else if (isHeavySink(item)) {
                    ei.motionY = Math.max(-0.18D, ei.motionY - 0.035D);
                }
            }
        }

        // 2. Hardcore Torches Burnout: randomly sample near players and extinguish old vanilla torches
        if (BtwConfig.hardcoreTorchesBurnOut && world.getTotalWorldTime() % 80 == 0 && !world.playerEntities.isEmpty()) {
            int chanceBound = Math.max(10, BtwConfig.torchBurnoutTicks / 160);
            for (int p = 0; p < world.playerEntities.size(); p++) {
                EntityPlayer player = world.playerEntities.get(p);
                for (int tries = 0; tries < 6; tries++) {
                    int dx = world.rand.nextInt(25) - 12;
                    int dy = world.rand.nextInt(13) - 6;
                    int dz = world.rand.nextInt(25) - 12;
                    BlockPos check = new BlockPos(player.posX + dx, player.posY + dy, player.posZ + dz);
                    IBlockState state = world.getBlockState(check);
                    if (state.getBlock() == Blocks.TORCH && world.rand.nextInt(chanceBound) == 0) {
                        EnumFacing facing = state.getValue(BlockTorch.FACING);
                        world.setBlockState(
                            check,
                            BtwRegistry.UNLIT_TORCH.getDefaultState().withProperty(BlockUnlitTorch.FACING, facing),
                            3
                        );
                    }
                }
            }
        }
    }

    private boolean isBuoyant(Item item) {
        if (item == BtwRegistry.BARK || item == BtwRegistry.SAWDUST || item == BtwRegistry.HEMP
            || item == BtwRegistry.HEMP_FIBER || item == BtwRegistry.HEMP_FABRIC
            || item == BtwRegistry.WINDMILL_SAIL || item == BtwRegistry.WOOD_GEAR
            || item == Items.STICK || item == Items.BOAT || item == Items.FEATHER || item == Items.PAPER) {
            return true;
        }
        if (item instanceof ItemBlock) {
            Block b = ((ItemBlock) item).getBlock();
            return b == Blocks.LOG || b == Blocks.LOG2 || b == Blocks.PLANKS || b == Blocks.WOOL;
        }
        return false;
    }

    private boolean isHeavySink(Item item) {
        if (item == Items.IRON_INGOT || item == Items.GOLD_INGOT || item == Items.DIAMOND
            || item == BtwRegistry.SOULFORGED_STEEL || item == BtwRegistry.LOOSE_STONE
            || item == BtwRegistry.SHARP_STONE) {
            return true;
        }
        if (item instanceof ItemBlock) {
            Block b = ((ItemBlock) item).getBlock();
            return b == Blocks.STONE || b == Blocks.COBBLESTONE || b == Blocks.IRON_ORE
                || b == Blocks.GOLD_ORE || b == Blocks.OBSIDIAN;
        }
        return false;
    }
}
