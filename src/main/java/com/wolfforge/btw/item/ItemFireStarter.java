package com.wolfforge.btw.item;

import com.wolfforge.btw.block.BlockCampfire;
import com.wolfforge.btw.block.BlockUnlitTorch;
import com.wolfforge.btw.block.TileCampfire;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * BTW Primitive Fire Starter (Fire Plow / Bow Drill):
 * Probabilistic friction ignition for Campfires and Unlit Torches.
 */
public class ItemFireStarter extends Item {
    private final float igniteChance;

    public ItemFireStarter(int maxDamage, float igniteChance) {
        setMaxStackSize(1);
        setMaxDamage(maxDamage);
        this.igniteChance = igniteChance;
    }

    @Override
    public EnumActionResult onItemUse(EntityPlayer player, World worldIn, BlockPos pos, EnumHand hand,
                                      EnumFacing facing, float hitX, float hitY, float hitZ) {
        ItemStack stack = player.getHeldItem(hand);
        IBlockState state = worldIn.getBlockState(pos);

        if (state.getBlock() instanceof BlockCampfire && !state.getValue(BlockCampfire.LIT)) {
            if (!worldIn.isRemote) {
                stack.damageItem(1, player);
                player.addExhaustion(0.6f);
                if (worldIn.rand.nextFloat() < igniteChance) {
                    worldIn.setBlockState(pos, state.withProperty(BlockCampfire.LIT, Boolean.TRUE), 3);
                    TileEntity te = worldIn.getTileEntity(pos);
                    if (te instanceof TileCampfire) {
                        ((TileCampfire) te).ignite();
                    }
                }
            }
            return EnumActionResult.SUCCESS;
        }

        if (state.getBlock() instanceof BlockUnlitTorch) {
            if (!worldIn.isRemote) {
                stack.damageItem(1, player);
                if (worldIn.rand.nextFloat() < igniteChance) {
                    EnumFacing dir = state.getValue(BlockUnlitTorch.FACING);
                    worldIn.setBlockState(pos, Blocks.TORCH.getDefaultState().withProperty(BlockUnlitTorch.FACING, dir), 3);
                }
            }
            return EnumActionResult.SUCCESS;
        }

        return EnumActionResult.PASS;
    }
}
