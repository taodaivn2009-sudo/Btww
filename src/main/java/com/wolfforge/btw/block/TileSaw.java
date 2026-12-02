package com.wolfforge.btw.block;

import com.wolfforge.btw.registry.BtwRegistry;
import net.minecraft.block.Block;
import net.minecraft.block.BlockLog;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;

import java.util.List;

/**
 * BTW Mechanical Saw: cuts logs into 4 Planks + Bark + Sawdust, cuts planks into Wood Gears + Sticks,
 * and slices living entities touching the spinning blade!
 */
public class TileSaw extends TileEntity implements ITickable {
    private int cutTicks = 0;

    @Override
    public void update() {
        if (world == null || world.isRemote) return;
        if (!MechanicalHelper.hasMechanicalInput(world, pos)) {
            cutTicks = 0;
            return;
        }
        IBlockState selfState = world.getBlockState(pos);
        if (!(selfState.getBlock() instanceof BlockSaw)) return;
        EnumFacing facing = selfState.getValue(BlockSaw.FACING);
        BlockPos front = pos.offset(facing);

        // Damage entities touching the spinning saw blade
        if (world.getTotalWorldTime() % 10 == 0) {
            AxisAlignedBB bladeBox = new AxisAlignedBB(front);
            List<EntityLivingBase> entities = world.getEntitiesWithinAABB(EntityLivingBase.class, bladeBox);
            for (EntityLivingBase living : entities) {
                living.attackEntityFrom(DamageSource.GENERIC, 4.0f);
            }
        }

        IBlockState frontState = world.getBlockState(front);
        Block frontBlock = frontState.getBlock();
        boolean cuttable = frontBlock instanceof BlockLog || frontBlock == Blocks.PLANKS || frontBlock == Blocks.PUMPKIN || frontBlock == Blocks.MELON_BLOCK;
        if (!cuttable) {
            cutTicks = 0;
            return;
        }

        cutTicks++;
        if (cutTicks >= 30) {
            cutTicks = 0;
            world.setBlockToAir(front);
            double x = front.getX() + 0.5;
            double y = front.getY() + 0.5;
            double z = front.getZ() + 0.5;
            if (frontBlock instanceof BlockLog) {
                world.spawnEntity(new EntityItem(world, x, y, z, new ItemStack(Blocks.PLANKS, 4)));
                world.spawnEntity(new EntityItem(world, x, y, z, new ItemStack(BtwRegistry.BARK, 1)));
                world.spawnEntity(new EntityItem(world, x, y, z, new ItemStack(BtwRegistry.SAWDUST, 2)));
            } else if (frontBlock == Blocks.PLANKS) {
                world.spawnEntity(new EntityItem(world, x, y, z, new ItemStack(BtwRegistry.WOOD_GEAR, 2)));
                world.spawnEntity(new EntityItem(world, x, y, z, new ItemStack(Items.STICK, 2)));
                world.spawnEntity(new EntityItem(world, x, y, z, new ItemStack(BtwRegistry.SAWDUST, 1)));
            } else if (frontBlock == Blocks.MELON_BLOCK) {
                world.spawnEntity(new EntityItem(world, x, y, z, new ItemStack(Items.MELON, 6)));
            } else if (frontBlock == Blocks.PUMPKIN) {
                world.spawnEntity(new EntityItem(world, x, y, z, new ItemStack(Items.PUMPKIN_SEEDS, 4)));
            }
        }
    }
}
