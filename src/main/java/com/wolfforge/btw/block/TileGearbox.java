package com.wolfforge.btw.block;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;

public class TileGearbox extends TileEntity {
    private int outputTorque = 0;
    private boolean disengaged = false;

    public int getOutputTorque() {
        return outputTorque;
    }

    public void setOutputTorque(int outputTorque) {
        if (this.outputTorque != outputTorque) {
            this.outputTorque = outputTorque;
            markDirty();
        }
    }

    public boolean isDisengaged() {
        return disengaged;
    }

    public void setDisengaged(boolean disengaged) {
        if (this.disengaged != disengaged) {
            this.disengaged = disengaged;
            markDirty();
        }
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound compound) {
        super.writeToNBT(compound);
        compound.setInteger("OutputTorque", outputTorque);
        compound.setBoolean("Disengaged", disengaged);
        return compound;
    }

    @Override
    public void readFromNBT(NBTTagCompound compound) {
        super.readFromNBT(compound);
        outputTorque = compound.getInteger("OutputTorque");
        disengaged = compound.getBoolean("Disengaged");
    }
}
