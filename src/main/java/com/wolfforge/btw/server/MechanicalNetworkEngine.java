package com.wolfforge.btw.server;

import com.wolfforge.btw.block.BlockMechanicalAxle;
import com.wolfforge.btw.block.TileGearbox;
import com.wolfforge.btw.block.TileHandCrank;
import com.wolfforge.btw.block.TileMechanicalAxle;
import com.wolfforge.btw.block.TileWaterWheelAnchor;
import com.wolfforge.btw.block.TileWindmillAnchor;
import com.wolfforge.btw.common.BtwConfig;
import net.minecraft.block.state.IBlockState;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/**
 * True 3D Mechanical Torque Propagation Engine:
 * - Propagates torque from Windmill Anchor, Water Wheel Anchor, and Hand Crank
 * - Enforces BTW 3-Axle Chain Limit (4th consecutive wooden axle snaps!)
 * - Gearboxes relay power, reset the 3-axle chain limit, and act as Redstone Clutches
 * - Thunderstorms overload Windmill networks unless disengaged by a Redstone Gearbox!
 */
public class MechanicalNetworkEngine {

    @SubscribeEvent
    public void onWorldTick(TickEvent.WorldTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.world.isRemote) {
            return;
        }
        World world = event.world;
        if (world.getTotalWorldTime() % 10 != 0) {
            return;
        }

        // Step 1: Update Gearboxes (redstone clutch & torque relay)
        for (int i = 0; i < world.loadedTileEntityList.size(); i++) {
            TileEntity te = world.loadedTileEntityList.get(i);
            if (!(te instanceof TileGearbox)) continue;
            TileGearbox gb = (TileGearbox) te;
            BlockPos pos = gb.getPos();
            boolean redstoneClutch = world.isBlockPowered(pos);
            gb.setDisengaged(redstoneClutch);
            if (redstoneClutch) {
                gb.setOutputTorque(0);
                continue;
            }
            int maxIn = 0;
            for (EnumFacing face : EnumFacing.VALUES) {
                TileEntity nb = world.getTileEntity(pos.offset(face));
                if (nb instanceof TileWindmillAnchor) {
                    maxIn = Math.max(maxIn, ((TileWindmillAnchor) nb).getCurrentTorque());
                } else if (nb instanceof TileWaterWheelAnchor) {
                    maxIn = Math.max(maxIn, ((TileWaterWheelAnchor) nb).getCurrentTorque());
                } else if (nb instanceof TileHandCrank) {
                    maxIn = Math.max(maxIn, ((TileHandCrank) nb).getCurrentTorque());
                } else if (nb instanceof TileMechanicalAxle) {
                    maxIn = Math.max(maxIn, ((TileMechanicalAxle) nb).getCurrentTorque());
                }
            }
            gb.setOutputTorque(maxIn);
        }

        // Step 2: Propagate Torque along Mechanical Axles with 3-Axle Chain & Storm Overload Check
        for (int i = 0; i < world.loadedTileEntityList.size(); i++) {
            TileEntity te = world.loadedTileEntityList.get(i);
            if (!(te instanceof TileMechanicalAxle)) continue;
            TileMechanicalAxle axle = (TileMechanicalAxle) te;
            BlockPos pos = axle.getPos();
            IBlockState state = world.getBlockState(pos);
            if (!(state.getBlock() instanceof BlockMechanicalAxle)) continue;

            EnumFacing.Axis axis = state.getValue(BlockMechanicalAxle.AXIS);
            int bestTorque = 0;
            int bestChain = 99;
            boolean stormOverload = false;

            for (EnumFacing face : getFacesForAxis(axis)) {
                TileEntity nb = world.getTileEntity(pos.offset(face));
                if (nb instanceof TileWindmillAnchor) {
                    TileWindmillAnchor wm = (TileWindmillAnchor) nb;
                    if (wm.getCurrentTorque() > bestTorque) {
                        bestTorque = wm.getCurrentTorque();
                        bestChain = 1;
                        stormOverload = wm.isOverloaded();
                    }
                } else if (nb instanceof TileWaterWheelAnchor) {
                    int t = ((TileWaterWheelAnchor) nb).getCurrentTorque();
                    if (t > bestTorque) {
                        bestTorque = t;
                        bestChain = 1;
                    }
                } else if (nb instanceof TileHandCrank) {
                    int t = ((TileHandCrank) nb).getCurrentTorque();
                    if (t > bestTorque) {
                        bestTorque = t;
                        bestChain = 1;
                    }
                } else if (nb instanceof TileGearbox) {
                    TileGearbox gb = (TileGearbox) nb;
                    if (!gb.isDisengaged() && gb.getOutputTorque() > bestTorque) {
                        bestTorque = gb.getOutputTorque();
                        bestChain = 1; // Gearbox resets 3-axle chain!
                        if (bestTorque > Math.round(BtwConfig.windmillTorque * 1.5f)) {
                            stormOverload = true;
                        }
                    }
                } else if (nb instanceof TileMechanicalAxle) {
                    TileMechanicalAxle prev = (TileMechanicalAxle) nb;
                    int prevTorque = prev.getCurrentTorque();
                    int nextChain = prev.getChainLength() + 1;
                    if (prevTorque > 0 && nextChain < bestChain) {
                        bestTorque = prevTorque;
                        bestChain = nextChain;
                        if (prevTorque > Math.round(BtwConfig.windmillTorque * 1.5f)) {
                            stormOverload = true;
                        }
                    }
                }
            }

            // Classic BTW Axle Snap: chain > 3 OR storm overload
            if (BtwConfig.axleOverloadSnap && bestTorque > 0
                && (bestChain > BtwConfig.maxAxleChainLength || stormOverload)) {
                world.destroyBlock(pos, true);
                continue;
            }

            axle.setCurrentTorque(bestTorque);
            axle.setChainLength(bestTorque > 0 ? bestChain : 0);

            boolean shouldBePowered = bestTorque > 0;
            if (state.getValue(BlockMechanicalAxle.POWERED) != shouldBePowered) {
                world.setBlockState(pos, state.withProperty(BlockMechanicalAxle.POWERED, shouldBePowered), 3);
            }
        }
    }

    private EnumFacing[] getFacesForAxis(EnumFacing.Axis axis) {
        if (axis == EnumFacing.Axis.X) {
            return new EnumFacing[]{EnumFacing.WEST, EnumFacing.EAST};
        }
        if (axis == EnumFacing.Axis.Z) {
            return new EnumFacing[]{EnumFacing.NORTH, EnumFacing.SOUTH};
        }
        return new EnumFacing[]{EnumFacing.DOWN, EnumFacing.UP};
    }
}
