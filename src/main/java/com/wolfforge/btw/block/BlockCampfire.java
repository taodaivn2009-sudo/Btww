package com.wolfforge.btw.block;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class BlockCampfire extends Block {
    public static final PropertyBool LIT = PropertyBool.create("lit");

    public BlockCampfire() {
        super(Material.WOOD);
        setHardness(1.2f);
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
        return state.getValue(LIT) ? 14 : 0;
    }

    @Override
    public boolean onBlockActivated(World worldIn, BlockPos pos, IBlockState state, EntityPlayer playerIn,
                                    EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
        ItemStack held = playerIn.getHeldItem(hand);
        if (!worldIn.isRemote && !state.getValue(LIT) && held.getItem() == Items.FLINT_AND_STEEL) {
            worldIn.setBlockState(pos, state.withProperty(LIT, Boolean.TRUE), 3);
            held.damageItem(1, playerIn);
            return true;
        }
        return false;
    }
}
