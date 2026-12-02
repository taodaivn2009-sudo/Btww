package com.wolfforge.btw.block;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;

/**
 * BTW Block Dispenser: places its stored block in front when redstone-powered,
 * and inhales the block in front back into storage when unpowered!
 */
public class TileBlockDispenser extends TileEntity {
    private ItemStack storedBlock = ItemStack.EMPTY;
    private boolean lastPowered = false;

    public boolean insertBlockStack(ItemStack stack) {
        if (storedBlock.isEmpty() && !stack.isEmpty() && stack.getItem() instanceof ItemBlock) {
            storedBlock = stack.copy();
            storedBlock.setCount(1);
            markDirty();
            return true;
        }
        return false;
    }

    public ItemStack extractStored() {
        ItemStack out = storedBlock;
        storedBlock = ItemStack.EMPTY;
        markDirty();
        return out;
    }

    public void onRedstoneUpdate(boolean powered, EnumFacing facing) {
        if (world == null || world.isRemote || powered == lastPowered) return;
        lastPowered = powered;
        BlockPos front = pos.offset(facing);
        if (powered) {
            if (!storedBlock.isEmpty() && storedBlock.getItem() instanceof ItemBlock && world.isAirBlock(front)) {
                Block toPlace = ((ItemBlock) storedBlock.getItem()).getBlock();
                world.setBlockState(front, toPlace.getDefaultState(), 3);
                storedBlock = ItemStack.EMPTY;
                markDirty();
            }
        } else {
            if (storedBlock.isEmpty() && !world.isAirBlock(front)) {
                IBlockState frontState = world.getBlockState(front);
                Block b = frontState.getBlock();
                if (frontState.getBlockHardness(world, front) >= 0.0f && !b.hasTileEntity(frontState)) {
                    storedBlock = new ItemStack(b, 1);
                    world.setBlockToAir(front);
                    markDirty();
                }
            }
        }
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound compound) {
        super.writeToNBT(compound);
        compound.setBoolean("LastPowered", lastPowered);
        compound.setTag("Stored", storedBlock.writeToNBT(new NBTTagCompound()));
        return compound;
    }

    @Override
    public void readFromNBT(NBTTagCompound compound) {
        super.readFromNBT(compound);
        lastPowered = compound.getBoolean("LastPowered");
        storedBlock = new ItemStack(compound.getCompoundTag("Stored"));
    }
}
