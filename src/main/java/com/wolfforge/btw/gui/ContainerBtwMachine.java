package com.wolfforge.btw.gui;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IContainerListener;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

/**
 * Shared multi-slot Forge Container for all BTW machines:
 * - GUI_PROCESSOR (0): 3x3 input grid (0..8) + 3 output slots (9..11) — Cauldron, Crucible, Mill Stone, Brick Oven, Kiln
 * - GUI_HOPPER (1):    2x9 storage grid (0..17) + 1 filter slot (18) — BTW Filtered Hopper
 * - GUI_DISPENSER (2): 3x3 block grid (0..8) — BTW Block Dispenser
 */
public class ContainerBtwMachine extends Container {
    public static final int GUI_PROCESSOR = 0;
    public static final int GUI_HOPPER = 1;
    public static final int GUI_DISPENSER = 2;

    private final IInventory machineInv;
    private final int guiType;
    private final int machineSlotCount;

    private int lastCookProgress = -1;
    private int lastMaxCookTicks = -1;
    private int lastPowerState = -1;

    public ContainerBtwMachine(InventoryPlayer playerInv, IInventory machineInv, int guiType) {
        this.machineInv = machineInv;
        this.guiType = guiType;
        this.machineSlotCount = machineInv.getSizeInventory();

        if (guiType == GUI_PROCESSOR) {
            // 3x3 input slots (0..8)
            for (int row = 0; row < 3; row++) {
                for (int col = 0; col < 3; col++) {
                    addSlotToContainer(new Slot(machineInv, row * 3 + col, 26 + col * 18, 20 + row * 18));
                }
            }
            // 3 output slots (9..11) — output-only (cannot place manually)
            for (int i = 0; i < 3; i++) {
                addSlotToContainer(new OutputOnlySlot(machineInv, 9 + i, 126, 20 + i * 18));
            }
        } else if (guiType == GUI_HOPPER) {
            // 2x9 storage slots (0..17)
            for (int row = 0; row < 2; row++) {
                for (int col = 0; col < 9; col++) {
                    addSlotToContainer(new Slot(machineInv, row * 9 + col, 8 + col * 18, 18 + row * 18));
                }
            }
            // Filter slot (18)
            addSlotToContainer(new Slot(machineInv, 18, 80, 58));
        } else {
            // 3x3 Block Dispenser slots (0..8)
            for (int row = 0; row < 3; row++) {
                for (int col = 0; col < 3; col++) {
                    addSlotToContainer(new Slot(machineInv, row * 3 + col, 62 + col * 18, 20 + row * 18));
                }
            }
        }

        // Player Inventory (27 slots)
        int playerInvY = 84;
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlotToContainer(new Slot(playerInv, col + row * 9 + 9, 8 + col * 18, playerInvY + row * 18));
            }
        }

        // Player Hotbar (9 slots)
        for (int col = 0; col < 9; col++) {
            addSlotToContainer(new Slot(playerInv, col, 8 + col * 18, playerInvY + 58));
        }
    }

    public IInventory getMachineInventory() {
        return machineInv;
    }

    public int getGuiType() {
        return guiType;
    }

    @Override
    public void detectAndSendChanges() {
        super.detectAndSendChanges();
        int prog = machineInv.getField(0);
        int maxT = machineInv.getField(1);
        int pwr = machineInv.getField(2);

        for (int i = 0; i < this.listeners.size(); i++) {
            IContainerListener listener = this.listeners.get(i);
            if (prog != lastCookProgress) {
                listener.sendWindowProperty(this, 0, prog);
            }
            if (maxT != lastMaxCookTicks) {
                listener.sendWindowProperty(this, 1, maxT);
            }
            if (pwr != lastPowerState) {
                listener.sendWindowProperty(this, 2, pwr);
            }
        }
        lastCookProgress = prog;
        lastMaxCookTicks = maxT;
        lastPowerState = pwr;
    }

    @Override
    public void updateProgressBar(int id, int data) {
        machineInv.setField(id, data);
    }

    @Override
    public boolean canInteractWith(EntityPlayer playerIn) {
        return machineInv.isUsableByPlayer(playerIn);
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer playerIn, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = this.inventorySlots.get(index);
        if (slot != null && slot.getHasStack()) {
            ItemStack current = slot.getStack();
            result = current.copy();

            if (index < machineSlotCount) {
                // Move from machine to player inventory
                if (!this.mergeItemStack(current, machineSlotCount, this.inventorySlots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else {
                // Move from player inventory into machine input slots
                int insertLimit = (guiType == GUI_PROCESSOR) ? 9 : (guiType == GUI_HOPPER ? 18 : 9);
                if (!this.mergeItemStack(current, 0, insertLimit, false)) {
                    return ItemStack.EMPTY;
                }
            }

            if (current.isEmpty()) {
                slot.putStack(ItemStack.EMPTY);
            } else {
                slot.onSlotChanged();
            }
        }
        return result;
    }

    private static class OutputOnlySlot extends Slot {
        public OutputOnlySlot(IInventory inventoryIn, int index, int xPosition, int yPosition) {
            super(inventoryIn, index, xPosition, yPosition);
        }

        @Override
        public boolean isItemValid(ItemStack stack) {
            return false;
        }
    }
}
