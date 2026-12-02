package com.wolfforge.btw.block;

import net.minecraft.block.state.IBlockState;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.play.server.SPacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;

import javax.annotation.Nullable;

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
            if (world != null && !world.isRemote) {
                IBlockState s = world.getBlockState(pos);
                world.notifyBlockUpdate(pos, s, s, 3);
            }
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
}
