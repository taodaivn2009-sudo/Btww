package com.wolfforge.btw.block;

import com.wolfforge.btw.registry.BtwRegistry;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * BTW Hibachi: redstone-powered permanent burner.
 * Ignites Fire on top when powered; Bellows upgrades that fire to Stoked Fire.
 */
public class BlockHibachi extends Block {
    public static final PropertyBool LIT = PropertyBool.create("lit");

    public BlockHibachi() {
        super(Material.ROCK);
        setHardness(3.0f);
        setDefaultState(this.blockState.getBaseState().withProperty(LIT, Boolean.FALSE));
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, LIT);
    }

    @Override
    public IBlockState getStateFromMeta(int meta) {
        return getDefaultState().withProperty(LIT, (meta & 1) == 1);
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return state.getValue(LIT) ? 1 : 0;
    }

    @Override
    public int getLightValue(IBlockState state) {
        return state.getValue(LIT) ? 10 : 0;
    }

    @Override
    public void neighborChanged(IBlockState state, World worldIn, BlockPos pos, Block blockIn, BlockPos fromPos) {
        updateFlame(worldIn, pos, state);
    }

    @Override
    public void onBlockAdded(World worldIn, BlockPos pos, IBlockState state) {
        updateFlame(worldIn, pos, state);
    }

    private void updateFlame(World worldIn, BlockPos pos, IBlockState state) {
        if (worldIn.isRemote) return;
        boolean powered = worldIn.isBlockPowered(pos);
        if (powered != state.getValue(LIT)) {
            worldIn.setBlockState(pos, state.withProperty(LIT, powered), 3);
        }
        BlockPos abovePos = pos.up();
        Block above = worldIn.getBlockState(abovePos).getBlock();
        if (powered) {
            if (above == Blocks.AIR) {
                worldIn.setBlockState(abovePos, Blocks.FIRE.getDefaultState(), 3);
            }
        } else {
            if (above == Blocks.FIRE || above == BtwRegistry.STOKED_FIRE) {
                worldIn.setBlockToAir(abovePos);
            }
        }
    }
}
