package com.wolfforge.btw.server;

import com.wolfforge.btw.block.BlockMechanicalAxle;
import com.wolfforge.btw.block.TileMechanicalAxle;
import com.wolfforge.btw.common.BtwConfig;
import net.minecraft.block.state.IBlockState;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

public class MechanicalNetworkEngine {
    @SubscribeEvent
    public void onWorldTick(TickEvent.WorldTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.world.isRemote) {
            return;
        }
        World world = event.world;
        if (world.getTotalWorldTime() % 20 != 0) {
            return;
        }

        boolean storming = world.isThundering();
        int baseTorque = storming
            ? Math.round(BtwConfig.windmillTorque * 1.85f)
            : (world.isRaining() ? Math.round(BtwConfig.windmillTorque * 1.25f) : BtwConfig.windmillTorque);

        for (int i = 0; i < world.loadedTileEntityList.size(); i++) {
            TileEntity te = world.loadedTileEntityList.get(i);
            if (!(te instanceof TileMechanicalAxle)) {
                continue;
            }
            TileMechanicalAxle axle = (TileMechanicalAxle) te;
            BlockPos pos = axle.getPos();
            if (BtwConfig.axleOverloadSnap && storming && world.canSeeSky(pos.up())) {
                world.destroyBlock(pos, true);
                continue;
            }
            axle.setCurrentTorque(baseTorque);
            IBlockState state = world.getBlockState(pos);
            if (state.getBlock() instanceof BlockMechanicalAxle && !state.getValue(BlockMechanicalAxle.POWERED)) {
                world.setBlockState(pos, state.withProperty(BlockMechanicalAxle.POWERED, Boolean.TRUE), 3);
            }
        }
    }
}
