package com.wolfforge.btw.block;

import com.wolfforge.btw.registry.BtwRegistry;
import net.minecraft.block.Block;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ITickable;
import net.minecraft.util.math.BlockPos;

/**
 * Mechanically powered BTW Turntable: shapes Clay placed on top into Unfired Pottery.
 */
public class TileTurntable extends TileEntity implements ITickable {
    private int spinTicks = 0;
    private int speedSetting = 0; // 0 = Crucible, 1 = Planter, 2 = Urn

    public void cycleSetting() {
        speedSetting = (speedSetting + 1) % 3;
        markDirty();
    }

    public int getSpeedSetting() {
        return speedSetting;
    }

    @Override
    public void update() {
        if (world == null || world.isRemote) return;
        if (!MechanicalHelper.hasMechanicalInput(world, pos)) {
            spinTicks = 0;
            return;
        }
        BlockPos abovePos = pos.up();
        Block above = world.getBlockState(abovePos).getBlock();
        if (above != Blocks.CLAY) {
            spinTicks = 0;
            return;
        }
        spinTicks++;
        if (spinTicks >= 160) {
            spinTicks = 0;
            world.setBlockToAir(abovePos);
            ItemStack shaped;
            if (speedSetting == 0) {
                shaped = new ItemStack(BtwRegistry.UNFIRED_CRUCIBLE, 1);
            } else if (speedSetting == 1) {
                shaped = new ItemStack(BtwRegistry.UNFIRED_PLANTER, 1);
            } else {
                shaped = new ItemStack(BtwRegistry.UNFIRED_URN, 1);
            }
            EntityItem drop = new EntityItem(world, abovePos.getX() + 0.5, abovePos.getY() + 0.3, abovePos.getZ() + 0.5, shaped);
            world.spawnEntity(drop);
            // Classic clay waste drop
            world.spawnEntity(new EntityItem(world, abovePos.getX() + 0.5, abovePos.getY() + 0.5, abovePos.getZ() + 0.5, new ItemStack(Items.CLAY_BALL, 1)));
        }
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound compound) {
        super.writeToNBT(compound);
        compound.setInteger("SpinTicks", spinTicks);
        compound.setInteger("SpeedSetting", speedSetting);
        return compound;
    }

    @Override
    public void readFromNBT(NBTTagCompound compound) {
        super.readFromNBT(compound);
        spinTicks = compound.getInteger("SpinTicks");
        speedSetting = compound.getInteger("SpeedSetting");
    }
}
