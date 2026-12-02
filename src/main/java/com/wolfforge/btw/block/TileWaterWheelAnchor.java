package com.wolfforge.btw.block;

import com.wolfforge.btw.common.BtwConfig;
import net.minecraft.block.material.Material;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;

public class TileWaterWheelAnchor extends TileEntity implements ITickable {
    private int currentTorque = 0;

    public int getCurrentTorque() {
        return currentTorque;
    }

    @Override
    public void update() {
        if (world == null || world.isRemote) return;
        if (world.getTotalWorldTime() % 20 != 0) return;
        boolean touchingWater = false;
        for (EnumFacing face : EnumFacing.VALUES) {
            if (world.getBlockState(pos.offset(face)).getMaterial() == Material.WATER) {
                touchingWater = true;
                break;
            }
        }
        currentTorque = touchingWater ? BtwConfig.waterWheelTorque : 0;
    }
}
