package com.wolfforge.btw.block;

import com.wolfforge.btw.registry.BtwRegistry;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * Shared utility for querying live mechanical torque from adjacent BTW shafts, gearboxes, and generators.
 */
public final class MechanicalHelper {
    private MechanicalHelper() {}

    public static int getAdjacentTorque(World world, BlockPos pos) {
        int maxTorque = 0;
        for (EnumFacing face : EnumFacing.VALUES) {
            BlockPos neighborPos = pos.offset(face);
            int t = getTorqueAt(world, neighborPos);
            if (t > maxTorque) {
                maxTorque = t;
            }
        }
        return maxTorque;
    }

    public static boolean hasMechanicalInput(World world, BlockPos pos) {
        return getAdjacentTorque(world, pos) > 0;
    }

    public static int getTorqueAt(World world, BlockPos pos) {
        TileEntity te = world.getTileEntity(pos);
        if (te instanceof TileMechanicalAxle) {
            return ((TileMechanicalAxle) te).getCurrentTorque();
        }
        if (te instanceof TileGearbox) {
            TileGearbox gb = (TileGearbox) te;
            return gb.isDisengaged() ? 0 : gb.getOutputTorque();
        }
        if (te instanceof TileHandCrank) {
            return ((TileHandCrank) te).getCurrentTorque();
        }
        if (te instanceof TileWindmillAnchor) {
            return ((TileWindmillAnchor) te).getCurrentTorque();
        }
        if (te instanceof TileWaterWheelAnchor) {
            return ((TileWaterWheelAnchor) te).getCurrentTorque();
        }
        return 0;
    }

    public static boolean hasStokedFireBelow(World world, BlockPos pos) {
        return world.getBlockState(pos.down()).getBlock() == BtwRegistry.STOKED_FIRE;
    }

    public static boolean hasAnyFireBelow(World world, BlockPos pos) {
        Block below = world.getBlockState(pos.down()).getBlock();
        if (below == BtwRegistry.STOKED_FIRE || below == net.minecraft.init.Blocks.FIRE) {
            return true;
        }
        if (below == BtwRegistry.CAMPFIRE) {
            IBlockState s = world.getBlockState(pos.down());
            return s.getValue(BlockCampfire.LIT);
        }
        return false;
    }
}
