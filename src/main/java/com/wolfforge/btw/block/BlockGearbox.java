package com.wolfforge.btw.block;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import javax.annotation.Nullable;

/**
 * BTW Gearbox: relays mechanical power in any direction, resets the 3-axle chain limit,
 * and acts as a Redstone Clutch (disengages when redstone-powered to survive storms!).
 */
public class BlockGearbox extends Block {
    public BlockGearbox() {
        super(Material.WOOD);
        setHardness(2.0f);
    }

    @Override
    public boolean hasTileEntity(IBlockState state) {
        return true;
    }

    @Nullable
    @Override
    public TileEntity createTileEntity(World world, IBlockState state) {
        return new TileGearbox();
    }
}
