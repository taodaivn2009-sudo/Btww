package com.wolfforge.btw.block;

import com.wolfforge.btw.common.BtwConfig;
import com.wolfforge.btw.registry.BtwRegistry;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.ItemStackHelper;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.play.server.SPacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;
import net.minecraft.util.NonNullList;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;

import javax.annotation.Nullable;

/**
 * Multi-slot (9 input + 3 output = 12 slots) BTW Processing Machine TileEntity:
 * Supports Brick Oven, Multi-Block Kiln, Cauldron, Mill Stone, and Stoked Crucible.
 * Syncs live progress, heat/torque state, and active contents to client GUI & 3D TESR.
 */
public class TileBtwProcessor extends TileEntity implements ITickable, IInventory {
    public static final int INPUT_SLOTS = 9;
    public static final int OUTPUT_SLOTS = 3;
    public static final int TOTAL_SLOTS = INPUT_SLOTS + OUTPUT_SLOTS;

    private NonNullList<ItemStack> inventory = NonNullList.withSize(TOTAL_SLOTS, ItemStack.EMPTY);
    private int cookProgress = 0;
    private int maxCookTicks = 400;
    private int powerState = 0; // 0 = off, 1 = fire/mech active, 2 = stoked fire

    @Override
    public void update() {
        if (world == null || world.isRemote) {
            return;
        }

        Block self = world.getBlockState(pos).getBlock();
        int newPowerState = 0;
        int targetTicks = BtwConfig.kilnCookTicks;

        if (self == BtwRegistry.MILL_STONE) {
            if (MechanicalHelper.hasMechanicalInput(world, pos)) {
                newPowerState = 1;
            }
            targetTicks = BtwConfig.millStoneGrindTicks;
        } else if (self == BtwRegistry.CRUCIBLE) {
            if (MechanicalHelper.hasStokedFireBelow(world, pos)) {
                newPowerState = 2;
            }
            targetTicks = BtwConfig.crucibleSmeltTicks;
        } else if (self == BtwRegistry.KILN_BRICK) {
            boolean stoked = MechanicalHelper.hasStokedFireBelow(world, pos);
            int brickNeighbors = 0;
            for (EnumFacing face : EnumFacing.HORIZONTALS) {
                Block nb = world.getBlockState(pos.offset(face)).getBlock();
                if (nb == Blocks.BRICK_BLOCK || nb == BtwRegistry.KILN_BRICK) {
                    brickNeighbors++;
                }
            }
            if (stoked && brickNeighbors >= 2) {
                newPowerState = 2;
            }
            targetTicks = BtwConfig.kilnCookTicks;
        } else if (self == BtwRegistry.CAULDRON || self == BtwRegistry.BRICK_OVEN) {
            if (MechanicalHelper.hasStokedFireBelow(world, pos)) {
                newPowerState = 2;
                targetTicks = Math.max(80, BtwConfig.kilnCookTicks / 3);
            } else if (MechanicalHelper.hasAnyFireBelow(world, pos)) {
                newPowerState = 1;
                targetTicks = Math.max(160, BtwConfig.kilnCookTicks / 2);
            }
        }

        boolean stateChanged = (this.powerState != newPowerState);
        this.powerState = newPowerState;
        this.maxCookTicks = targetTicks;

        int activeInputSlot = findProcessableInputSlot(self);
        if (activeInputSlot < 0 || this.powerState == 0) {
            if (cookProgress > 0) {
                cookProgress = Math.max(0, cookProgress - 2);
            }
            if (stateChanged) {
                syncToClient();
            }
            return;
        }

        cookProgress++;
        if (cookProgress >= targetTicks) {
            cookProgress = 0;
            ItemStack input = inventory.get(activeInputSlot);
            ItemStack result = resolveRecipe(self, input);
            if (!result.isEmpty() && canInsertOutput(result)) {
                input.shrink(1);
                if (input.isEmpty()) {
                    inventory.set(activeInputSlot, ItemStack.EMPTY);
                }
                insertOutput(result);
                markDirty();
                syncToClient();
            }
        } else if (stateChanged || world.getTotalWorldTime() % 20 == 0) {
            syncToClient();
        }
    }

    private int findProcessableInputSlot(Block self) {
        for (int i = 0; i < INPUT_SLOTS; i++) {
            ItemStack stack = inventory.get(i);
            if (!stack.isEmpty()) {
                ItemStack result = resolveRecipe(self, stack);
                if (!result.isEmpty() && canInsertOutput(result)) {
                    return i;
                }
            }
        }
        return -1;
    }

    private boolean canInsertOutput(ItemStack result) {
        for (int i = INPUT_SLOTS; i < TOTAL_SLOTS; i++) {
            ItemStack out = inventory.get(i);
            if (out.isEmpty()) {
                return true;
            }
            if (ItemStack.areItemsEqual(out, result)
                && ItemStack.areItemStackTagsEqual(out, result)
                && out.getCount() + result.getCount() <= out.getMaxStackSize()) {
                return true;
            }
        }
        return false;
    }

    private void insertOutput(ItemStack result) {
        for (int i = INPUT_SLOTS; i < TOTAL_SLOTS; i++) {
            ItemStack out = inventory.get(i);
            if (out.isEmpty()) {
                inventory.set(i, result.copy());
                return;
            }
            if (ItemStack.areItemsEqual(out, result)
                && ItemStack.areItemStackTagsEqual(out, result)
                && out.getCount() + result.getCount() <= out.getMaxStackSize()) {
                out.grow(result.getCount());
                return;
            }
        }
    }

    public boolean insertItem(ItemStack stack) {
        if (stack.isEmpty()) return false;
        for (int i = 0; i < INPUT_SLOTS; i++) {
            ItemStack slot = inventory.get(i);
            if (slot.isEmpty()) {
                ItemStack copy = stack.copy();
                copy.setCount(1);
                inventory.set(i, copy);
                markDirty();
                syncToClient();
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

    public ItemStack extractOutput() {
        for (int i = INPUT_SLOTS; i < TOTAL_SLOTS; i++) {
            ItemStack out = inventory.get(i);
            if (!out.isEmpty()) {
                inventory.set(i, ItemStack.EMPTY);
                markDirty();
                syncToClient();
                return out;
            }
        }
        return ItemStack.EMPTY;
    }

    public int getPowerState() {
        return powerState;
    }

    public int getCookProgress() {
        return cookProgress;
    }

    public int getMaxCookTicks() {
        return maxCookTicks;
    }

    public boolean hasAnyInput() {
        for (int i = 0; i < INPUT_SLOTS; i++) {
            if (!inventory.get(i).isEmpty()) return true;
        }
        return false;
    }

    private ItemStack resolveRecipe(Block machine, ItemStack input) {
        Item item = input.getItem();

        if (machine == BtwRegistry.MILL_STONE) {
            if (item == BtwRegistry.HEMP) return new ItemStack(BtwRegistry.HEMP_FIBER, 2);
            if (item == Items.WHEAT) return new ItemStack(BtwRegistry.FLOUR, 1);
            if (item == Items.LEATHER) return new ItemStack(BtwRegistry.SCOURED_LEATHER, 1);
            if (item == Items.COAL) return new ItemStack(BtwRegistry.COAL_DUST, 1);
            if (item == Item.getItemFromBlock(Blocks.NETHERRACK)) return new ItemStack(BtwRegistry.GROUND_NETHERRACK, 1);
            if (item == Items.BONE) return new ItemStack(Items.DYE, 3, 15);
            if (item == Item.getItemFromBlock(Blocks.SOUL_SAND) || item == Item.getItemFromBlock(BtwRegistry.COMPANION_CUBE)) {
                return new ItemStack(BtwRegistry.SOUL_FLUX, 1);
            }
            if (item == Items.REEDS) return new ItemStack(Items.SUGAR, 2);
            return ItemStack.EMPTY;
        }

        if (machine == BtwRegistry.KILN_BRICK) {
            if (item == BtwRegistry.UNFIRED_URN) return new ItemStack(BtwRegistry.FIRED_URN, 1);
            if (item == BtwRegistry.UNFIRED_CRUCIBLE) return new ItemStack(BtwRegistry.CRUCIBLE, 1);
            if (item == BtwRegistry.UNFIRED_PLANTER) return new ItemStack(BtwRegistry.PLANTER, 1);
            if (item == Items.CLAY_BALL) return new ItemStack(Items.BRICK, 1);
            if (item == Item.getItemFromBlock(Blocks.IRON_ORE)) return new ItemStack(Items.IRON_INGOT, 1);
            if (item == Item.getItemFromBlock(Blocks.GOLD_ORE)) return new ItemStack(Items.GOLD_INGOT, 1);
            if (item == Item.getItemFromBlock(Blocks.LOG) || item == Item.getItemFromBlock(Blocks.LOG2)) {
                return new ItemStack(Items.COAL, 1, 1);
            }
            return ItemStack.EMPTY;
        }

        if (machine == BtwRegistry.CRUCIBLE) {
            if (item == Items.IRON_INGOT) return new ItemStack(BtwRegistry.SOULFORGED_STEEL, 1);
            if (item == BtwRegistry.HELLFIRE_DUST) return new ItemStack(BtwRegistry.CONCENTRATED_HELLFIRE, 1);
            if (item == BtwRegistry.COAL_DUST) return new ItemStack(BtwRegistry.NETHERCOAL, 1);
            if (item == Item.getItemFromBlock(Blocks.SAND)) return new ItemStack(Blocks.GLASS, 1);
            if (item == Items.IRON_PICKAXE || item == Items.IRON_AXE || item == Items.IRON_SWORD
                || item == Items.IRON_HELMET || item == Items.IRON_CHESTPLATE
                || item == Items.IRON_LEGGINGS || item == Items.IRON_BOOTS) {
                return new ItemStack(Items.IRON_INGOT, 2);
            }
            if (item == Items.GOLD_NUGGET || item == Items.GOLDEN_SWORD || item == Items.GOLDEN_CHESTPLATE) {
                return new ItemStack(Items.GOLD_INGOT, 1);
            }
            return ItemStack.EMPTY;
        }

        if (machine == BtwRegistry.CAULDRON) {
            if (item == BtwRegistry.SCOURED_LEATHER) return new ItemStack(BtwRegistry.TANNED_LEATHER, 1);
            if (item == Items.ROTTEN_FLESH) return new ItemStack(BtwRegistry.TALLOW, 1);
            if (item == Items.BONE) return new ItemStack(BtwRegistry.GLUE, 1);
            if (item == BtwRegistry.SAWDUST) return new ItemStack(BtwRegistry.POTASH, 1);
            if (item == Items.BEEF || item == Items.PORKCHOP || item == Items.MUTTON) {
                return new ItemStack(BtwRegistry.HEARTY_STEW, 1);
            }
            if (item == BtwRegistry.FLOUR) return new ItemStack(BtwRegistry.KIBBLE, 2);
            return ItemStack.EMPTY;
        }

        if (machine == BtwRegistry.BRICK_OVEN) {
            if (item == BtwRegistry.BREAD_DOUGH) return new ItemStack(Items.BREAD, 1);
            if (item == Items.CLAY_BALL) return new ItemStack(Items.BRICK, 1);
            if (item == Items.BEEF) return new ItemStack(Items.COOKED_BEEF, 1);
            if (item == Items.PORKCHOP) return new ItemStack(Items.COOKED_PORKCHOP, 1);
            if (item == Items.CHICKEN) return new ItemStack(Items.COOKED_CHICKEN, 1);
            if (item == Items.MUTTON) return new ItemStack(Items.COOKED_MUTTON, 1);
            if (item == Items.POTATO) return new ItemStack(Items.BAKED_POTATO, 1);
            if (item == Items.FISH) return new ItemStack(Items.COOKED_FISH, 1);
            return ItemStack.EMPTY;
        }

        return ItemStack.EMPTY;
    }

    private void syncToClient() {
        if (world != null && !world.isRemote) {
            IBlockState s = world.getBlockState(pos);
            world.notifyBlockUpdate(pos, s, s, 3);
        }
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound compound) {
        super.writeToNBT(compound);
        compound.setInteger("CookProgress", cookProgress);
        compound.setInteger("MaxCookTicks", maxCookTicks);
        compound.setInteger("PowerState", powerState);
        ItemStackHelper.saveAllItems(compound, inventory);
        return compound;
    }

    @Override
    public void readFromNBT(NBTTagCompound compound) {
        super.readFromNBT(compound);
        cookProgress = compound.getInteger("CookProgress");
        maxCookTicks = Math.max(1, compound.getInteger("MaxCookTicks"));
        powerState = compound.getInteger("PowerState");
        inventory = NonNullList.withSize(TOTAL_SLOTS, ItemStack.EMPTY);
        ItemStackHelper.loadAllItems(compound, inventory);
    }

    @Override
    public NBTTagCompound getUpdateTag() {
        return writeToNBT(new NBTTagCompound());
    }

    @Nullable
    @Override
    public SPacketUpdateTileEntity getUpdatePacket() {
        return new SPacketUpdateTileEntity(pos, 1, getUpdateTag());
    }

    @Override
    public void onDataPacket(NetworkManager net, SPacketUpdateTileEntity pkt) {
        readFromNBT(pkt.getNbtCompound());
    }

    // --- IInventory ---
    @Override
    public int getSizeInventory() {
        return TOTAL_SLOTS;
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack s : inventory) {
            if (!s.isEmpty()) return false;
        }
        return true;
    }

    @Override
    public ItemStack getStackInSlot(int index) {
        return inventory.get(index);
    }

    @Override
    public ItemStack decrStackSize(int index, int count) {
        ItemStack stack = ItemStackHelper.getAndSplit(inventory, index, count);
        if (!stack.isEmpty()) {
            markDirty();
            syncToClient();
        }
        return stack;
    }

    @Override
    public ItemStack removeStackFromSlot(int index) {
        ItemStack stack = ItemStackHelper.getAndRemove(inventory, index);
        markDirty();
        syncToClient();
        return stack;
    }

    @Override
    public void setInventorySlotContents(int index, ItemStack stack) {
        inventory.set(index, stack);
        if (stack.getCount() > getInventoryStackLimit()) {
            stack.setCount(getInventoryStackLimit());
        }
        markDirty();
        syncToClient();
    }

    @Override
    public int getInventoryStackLimit() {
        return 64;
    }

    @Override
    public boolean isUsableByPlayer(EntityPlayer player) {
        return world != null && world.getTileEntity(pos) == this
            && player.getDistanceSq(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D) <= 64.0D;
    }

    @Override
    public void openInventory(EntityPlayer player) {}

    @Override
    public void closeInventory(EntityPlayer player) {}

    @Override
    public boolean isItemValidForSlot(int index, ItemStack stack) {
        return index < INPUT_SLOTS;
    }

    @Override
    public int getField(int id) {
        if (id == 0) return cookProgress;
        if (id == 1) return maxCookTicks;
        if (id == 2) return powerState;
        return 0;
    }

    @Override
    public void setField(int id, int value) {
        if (id == 0) cookProgress = value;
        else if (id == 1) maxCookTicks = Math.max(1, value);
        else if (id == 2) powerState = value;
    }

    @Override
    public int getFieldCount() {
        return 3;
    }

    @Override
    public void clear() {
        inventory.clear();
    }

    @Override
    public String getName() {
        if (world != null) {
            Block b = world.getBlockState(pos).getBlock();
            if (b == BtwRegistry.CAULDRON) return "BTW Cauldron";
            if (b == BtwRegistry.CRUCIBLE) return "Soulforged Crucible";
            if (b == BtwRegistry.MILL_STONE) return "Mill Stone";
            if (b == BtwRegistry.KILN_BRICK) return "Multi-Block Kiln";
            if (b == BtwRegistry.BRICK_OVEN) return "Brick Oven";
        }
        return "BTW Machine";
    }

    @Override
    public boolean hasCustomName() {
        return false;
    }

    @Override
    public ITextComponent getDisplayName() {
        return new TextComponentString(getName());
    }
}
