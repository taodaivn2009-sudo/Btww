package com.wolfforge.btw.block;

import com.wolfforge.btw.common.BtwConfig;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ITickable;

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
        if (!world.canSeeSky(pos.up())) {
            currentTorque = 0;
            overloaded = false;
            return;
        }
        if (world.isThundering()) {
            currentTorque = Math.round(BtwConfig.windmillTorque * 1.85f);
            overloaded = true;
        } else if (world.isRaining()) {
            currentTorque = Math.round(BtwConfig.windmillTorque * 1.25f);
            overloaded = false;
        } else {
            currentTorque = BtwConfig.windmillTorque;
            overloaded = false;
        }
    }
}
