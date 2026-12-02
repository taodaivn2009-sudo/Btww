package com.wolfforge.btw.block;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;

public class TileMechanicalAxle extends TileEntity {
    private int currentTorque = 0;
    private int chainLength = 0;

    public int getCurrentTorque() {
        return currentTorque;
    }

    public void setCurrentTorque(int torque) {
        if (this.currentTorque != torque) {
            this.currentTorque = torque;
            markDirty();
        }
    }

    public int getChainLength() {
        return chainLength;
    }

    public void setChainLength(int chainLength) {
        if (this.chainLength != chainLength) {
            this.chainLength = chainLength;
            markDirty();
        }
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound compound) {
        super.writeToNBT(compound);
        compound.setInteger("Torque", currentTorque);
        compound.setInteger("ChainLength", chainLength);
        return compound;
    }

    @Override
    public void readFromNBT(NBTTagCompound compound) {
        super.readFromNBT(compound);
        this.currentTorque = compound.getInteger("Torque");
        this.chainLength = compound.getInteger("ChainLength");
    }
}
