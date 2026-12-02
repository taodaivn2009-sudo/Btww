package com.wolfforge.btw.block;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import javax.annotation.Nullable;

public class BlockBrickOven extends Block {
    public BlockBrickOven() {
        super(Material.ROCK);
        setHardness(2.5f);
    }

    @Override
    public boolean hasTileEntity(IBlockState state) {
        return true;
    }

    @Nullable
    @Override
    public TileEntity createTileEntity(World world, IBlockState state) {
        return new TileBtwProcessor();
    }

    @Override
    public boolean onBlockActivated(World worldIn, BlockPos pos, IBlockState state, EntityPlayer playerIn,
                                    EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
        if (worldIn.isRemote) return true;
        TileEntity te = worldIn.getTileEntity(pos);
        if (te instanceof TileBtwProcessor) {
            TileBtwProcessor processor = (TileBtwProcessor) te;
            ItemStack out = processor.extractOutput();
            if (!out.isEmpty()) {
                playerIn.addItemStackToInventory(out);
                return true;
            }
            ItemStack held = playerIn.getHeldItem(hand);
            if (!held.isEmpty() && processor.insertItem(held)) {
                held.shrink(1);
                return true;
            }
        }
        return false;
    }
}
