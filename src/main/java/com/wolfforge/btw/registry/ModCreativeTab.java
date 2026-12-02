package com.wolfforge.btw.registry;

import com.wolfforge.btw.BtwForgeMod;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

public class ModCreativeTab extends CreativeTabs {
    public static final ModCreativeTab INSTANCE = new ModCreativeTab();

    private ModCreativeTab() {
        super(BtwForgeMod.MOD_ID);
    }

    @Override
    public ItemStack createIcon() {
        return BtwRegistry.FLINT_HATCHET != null
            ? new ItemStack(BtwRegistry.FLINT_HATCHET)
            : new ItemStack(Items.FLINT);
    }
}
