package com.wolfforge.btw.block;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import javax.annotation.Nullable;

/**
 * BTW Hand Crank: right-click spends hunger exhaustion to manually power adjacent Mill Stone / Gearbox.
 */
public class BlockHandCrank extends Block {
    public BlockHandCrank() {
        super(Material.WOOD);
        setHardness(1.0f);
    }

    @Override
    public boolean isOpaqueCube(IBlockState state) { return false; }

    @Override
    public boolean isFullCube(IBlockState state) { return false; }

    @Override
    public boolean hasTileEntity(IBlockState state) {
        return true;
    }

    @Nullable
    @Override
    public TileEntity createTileEntity(World world, IBlockState state) {
        return new TileHandCrank();
    }

    @Override
    public boolean onBlockActivated(World worldIn, BlockPos pos, IBlockState state, EntityPlayer playerIn,
                                    EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
        if (worldIn.isRemote) return true;
        if (playerIn.getFoodStats().getFoodLevel() <= 4 && !playerIn.isCreative()) {
            return false;
        }
        TileEntity te = worldIn.getTileEntity(pos);
        if (te instanceof TileHandCrank) {
            ((TileHandCrank) te).crank();
            if (!playerIn.isCreative()) {
                playerIn.addExhaustion(1.5f);
            }
            return true;
        }
        return false;
    }
}
