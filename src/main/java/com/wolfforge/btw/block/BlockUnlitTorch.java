package com.wolfforge.btw.block;

import net.minecraft.block.BlockTorch;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * Unlit BTW Torch: produces zero light until ignited by Flint & Steel, Fire Plow, Bow Drill, or Campfire.
 */
public class BlockUnlitTorch extends BlockTorch {
    public BlockUnlitTorch() {
        super();
        setLightLevel(0.0f);
    }

    @Override
    public boolean onBlockActivated(World worldIn, BlockPos pos, IBlockState state, EntityPlayer playerIn,
                                    EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
        if (worldIn.isRemote) return true;
        ItemStack held = playerIn.getHeldItem(hand);
        if (held.getItem() == Items.FLINT_AND_STEEL) {
            EnumFacing dir = state.getValue(FACING);
            worldIn.setBlockState(pos, Blocks.TORCH.getDefaultState().withProperty(FACING, dir), 3);
            held.damageItem(1, playerIn);
            return true;
        }
        return false;
    }
}
