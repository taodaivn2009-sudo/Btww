package com.wolfforge.btw.block;

import com.wolfforge.btw.registry.BtwRegistry;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ITickable;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;

import java.util.List;

/**
 * BTW Filtered Mechanical Hopper:
 * Collects dropped items above and filters Ground Netherrack into Hellfire Dust + Soul Urn essence!
 * Also feeds collected items into a TileBtwProcessor directly underneath.
 */
public class TileBtwHopper extends TileEntity implements ITickable {
    @Override
    public void update() {
        if (world == null || world.isRemote) return;
        if (world.getTotalWorldTime() % 15 != 0) return;

        boolean powered = MechanicalHelper.hasMechanicalInput(world, pos);
        AxisAlignedBB pickupArea = new AxisAlignedBB(pos.up());
        List<EntityItem> items = world.getEntitiesWithinAABB(EntityItem.class, pickupArea);
        if (items.isEmpty()) return;

        EntityItem entity = items.get(0);
        ItemStack stack = entity.getItem();
        if (stack.isEmpty()) return;

        // Classic BTW Wicker/Soul-Sand Filtering when mechanically powered!
        if (powered && stack.getItem() == BtwRegistry.GROUND_NETHERRACK) {
            stack.shrink(1);
            if (stack.isEmpty()) entity.setDead();
            BlockPos outPos = pos.down();
            world.spawnEntity(new EntityItem(world, outPos.getX() + 0.5, outPos.getY() + 0.4, outPos.getZ() + 0.5,
                new ItemStack(BtwRegistry.HELLFIRE_DUST, 1)));
            // Every few filters also manifests soul essence
            if (world.rand.nextInt(4) == 0) {
                world.spawnEntity(new EntityItem(world, outPos.getX() + 0.5, outPos.getY() + 0.4, outPos.getZ() + 0.5,
                    new ItemStack(BtwRegistry.SOUL_URN, 1)));
            }
            return;
        }

        // Filter gravel into flint + sand when powered
        if (powered && stack.getItem() == Item.getItemFromBlock(Blocks.GRAVEL)) {
            stack.shrink(1);
            if (stack.isEmpty()) entity.setDead();
            BlockPos outPos = pos.down();
            world.spawnEntity(new EntityItem(world, outPos.getX() + 0.5, outPos.getY() + 0.4, outPos.getZ() + 0.5,
                new ItemStack(net.minecraft.init.Items.FLINT, 1)));
            world.spawnEntity(new EntityItem(world, outPos.getX() + 0.5, outPos.getY() + 0.4, outPos.getZ() + 0.5,
                new ItemStack(Blocks.SAND, 1)));
            return;
        }

        // Feed into processor directly below (Mill Stone, Cauldron, Crucible, Brick Oven, Kiln)
        TileEntity belowTe = world.getTileEntity(pos.down());
        if (belowTe instanceof TileBtwProcessor) {
            TileBtwProcessor proc = (TileBtwProcessor) belowTe;
            if (proc.insertItem(stack)) {
                stack.shrink(1);
                if (stack.isEmpty()) entity.setDead();
            }
        }
    }
}
