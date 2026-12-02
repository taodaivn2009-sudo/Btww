package com.wolfforge.btw.block;

import com.wolfforge.btw.registry.BtwRegistry;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;
import net.minecraft.util.math.BlockPos;

/**
 * BTW Mechanical Bellows: when mechanically powered, periodically blasts air across 3 blocks in front,
 * upgrading normal Fire sitting on a Hibachi into superheated Stoked Fire!
 */
public class TileBellows extends TileEntity implements ITickable {
    @Override
    public void update() {
        if (world == null || world.isRemote) return;
        if (world.getTotalWorldTime() % 40 != 0) return;
        if (!MechanicalHelper.hasMechanicalInput(world, pos)) return;

        IBlockState selfState = world.getBlockState(pos);
        if (!(selfState.getBlock() instanceof BlockBellows)) return;
        EnumFacing facing = selfState.getValue(BlockBellows.FACING);

        for (int dist = 1; dist <= 3; dist++) {
            BlockPos target = pos.offset(facing, dist);
            Block b = world.getBlockState(target).getBlock();
            Block below = world.getBlockState(target.down()).getBlock();
            if (below == BtwRegistry.HIBACHI && (b == Blocks.FIRE || b == Blocks.AIR)) {
                world.setBlockState(target, BtwRegistry.STOKED_FIRE.getDefaultState(), 3);
            }
        }
    }
}
