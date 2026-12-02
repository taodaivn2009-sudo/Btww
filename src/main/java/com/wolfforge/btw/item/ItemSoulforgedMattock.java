package com.wolfforge.btw.item;

import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.Item;
import net.minecraft.item.ItemPickaxe;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.util.EnumHelper;

/**
 * Iconic BTW Soulforged Steel Mattock: combined Pickaxe + Shovel, mines Stratum 3 stone effortlessly!
 */
public class ItemSoulforgedMattock extends ItemPickaxe {
    public static final Item.ToolMaterial SOULFORGED_MAT = EnumHelper.addToolMaterial(
        "BTW_SOULFORGED", 4, 2250, 9.5f, 4.0f, 18
    );

    public ItemSoulforgedMattock() {
        super(SOULFORGED_MAT);
    }

    @Override
    public boolean canHarvestBlock(IBlockState blockIn) {
        Material mat = blockIn.getMaterial();
        if (mat == Material.GROUND || mat == Material.GRASS || mat == Material.SAND
            || mat == Material.CLAY || mat == Material.SNOW || mat == Material.CRAFTED_SNOW) {
            return true;
        }
        return super.canHarvestBlock(blockIn);
    }

    @Override
    public float getDestroySpeed(ItemStack stack, IBlockState state) {
        Material mat = state.getMaterial();
        if (mat == Material.GROUND || mat == Material.GRASS || mat == Material.SAND
            || mat == Material.CLAY || mat == Material.SNOW || mat == Material.CRAFTED_SNOW) {
            return this.efficiency;
        }
        return super.getDestroySpeed(stack, state);
    }
}
