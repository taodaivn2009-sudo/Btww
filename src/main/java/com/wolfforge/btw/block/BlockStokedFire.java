package com.wolfforge.btw.block;

import com.wolfforge.btw.registry.BtwRegistry;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.Random;

/**
 * Superheated Stoked Fire created when Bellows blows onto a lit Hibachi.
 * Required directly under Crucibles (Soulforged Steel) and Kiln Chambers.
 */
public class BlockStokedFire extends Block {
    public BlockStokedFire() {
        super(Material.FIRE);
        setLightLevel(1.0f);
        setTickRandomly(true);
    }

    @Override
    public boolean isOpaqueCube(IBlockState state) {
        return false;
    }

    @Override
    public boolean isFullCube(IBlockState state) {
        return false;
    }

    @Nullable
    @Override
    public AxisAlignedBB getCollisionBoundingBox(IBlockState blockState, IBlockAccess worldIn, BlockPos pos) {
        return NULL_AABB;
    }

    @Override
    public void onEntityCollidedWithBlock(World worldIn, BlockPos pos, IBlockState state, Entity entityIn) {
        entityIn.setFire(6);
        entityIn.attackEntityFrom(DamageSource.IN_FIRE, 2.0f);
    }

    @Override
    public void updateTick(World worldIn, BlockPos pos, IBlockState state, Random rand) {
        if (worldIn.isRemote) return;
        Block below = worldIn.getBlockState(pos.down()).getBlock();
        if (below != BtwRegistry.HIBACHI) {
            worldIn.setBlockState(pos, Blocks.FIRE.getDefaultState(), 3);
            return;
        }
        if (rand.nextInt(5) == 0) {
            worldIn.setBlockState(pos, Blocks.FIRE.getDefaultState(), 3);
        }
    }
}
