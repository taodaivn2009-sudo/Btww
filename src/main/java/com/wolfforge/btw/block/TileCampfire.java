package com.wolfforge.btw.block;

import com.wolfforge.btw.common.BtwConfig;
import com.wolfforge.btw.registry.BtwRegistry;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ITickable;

public class TileCampfire extends TileEntity implements ITickable {
    private int fuelTicks = 0;
    private int cookTicks = 0;
    private ItemStack spitStack = ItemStack.EMPTY;
    private ItemStack cookedStack = ItemStack.EMPTY;

    @Override
    public void update() {
        if (world == null || world.isRemote) {
            return;
        }
        IBlockState state = world.getBlockState(pos);
        if (!(state.getBlock() instanceof BlockCampfire)) {
            return;
        }
        boolean lit = state.getValue(BlockCampfire.LIT);
        if (!lit) {
            cookTicks = 0;
            return;
        }

        // Rain extinguishes exposed campfires (classic BTW)
        if (world.isRainingAt(pos.up())) {
            fuelTicks = 0;
            world.setBlockState(pos, state.withProperty(BlockCampfire.LIT, Boolean.FALSE), 3);
            markDirty();
            return;
        }

        if (fuelTicks > 0) {
            fuelTicks--;
        } else {
            world.setBlockState(pos, state.withProperty(BlockCampfire.LIT, Boolean.FALSE), 3);
            markDirty();
            return;
        }

        if (!spitStack.isEmpty() && cookedStack.isEmpty()) {
            cookTicks++;
            if (cookTicks >= BtwConfig.campfireCookTicks) {
                cookTicks = 0;
                ItemStack result = resolveCampfireFood(spitStack);
                if (!result.isEmpty()) {
                    spitStack.shrink(1);
                    cookedStack = result;
                    markDirty();
                }
            }
        }
    }

    public static ItemStack resolveCampfireFood(ItemStack input) {
        Item item = input.getItem();
        if (item == Items.BEEF) return new ItemStack(Items.COOKED_BEEF);
        if (item == Items.PORKCHOP) return new ItemStack(Items.COOKED_PORKCHOP);
        if (item == Items.CHICKEN) return new ItemStack(Items.COOKED_CHICKEN);
        if (item == Items.MUTTON) return new ItemStack(Items.COOKED_MUTTON);
        if (item == Items.RABBIT) return new ItemStack(Items.COOKED_RABBIT);
        if (item == Items.FISH) return new ItemStack(Items.COOKED_FISH);
        if (item == Items.POTATO) return new ItemStack(Items.BAKED_POTATO);
        if (item == BtwRegistry.BREAD_DOUGH) return new ItemStack(Items.BREAD);
        if (item == Items.ROTTEN_FLESH) return new ItemStack(BtwRegistry.CURED_MEAT);
        return ItemStack.EMPTY;
    }

    public void ignite() {
        fuelTicks = Math.max(fuelTicks, BtwConfig.campfireFuelTicks);
        markDirty();
    }

    public boolean addFuel(ItemStack stack) {
        int bonus = 0;
        Item item = stack.getItem();
        if (item == BtwRegistry.BARK || item == BtwRegistry.SAWDUST) bonus = 800;
        else if (item == Items.STICK) bonus = 400;
        else if (item == Items.COAL) bonus = 2400;
        else if (item == BtwRegistry.NETHERCOAL) bonus = 4800;
        if (bonus > 0) {
            fuelTicks = Math.min(24000, fuelTicks + bonus);
            markDirty();
            return true;
        }
        return false;
    }

    public boolean insertSpitFood(ItemStack stack) {
        if (spitStack.isEmpty() && cookedStack.isEmpty() && !resolveCampfireFood(stack).isEmpty()) {
            spitStack = stack.copy();
            spitStack.setCount(1);
            cookTicks = 0;
            markDirty();
            return true;
        }
        return false;
    }

    public ItemStack extractCooked() {
        if (!cookedStack.isEmpty()) {
            ItemStack out = cookedStack;
            cookedStack = ItemStack.EMPTY;
            markDirty();
            return out;
        }
        return ItemStack.EMPTY;
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound compound) {
        super.writeToNBT(compound);
        compound.setInteger("Fuel", fuelTicks);
        compound.setInteger("Cook", cookTicks);
        compound.setTag("Spit", spitStack.writeToNBT(new NBTTagCompound()));
        compound.setTag("Cooked", cookedStack.writeToNBT(new NBTTagCompound()));
        return compound;
    }

    @Override
    public void readFromNBT(NBTTagCompound compound) {
        super.readFromNBT(compound);
        fuelTicks = compound.getInteger("Fuel");
        cookTicks = compound.getInteger("Cook");
        spitStack = new ItemStack(compound.getCompoundTag("Spit"));
        cookedStack = new ItemStack(compound.getCompoundTag("Cooked"));
    }
}
