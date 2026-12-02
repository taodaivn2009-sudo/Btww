package com.wolfforge.btw.block;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.ItemStackHelper;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;

/**
 * Multi-slot BTW Block Dispenser (3x3 = 9 slots):
 * Places blocks from its 9-slot buffer on rising redstone pulse and inhales blocks on falling pulse!
 */
public class TileBlockDispenser extends TileEntity implements IInventory {
    public static final int TOTAL_SLOTS = 9;

    private NonNullList<ItemStack> inventory = NonNullList.withSize(TOTAL_SLOTS, ItemStack.EMPTY);
    private boolean lastPowered = false;
    private int nextSlotIndex = 0;

    public void onRedstoneUpdate(boolean powered, EnumFacing facing) {
        if (world == null || world.isRemote || powered == lastPowered) return;
        lastPowered = powered;
        BlockPos front = pos.offset(facing);

        if (powered) {
            if (!world.isAirBlock(front)) return;
            for (int offset = 0; offset < TOTAL_SLOTS; offset++) {
                int idx = (nextSlotIndex + offset) % TOTAL_SLOTS;
                ItemStack stack = inventory.get(idx);
                if (!stack.isEmpty() && stack.getItem() instanceof ItemBlock) {
                    Block toPlace = ((ItemBlock) stack.getItem()).getBlock();
                    world.setBlockState(front, toPlace.getDefaultState(), 3);
                    stack.shrink(1);
                    if (stack.isEmpty()) inventory.set(idx, ItemStack.EMPTY);
                    nextSlotIndex = (idx + 1) % TOTAL_SLOTS;
                    markDirty();
                    return;
                }
            }
        } else {
            if (world.isAirBlock(front)) return;
            IBlockState frontState = world.getBlockState(front);
            Block b = frontState.getBlock();
            if (frontState.getBlockHardness(world, front) >= 0.0f && !b.hasTileEntity(frontState)) {
                ItemStack inhaled = new ItemStack(b, 1);
                if (insertBlockStack(inhaled)) {
                    world.setBlockToAir(front);
                }
            }
        }
    }

    public boolean insertBlockStack(ItemStack stack) {
        if (stack.isEmpty()) return false;
        for (int i = 0; i < TOTAL_SLOTS; i++) {
            ItemStack slot = inventory.get(i);
            if (slot.isEmpty()) {
                inventory.set(i, stack.copy());
                markDirty();
                return true;
            }
            if (ItemStack.areItemsEqual(slot, stack) && slot.getCount() + stack.getCount() <= slot.getMaxStackSize()) {
                slot.grow(stack.getCount());
                markDirty();
                return true;
            }
        }
        return false;
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound compound) {
        super.writeToNBT(compound);
        compound.setBoolean("LastPowered", lastPowered);
        compound.setInteger("NextSlot", nextSlotIndex);
        ItemStackHelper.saveAllItems(compound, inventory);
        return compound;
    }

    @Override
    public void readFromNBT(NBTTagCompound compound) {
        super.readFromNBT(compound);
        lastPowered = compound.getBoolean("LastPowered");
        nextSlotIndex = compound.getInteger("NextSlot");
        inventory = NonNullList.withSize(TOTAL_SLOTS, ItemStack.EMPTY);
        ItemStackHelper.loadAllItems(compound, inventory);
    }

    // --- IInventory ---
    @Override public int getSizeInventory() { return TOTAL_SLOTS; }
    @Override public boolean isEmpty() {
        for (ItemStack s : inventory) { if (!s.isEmpty()) return false; }
        return true;
    }
    @Override public ItemStack getStackInSlot(int index) { return inventory.get(index); }
    @Override public ItemStack decrStackSize(int index, int count) {
        ItemStack s = ItemStackHelper.getAndSplit(inventory, index, count);
        if (!s.isEmpty()) markDirty();
        return s;
    }
    @Override public ItemStack removeStackFromSlot(int index) {
        ItemStack s = ItemStackHelper.getAndRemove(inventory, index);
        markDirty();
        return s;
    }
    @Override public void setInventorySlotContents(int index, ItemStack stack) {
        inventory.set(index, stack);
        if (stack.getCount() > getInventoryStackLimit()) stack.setCount(getInventoryStackLimit());
        markDirty();
    }
    @Override public int getInventoryStackLimit() { return 64; }
    @Override public boolean isUsableByPlayer(EntityPlayer player) {
        return world != null && world.getTileEntity(pos) == this
            && player.getDistanceSq(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D) <= 64.0D;
    }
    @Override public void openInventory(EntityPlayer player) {}
    @Override public void closeInventory(EntityPlayer player) {}
    @Override public boolean isItemValidForSlot(int index, ItemStack stack) { return true; }
    @Override public int getField(int id) { return id == 2 ? (lastPowered ? 1 : 0) : 0; }
    @Override public void setField(int id, int value) {}
    @Override public int getFieldCount() { return 3; }
    @Override public void clear() { inventory.clear(); }
    @Override public String getName() { return "BTW Block Dispenser"; }
    @Override public boolean hasCustomName() { return false; }
    @Override public ITextComponent getDisplayName() { return new TextComponentString(getName()); }
}
