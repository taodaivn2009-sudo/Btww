package com.wolfforge.btw.gui;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.IGuiHandler;

import javax.annotation.Nullable;
import java.lang.reflect.Constructor;

/**
 * Dual-JAR safe Forge IGuiHandler:
 * - Server returns ContainerBtwMachine directly
 * - Client instantiates com.wolfforge.btw.client.GuiBtwMachine via reflection so Server-Full never references client GUI classes
 */
public class BtwGuiHandler implements IGuiHandler {

    @Nullable
    @Override
    public Object getServerGuiElement(int ID, EntityPlayer player, World world, int x, int y, int z) {
        TileEntity te = world.getTileEntity(new BlockPos(x, y, z));
        if (te instanceof IInventory) {
            return new ContainerBtwMachine(player.inventory, (IInventory) te, ID);
        }
        return null;
    }

    @Nullable
    @Override
    public Object getClientGuiElement(int ID, EntityPlayer player, World world, int x, int y, int z) {
        TileEntity te = world.getTileEntity(new BlockPos(x, y, z));
        if (te instanceof IInventory) {
            try {
                Class<?> guiClass = Class.forName("com.wolfforge.btw.client.GuiBtwMachine");
                Constructor<?> ctor = guiClass.getConstructor(InventoryPlayer.class, IInventory.class, int.class);
                return ctor.newInstance(player.inventory, (IInventory) te, ID);
            } catch (Exception ignored) {
                return null;
            }
        }
        return null;
    }
}
