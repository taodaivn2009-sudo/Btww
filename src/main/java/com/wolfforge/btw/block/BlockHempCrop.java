package com.wolfforge.btw.block;

import com.wolfforge.btw.registry.BtwRegistry;
import net.minecraft.block.Block;
import net.minecraft.block.BlockCrops;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.Random;

/**
 * BTW Hemp crop: grows rapidly under sky light or a redstone Light Block,
 * and can grow inside a fertilized pottery Planter.
 */
public class BlockHempCrop extends BlockCrops {
    @Override
    protected Item getSeed() {
        return BtwRegistry.HEMP_SEEDS;
    }

    @Override
    protected Item getCrop() {
        return BtwRegistry.HEMP;
    }

    @Override
    protected boolean canSustainBush(IBlockState state) {
        Block b = state.getBlock();
        return b == Blocks.FARMLAND || b == BtwRegistry.PLANTER;
    }

    @Override
    public void updateTick(World worldIn, BlockPos pos, IBlockState state, Random rand) {
        int age = getAge(state);
        if (age < getMaxAge()) {
            boolean hasLightBlock = worldIn.getBlockState(pos.up(2)).getBlock() == BtwRegistry.LIGHT_BLOCK
                || worldIn.getBlockState(pos.up(3)).getBlock() == BtwRegistry.LIGHT_BLOCK;
            boolean inPlanter = worldIn.getBlockState(pos.down()).getBlock() == BtwRegistry.PLANTER;
            int light = worldIn.getLightFromNeighbors(pos.up());
            if (hasLightBlock || light >= 12) {
                int chance = (hasLightBlock ? 2 : 5) - (inPlanter ? 1 : 0);
                if (rand.nextInt(Math.max(1, chance)) == 0) {
                    worldIn.setBlockState(pos, withAge(age + 1), 2);
                }
            }
        }
    }
}
