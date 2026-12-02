package com.wolfforge.btw.block;

import com.wolfforge.btw.registry.BtwRegistry;
import net.minecraft.block.Block;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ITickable;
import net.minecraft.util.math.BlockPos;

/**
 * BTW Mechanical Pulley: reels Rope & Platform up when mechanically powered,
 * holds position when redstone-braked, and lowers Platform when unpowered.
 */
public class TilePulley extends TileEntity implements ITickable {
    @Override
    public void update() {
        if (world == null || world.isRemote) return;
        if (world.getTotalWorldTime() % 20 != 0) return;
        if (world.isBlockPowered(pos)) return; // Redstone brake holds elevator

        boolean mechPowered = MechanicalHelper.hasMechanicalInput(world, pos);
        // Locate bottom-most rope/platform beneath pulley (up to 16 blocks)
        BlockPos scan = pos.down();
        int depth = 0;
        while (depth < 16 && world.getBlockState(scan).getBlock() == BtwRegistry.ROPE) {
            scan = scan.down();
            depth++;
        }

        Block tip = world.getBlockState(scan).getBlock();
        if (mechPowered) {
            // Reel UP
            if (tip == BtwRegistry.PLATFORM && depth > 0) {
                world.setBlockToAir(scan);
                world.setBlockState(scan.up(), BtwRegistry.PLATFORM.getDefaultState(), 3);
            } else if (depth > 0 && tip != BtwRegistry.PLATFORM) {
                world.setBlockToAir(scan.up());
            }
        } else {
            // Lower DOWN
            if (tip == BtwRegistry.PLATFORM && depth < 15 && world.isAirBlock(scan.down())) {
                world.setBlockState(scan, BtwRegistry.ROPE.getDefaultState(), 3);
                world.setBlockState(scan.down(), BtwRegistry.PLATFORM.getDefaultState(), 3);
            } else if (depth < 15 && world.isAirBlock(scan)) {
                world.setBlockState(scan, BtwRegistry.ROPE.getDefaultState(), 3);
            }
        }
    }
}
