package com.wolfforge.btw.block;

import com.wolfforge.btw.common.BtwConfig;
import com.wolfforge.btw.registry.BtwRegistry;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;

/**
 * Unified authentic BTW processing engine for:
 * - Brick Oven (normal fire)
 * - Kiln (multi-block brick chamber + Stoked Fire)
 * - Cauldron (normal or Stoked Fire cooking, tanning, rendering)
 * - Mill Stone (mechanical power grinding)
 * - Crucible (Stoked Fire Soulforged Steel smelting & gear recycling)
 */
public class TileBtwProcessor extends TileEntity implements ITickable {
    private int cookProgress = 0;
    private ItemStack inputStack = ItemStack.EMPTY;
    private ItemStack outputStack = ItemStack.EMPTY;

    @Override
    public void update() {
        if (world == null || world.isRemote) {
            return;
        }
        if (inputStack.isEmpty()) {
            cookProgress = 0;
            return;
        }

        Block self = world.getBlockState(pos).getBlock();
        boolean powered = false;
        int targetTicks = BtwConfig.kilnCookTicks;

        if (self == BtwRegistry.MILL_STONE) {
            powered = MechanicalHelper.hasMechanicalInput(world, pos);
            targetTicks = BtwConfig.millStoneGrindTicks;
        } else if (self == BtwRegistry.CRUCIBLE) {
            powered = MechanicalHelper.hasStokedFireBelow(world, pos);
            targetTicks = BtwConfig.crucibleSmeltTicks;
        } else if (self == BtwRegistry.KILN_BRICK) {
            // Classic BTW multi-block check: Stoked Fire below + at least 2 adjacent brick/kiln walls
            boolean stoked = MechanicalHelper.hasStokedFireBelow(world, pos);
            int brickNeighbors = 0;
            for (EnumFacing face : EnumFacing.HORIZONTALS) {
                Block nb = world.getBlockState(pos.offset(face)).getBlock();
                if (nb == Blocks.BRICK_BLOCK || nb == BtwRegistry.KILN_BRICK) {
                    brickNeighbors++;
                }
            }
            powered = stoked && brickNeighbors >= 2;
            targetTicks = BtwConfig.kilnCookTicks;
        } else if (self == BtwRegistry.CAULDRON || self == BtwRegistry.BRICK_OVEN) {
            powered = MechanicalHelper.hasAnyFireBelow(world, pos);
            boolean stokedBonus = MechanicalHelper.hasStokedFireBelow(world, pos);
            targetTicks = stokedBonus ? Math.max(80, BtwConfig.kilnCookTicks / 3) : Math.max(160, BtwConfig.kilnCookTicks / 2);
        }

        if (!powered) {
            if (cookProgress > 0) cookProgress--;
            return;
        }

        cookProgress++;
        if (cookProgress >= targetTicks) {
            cookProgress = 0;
            ItemStack result = resolveRecipe(self, inputStack);
            if (!result.isEmpty() && outputStack.isEmpty()) {
                inputStack.shrink(1);
                outputStack = result;
                markDirty();
            }
        }
    }

    private ItemStack resolveRecipe(Block machine, ItemStack input) {
        Item item = input.getItem();

        if (machine == BtwRegistry.MILL_STONE) {
            if (item == BtwRegistry.HEMP) return new ItemStack(BtwRegistry.HEMP_FIBER, 2);
            if (item == Items.WHEAT) return new ItemStack(BtwRegistry.FLOUR, 1);
            if (item == Items.LEATHER) return new ItemStack(BtwRegistry.SCOURED_LEATHER, 1);
            if (item == Items.COAL) return new ItemStack(BtwRegistry.COAL_DUST, 1);
            if (item == Item.getItemFromBlock(Blocks.NETHERRACK)) return new ItemStack(BtwRegistry.GROUND_NETHERRACK, 1);
            if (item == Items.BONE) return new ItemStack(Items.DYE, 3, 15); // 3x Bone Meal
            if (item == Item.getItemFromBlock(Blocks.SOUL_SAND) || item == Item.getItemFromBlock(BtwRegistry.COMPANION_CUBE)) {
                return new ItemStack(BtwRegistry.SOUL_FLUX, 1);
            }
            if (item == Items.SUGAR) return new ItemStack(Items.SUGAR, 1);
            if (item == Items.REEDS) return new ItemStack(Items.SUGAR, 2);
            return ItemStack.EMPTY;
        }

        if (machine == BtwRegistry.KILN_BRICK) {
            if (item == BtwRegistry.UNFIRED_URN) return new ItemStack(BtwRegistry.FIRED_URN, 1);
            if (item == BtwRegistry.UNFIRED_CRUCIBLE) return new ItemStack(BtwRegistry.CRUCIBLE, 1);
            if (item == BtwRegistry.UNFIRED_PLANTER) return new ItemStack(BtwRegistry.PLANTER, 1);
            if (item == Items.CLAY_BALL) return new ItemStack(Items.BRICK, 1);
            if (item == Item.getItemFromBlock(Blocks.IRON_ORE)) return new ItemStack(Items.IRON_INGOT, 1);
            if (item == Item.getItemFromBlock(Blocks.GOLD_ORE)) return new ItemStack(Items.GOLD_INGOT, 1);
            if (item == Item.getItemFromBlock(Blocks.LOG) || item == Item.getItemFromBlock(Blocks.LOG2)) {
                return new ItemStack(Items.COAL, 1, 1); // Charcoal
            }
            return ItemStack.EMPTY;
        }

        if (machine == BtwRegistry.CRUCIBLE) {
            if (item == Items.IRON_INGOT) return new ItemStack(BtwRegistry.SOULFORGED_STEEL, 1);
            if (item == BtwRegistry.HELLFIRE_DUST) return new ItemStack(BtwRegistry.CONCENTRATED_HELLFIRE, 1);
            if (item == BtwRegistry.COAL_DUST) return new ItemStack(BtwRegistry.NETHERCOAL, 1);
            if (item == Item.getItemFromBlock(Blocks.SAND)) return new ItemStack(Blocks.GLASS, 1);
            // Classic BTW Crucible recycling of iron/gold tools and armor
            if (item == Items.IRON_PICKAXE || item == Items.IRON_AXE || item == Items.IRON_SWORD
                || item == Items.IRON_HELMET || item == Items.IRON_CHESTPLATE
                || item == Items.IRON_LEGGINGS || item == Items.IRON_BOOTS) {
                return new ItemStack(Items.IRON_INGOT, 2);
            }
            if (item == Items.GOLD_NUGGET || item == Items.GOLDEN_SWORD || item == Items.GOLDEN_CHESTPLATE) {
                return new ItemStack(Items.GOLD_INGOT, 1);
            }
            return ItemStack.EMPTY;
        }

        if (machine == BtwRegistry.CAULDRON) {
            if (item == BtwRegistry.SCOURED_LEATHER) return new ItemStack(BtwRegistry.TANNED_LEATHER, 1);
            if (item == Items.ROTTEN_FLESH) return new ItemStack(BtwRegistry.TALLOW, 1);
            if (item == Items.BONE) return new ItemStack(BtwRegistry.GLUE, 1);
            if (item == BtwRegistry.SAWDUST) return new ItemStack(BtwRegistry.POTASH, 1);
            if (item == Items.BEEF || item == Items.PORKCHOP || item == Items.MUTTON) {
                return new ItemStack(BtwRegistry.HEARTY_STEW, 1);
            }
            if (item == BtwRegistry.FLOUR) return new ItemStack(BtwRegistry.KIBBLE, 2);
            return ItemStack.EMPTY;
        }

        if (machine == BtwRegistry.BRICK_OVEN) {
            if (item == BtwRegistry.BREAD_DOUGH) return new ItemStack(Items.BREAD, 1);
            if (item == Items.CLAY_BALL) return new ItemStack(Items.BRICK, 1);
            if (item == Items.BEEF) return new ItemStack(Items.COOKED_BEEF, 1);
            if (item == Items.PORKCHOP) return new ItemStack(Items.COOKED_PORKCHOP, 1);
            if (item == Items.CHICKEN) return new ItemStack(Items.COOKED_CHICKEN, 1);
            if (item == Items.MUTTON) return new ItemStack(Items.COOKED_MUTTON, 1);
            if (item == Items.POTATO) return new ItemStack(Items.BAKED_POTATO, 1);
            if (item == Items.FISH) return new ItemStack(Items.COOKED_FISH, 1);
            return ItemStack.EMPTY;
        }

        return ItemStack.EMPTY;
    }

    public boolean insertItem(ItemStack stack) {
        if (inputStack.isEmpty() && !stack.isEmpty()) {
            inputStack = stack.copy();
            inputStack.setCount(1);
            markDirty();
            return true;
        }
        return false;
    }

    public ItemStack extractOutput() {
        ItemStack out = outputStack;
        outputStack = ItemStack.EMPTY;
        markDirty();
        return out;
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound compound) {
        super.writeToNBT(compound);
        compound.setInteger("CookProgress", cookProgress);
        compound.setTag("Input", inputStack.writeToNBT(new NBTTagCompound()));
        compound.setTag("Output", outputStack.writeToNBT(new NBTTagCompound()));
        return compound;
    }

    @Override
    public void readFromNBT(NBTTagCompound compound) {
        super.readFromNBT(compound);
        cookProgress = compound.getInteger("CookProgress");
        inputStack = new ItemStack(compound.getCompoundTag("Input"));
        outputStack = new ItemStack(compound.getCompoundTag("Output"));
    }
}
