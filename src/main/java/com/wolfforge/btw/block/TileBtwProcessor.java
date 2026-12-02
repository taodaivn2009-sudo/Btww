package com.wolfforge.btw.block;

import com.wolfforge.btw.common.BtwConfig;
import com.wolfforge.btw.registry.BtwRegistry;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ITickable;

public class TileBtwProcessor extends TileEntity implements ITickable {
    private int cookProgress = 0;
    private ItemStack inputStack = ItemStack.EMPTY;
    private ItemStack outputStack = ItemStack.EMPTY;

    @Override
    public void update() {
        if (world == null || world.isRemote) {
            return;
        }
        if (inputStack.isEmpty()) {
            cookProgress = 0;
            return;
        }

        Block below = world.getBlockState(pos.down()).getBlock();
        boolean hasFireBelow = below == Blocks.FIRE || below == BtwRegistry.CAMPFIRE;
        if (!hasFireBelow) {
            if (cookProgress > 0) cookProgress--;
            return;
        }

        Block self = world.getBlockState(pos).getBlock();
        int targetTicks = (self == BtwRegistry.CRUCIBLE)
            ? BtwConfig.crucibleSmeltTicks
            : BtwConfig.kilnCookTicks;

        cookProgress++;
        if (cookProgress >= targetTicks) {
            cookProgress = 0;
            ItemStack result = resolveRecipe(self, inputStack);
            if (!result.isEmpty() && outputStack.isEmpty()) {
                inputStack.shrink(1);
                outputStack = result;
                markDirty();
            }
        }
    }

    private ItemStack resolveRecipe(Block machine, ItemStack input) {
        if (machine == BtwRegistry.KILN_BRICK && input.getItem() == BtwRegistry.UNFIRED_URN) {
            return new ItemStack(BtwRegistry.FIRED_URN);
        }
        if (machine == BtwRegistry.CRUCIBLE && input.getItem() == Items.IRON_INGOT) {
            return new ItemStack(BtwRegistry.SOULFORGED_STEEL);
        }
        if ((machine == BtwRegistry.BRICK_OVEN || machine == BtwRegistry.CAULDRON)
            && input.getItem() == Items.BEEF) {
            return new ItemStack(Items.COOKED_BEEF);
        }
        return ItemStack.EMPTY;
    }

    public boolean insertItem(ItemStack stack) {
        if (inputStack.isEmpty() && !stack.isEmpty()) {
            inputStack = stack.copy();
            inputStack.setCount(1);
            markDirty();
            return true;
        }
        return false;
    }

    public ItemStack extractOutput() {
        ItemStack out = outputStack;
        outputStack = ItemStack.EMPTY;
        markDirty();
        return out;
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound compound) {
        super.writeToNBT(compound);
        compound.setInteger("CookProgress", cookProgress);
        compound.setTag("Input", inputStack.writeToNBT(new NBTTagCompound()));
        compound.setTag("Output", outputStack.writeToNBT(new NBTTagCompound()));
        return compound;
    }

    @Override
    public void readFromNBT(NBTTagCompound compound) {
        super.readFromNBT(compound);
        cookProgress = compound.getInteger("CookProgress");
        inputStack = new ItemStack(compound.getCompoundTag("Input"));
        outputStack = new ItemStack(compound.getCompoundTag("Output"));
    }
}
