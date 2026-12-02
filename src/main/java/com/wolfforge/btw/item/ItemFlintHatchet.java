package com.wolfforge.btw.item;

import net.minecraft.item.Item;
import net.minecraft.item.ItemAxe;
import net.minecraftforge.common.util.EnumHelper;

public class ItemFlintHatchet extends ItemAxe {
    public static final Item.ToolMaterial FLINT_MAT = EnumHelper.addToolMaterial(
        "BTW_FLINT", 1, 64, 3.5f, 1.5f, 5
    );

    public ItemFlintHatchet() {
        super(FLINT_MAT, 5.0f, -3.1f);
    }
}
