package com.wolfforge.btw.block;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ITickable;

public class TileHandCrank extends TileEntity implements ITickable {
    private int activeTicks = 0;

    public void crank() {
        activeTicks = 45;
        markDirty();
    }

    public int getCurrentTorque() {
        return activeTicks > 0 ? 40 : 0;
    }

    @Override
    public void update() {
        if (world == null || world.isRemote) return;
        if (activeTicks > 0) {
            activeTicks--;
        }
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound compound) {
        super.writeToNBT(compound);
        compound.setInteger("ActiveTicks", activeTicks);
        return compound;
    }

    @Override
    public void readFromNBT(NBTTagCompound compound) {
        super.readFromNBT(compound);
        activeTicks = compound.getInteger("ActiveTicks");
    }
}
