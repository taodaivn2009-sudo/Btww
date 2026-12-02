package com.wolfforge.btw.block;

import com.wolfforge.btw.registry.BtwRegistry;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.play.server.SPacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;
import net.minecraft.util.math.BlockPos;

import javax.annotation.Nullable;

/**
 * BTW Mechanical Bellows: when mechanically powered, pumps air in/out (animated in RenderBellowsTesr)
 * and upgrades Hibachi fire in front into Stoked Fire!
 */
public class TileBellows extends TileEntity implements ITickable {
    private boolean pumping = false;

    public boolean isPumping() {
        return pumping;
    }

    @Override
    public void update() {
        if (world == null || world.isRemote) return;
        if (world.getTotalWorldTime() % 20 != 0) return;

        boolean powered = MechanicalHelper.hasMechanicalInput(world, pos);
        if (powered != pumping) {
            pumping = powered;
            markDirty();
            IBlockState s = world.getBlockState(pos);
            world.notifyBlockUpdate(pos, s, s, 3);
        }
        if (!powered) return;

        IBlockState selfState = world.getBlockState(pos);
        if (!(selfState.getBlock() instanceof BlockBellows)) return;
        EnumFacing facing = selfState.getValue(BlockBellows.FACING);

        for (int dist = 1; dist <= 3; dist++) {
            BlockPos target = pos.offset(facing, dist);
            Block b = world.getBlockState(target).getBlock();
            Block below = world.getBlockState(target.down()).getBlock();
            if (below == BtwRegistry.HIBACHI && (b == Blocks.FIRE || b == Blocks.AIR)) {
                world.setBlockState(target, BtwRegistry.STOKED_FIRE.getDefaultState(), 3);
            }
        }
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound compound) {
        super.writeToNBT(compound);
        compound.setBoolean("Pumping", pumping);
        return compound;
    }

    @Override
    public void readFromNBT(NBTTagCompound compound) {
        super.readFromNBT(compound);
        pumping = compound.getBoolean("Pumping");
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
