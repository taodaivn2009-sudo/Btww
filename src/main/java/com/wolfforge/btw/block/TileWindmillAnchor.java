package com.wolfforge.btw.block;

import com.wolfforge.btw.common.BtwConfig;
import net.minecraft.block.state.IBlockState;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.play.server.SPacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ITickable;
import net.minecraft.util.math.AxisAlignedBB;

import javax.annotation.Nullable;

public class TileWindmillAnchor extends TileEntity implements ITickable {
    private int currentTorque = 0;
    private boolean overloaded = false;

    public int getCurrentTorque() {
        return currentTorque;
    }

    public boolean isOverloaded() {
        return overloaded;
    }

    @Override
    public void update() {
        if (world == null || world.isRemote) return;
        if (world.getTotalWorldTime() % 20 != 0) return;

        int nextTorque;
        boolean nextOverload;
        if (!world.canSeeSky(pos.up())) {
            nextTorque = 0;
            nextOverload = false;
        } else if (world.isThundering()) {
            nextTorque = Math.round(BtwConfig.windmillTorque * 1.85f);
            nextOverload = true;
        } else if (world.isRaining()) {
            nextTorque = Math.round(BtwConfig.windmillTorque * 1.25f);
            nextOverload = false;
        } else {
            nextTorque = BtwConfig.windmillTorque;
            nextOverload = false;
        }

        if (nextTorque != currentTorque || nextOverload != overloaded) {
            currentTorque = nextTorque;
            overloaded = nextOverload;
            markDirty();
            IBlockState s = world.getBlockState(pos);
            world.notifyBlockUpdate(pos, s, s, 3);
        }
    }

    @Override
    public AxisAlignedBB getRenderBoundingBox() {
        return INFINITE_EXTENT_AABB;
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound compound) {
        super.writeToNBT(compound);
        compound.setInteger("Torque", currentTorque);
        compound.setBoolean("Overloaded", overloaded);
        return compound;
    }

    @Override
    public void readFromNBT(NBTTagCompound compound) {
        super.readFromNBT(compound);
        currentTorque = compound.getInteger("Torque");
        overloaded = compound.getBoolean("Overloaded");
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
