package com.wolfforge.btw.block;

import com.wolfforge.btw.registry.BtwRegistry;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import javax.annotation.Nullable;

public class BlockCampfire extends Block {
    public static final PropertyBool LIT = PropertyBool.create("lit");

    public BlockCampfire() {
        super(Material.WOOD);
        setHardness(1.2f);
        setDefaultState(this.blockState.getBaseState().withProperty(LIT, Boolean.FALSE));
    }

    @Override
    public boolean isOpaqueCube(IBlockState state) { return false; }

    @Override
    public boolean isFullCube(IBlockState state) { return false; }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, LIT);
    }

    @Override
    public IBlockState getStateFromMeta(int meta) {
        return getDefaultState().withProperty(LIT, (meta & 1) == 1);
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return state.getValue(LIT) ? 1 : 0;
    }

    @Override
    public int getLightValue(IBlockState state) {
        return state.getValue(LIT) ? 14 : 0;
    }

    @Override
    public boolean hasTileEntity(IBlockState state) {
        return true;
    }

    @Nullable
    @Override
    public TileEntity createTileEntity(World world, IBlockState state) {
        return new TileCampfire();
    }

    @Override
    public boolean onBlockActivated(World worldIn, BlockPos pos, IBlockState state, EntityPlayer playerIn,
                                    EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
        if (worldIn.isRemote) {
            return true;
        }
        ItemStack held = playerIn.getHeldItem(hand);
        TileEntity te = worldIn.getTileEntity(pos);
        TileCampfire campfire = (te instanceof TileCampfire) ? (TileCampfire) te : null;
        boolean lit = state.getValue(LIT);

        // Ignite campfire with Flint & Steel (Fire Plow / Bow Drill handle ignition in ItemFireStarter)
        if (!lit && held.getItem() == Items.FLINT_AND_STEEL) {
            worldIn.setBlockState(pos, state.withProperty(LIT, Boolean.TRUE), 3);
            if (campfire != null) campfire.ignite();
            held.damageItem(1, playerIn);
            return true;
        }

        // Light Unlit Torches from a lit campfire!
        if (lit && held.getItem() == Item.getItemFromBlock(BtwRegistry.UNLIT_TORCH)) {
            held.shrink(1);
            playerIn.addItemStackToInventory(new ItemStack(Blocks.TORCH, 1));
            return true;
        }

        if (campfire != null) {
            ItemStack cooked = campfire.extractCooked();
            if (!cooked.isEmpty()) {
                playerIn.addItemStackToInventory(cooked);
                return true;
            }
            if (lit && !held.isEmpty() && campfire.addFuel(held)) {
                held.shrink(1);
                return true;
            }
            if (lit && !held.isEmpty() && campfire.insertSpitFood(held)) {
                held.shrink(1);
                return true;
            }
        }
        return false;
    }
}
