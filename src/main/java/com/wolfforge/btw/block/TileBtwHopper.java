package com.wolfforge.btw.block;

import com.wolfforge.btw.registry.BtwRegistry;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.ItemStackHelper;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ITickable;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;

import java.util.List;

/**
 * Multi-slot BTW Filtered Mechanical Hopper (18 storage slots + 1 filter slot = 19 slots):
 * - Collects dropped items above into internal 18-slot inventory
 * - Filters Ground Netherrack -> Hellfire Dust + Soul Urn when mechanically powered
 * - Automatically feeds items into any IInventory / TileBtwProcessor underneath!
 */
public class TileBtwHopper extends TileEntity implements ITickable, IInventory {
    public static final int STORAGE_SLOTS = 18;
    public static final int FILTER_SLOT = 18;
    public static final int TOTAL_SLOTS = 19;

    private NonNullList<ItemStack> inventory = NonNullList.withSize(TOTAL_SLOTS, ItemStack.EMPTY);
    private int poweredFlag = 0;

    @Override
    public void update() {
        if (world == null || world.isRemote) return;
        if (world.getTotalWorldTime() % 12 != 0) return;

        boolean powered = MechanicalHelper.hasMechanicalInput(world, pos);
        poweredFlag = powered ? 1 : 0;

        // 1. Collect dropped items sitting above hopper
        AxisAlignedBB pickupArea = new AxisAlignedBB(pos.up());
        List<EntityItem> items = world.getEntitiesWithinAABB(EntityItem.class, pickupArea);
        if (!items.isEmpty()) {
            EntityItem entity = items.get(0);
            ItemStack stack = entity.getItem();
            if (!stack.isEmpty() && matchesFilter(stack)) {
                if (powered && stack.getItem() == BtwRegistry.GROUND_NETHERRACK) {
                    stack.shrink(1);
                    if (stack.isEmpty()) entity.setDead();
                    emitBelow(new ItemStack(BtwRegistry.HELLFIRE_DUST, 1));
                    if (world.rand.nextInt(4) == 0) {
                        emitBelow(new ItemStack(BtwRegistry.SOUL_URN, 1));
                    }
                    return;
                }
                if (powered && stack.getItem() == Item.getItemFromBlock(Blocks.GRAVEL)) {
                    stack.shrink(1);
                    if (stack.isEmpty()) entity.setDead();
                    emitBelow(new ItemStack(Items.FLINT, 1));
                    emitBelow(new ItemStack(Blocks.SAND, 1));
                    return;
                }
                if (insertIntoStorage(stack)) {
                    stack.shrink(1);
                    if (stack.isEmpty()) entity.setDead();
                }
            }
        }

        // 2. Push stored items into processor below (or drop below if mechanically powered)
        TileEntity belowTe = world.getTileEntity(pos.down());
        if (belowTe instanceof TileBtwProcessor) {
            TileBtwProcessor proc = (TileBtwProcessor) belowTe;
            for (int i = 0; i < STORAGE_SLOTS; i++) {
                ItemStack s = inventory.get(i);
                if (!s.isEmpty() && proc.insertItem(s)) {
                    s.shrink(1);
                    if (s.isEmpty()) inventory.set(i, ItemStack.EMPTY);
                    markDirty();
                    break;
                }
            }
        }
    }

    private boolean matchesFilter(ItemStack candidate) {
        ItemStack filter = inventory.get(FILTER_SLOT);
        if (filter.isEmpty()) return true;
        return ItemStack.areItemsEqual(filter, candidate);
    }

    private boolean insertIntoStorage(ItemStack stack) {
        for (int i = 0; i < STORAGE_SLOTS; i++) {
            ItemStack slot = inventory.get(i);
            if (slot.isEmpty()) {
                ItemStack one = stack.copy();
                one.setCount(1);
                inventory.set(i, one);
                markDirty();
                return true;
            }
            if (ItemStack.areItemsEqual(slot, stack)
                && ItemStack.areItemStackTagsEqual(slot, stack)
                && slot.getCount() < slot.getMaxStackSize()) {
                slot.grow(1);
                markDirty();
                return true;
            }
        }
        return false;
    }

    private void emitBelow(ItemStack out) {
        BlockPos outPos = pos.down();
        world.spawnEntity(new EntityItem(world, outPos.getX() + 0.5, outPos.getY() + 0.4, outPos.getZ() + 0.5, out));
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound compound) {
        super.writeToNBT(compound);
        ItemStackHelper.saveAllItems(compound, inventory);
        return compound;
    }

    @Override
    public void readFromNBT(NBTTagCompound compound) {
        super.readFromNBT(compound);
        inventory = NonNullList.withSize(TOTAL_SLOTS, ItemStack.EMPTY);
        ItemStackHelper.loadAllItems(compound, inventory);
    }

    // --- IInventory ---
    @Override
    public int getSizeInventory() { return TOTAL_SLOTS; }

    @Override
    public boolean isEmpty() {
        for (ItemStack s : inventory) { if (!s.isEmpty()) return false; }
        return true;
    }

    @Override
    public ItemStack getStackInSlot(int index) { return inventory.get(index); }

    @Override
    public ItemStack decrStackSize(int index, int count) {
        ItemStack s = ItemStackHelper.getAndSplit(inventory, index, count);
        if (!s.isEmpty()) markDirty();
        return s;
    }

    @Override
    public ItemStack removeStackFromSlot(int index) {
        ItemStack s = ItemStackHelper.getAndRemove(inventory, index);
        markDirty();
        return s;
    }

    @Override
    public void setInventorySlotContents(int index, ItemStack stack) {
        inventory.set(index, stack);
        if (stack.getCount() > getInventoryStackLimit()) stack.setCount(getInventoryStackLimit());
        markDirty();
    }

    @Override
    public int getInventoryStackLimit() { return 64; }

    @Override
    public boolean isUsableByPlayer(EntityPlayer player) {
        return world != null && world.getTileEntity(pos) == this
            && player.getDistanceSq(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D) <= 64.0D;
    }

    @Override public void openInventory(EntityPlayer player) {}
    @Override public void closeInventory(EntityPlayer player) {}
    @Override public boolean isItemValidForSlot(int index, ItemStack stack) { return true; }
    @Override public int getField(int id) { return id == 2 ? poweredFlag : 0; }
    @Override public void setField(int id, int value) { if (id == 2) poweredFlag = value; }
    @Override public int getFieldCount() { return 3; }
    @Override public void clear() { inventory.clear(); }
    @Override public String getName() { return "BTW Filtered Hopper"; }
    @Override public boolean hasCustomName() { return false; }
    @Override public ITextComponent getDisplayName() { return new TextComponentString(getName()); }
}
