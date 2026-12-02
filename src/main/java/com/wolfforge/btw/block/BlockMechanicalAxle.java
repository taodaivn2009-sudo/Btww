package com.wolfforge.btw.block;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import javax.annotation.Nullable;

public class BlockMechanicalAxle extends Block {
    public static final PropertyBool POWERED = PropertyBool.create("powered");
    public static final PropertyEnum<EnumFacing.Axis> AXIS = PropertyEnum.create("axis", EnumFacing.Axis.class);

    public BlockMechanicalAxle() {
        super(Material.WOOD);
        setHardness(1.5f);
        setDefaultState(this.blockState.getBaseState()
            .withProperty(POWERED, Boolean.FALSE)
            .withProperty(AXIS, EnumFacing.Axis.Y));
    }

    @Override
    public boolean isOpaqueCube(IBlockState state) { return false; }

    @Override
    public boolean isFullCube(IBlockState state) { return false; }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, POWERED, AXIS);
    }

    @Override
    public IBlockState getStateFromMeta(int meta) {
        EnumFacing.Axis[] axes = EnumFacing.Axis.values();
        EnumFacing.Axis axis = axes[(meta >> 1) % axes.length];
        return getDefaultState()
            .withProperty(POWERED, (meta & 1) == 1)
            .withProperty(AXIS, axis);
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        int axisIdx = state.getValue(AXIS).ordinal();
        return (axisIdx << 1) | (state.getValue(POWERED) ? 1 : 0);
    }

    @Override
    public IBlockState getStateForPlacement(World worldIn, BlockPos pos, EnumFacing facing,
                                            float hitX, float hitY, float hitZ, int meta, EntityLivingBase placer) {
        return getDefaultState().withProperty(AXIS, facing.getAxis());
    }

    @Override
    public boolean hasTileEntity(IBlockState state) {
        return true;
    }

    @Nullable
    @Override
    public TileEntity createTileEntity(World world, IBlockState state) {
        return new TileMechanicalAxle();
    }
}
