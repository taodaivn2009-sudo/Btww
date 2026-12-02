package com.wolfforge.btw.item;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Items;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class ItemBtwFood extends ItemFood {
    private final boolean returnBowl;

    public ItemBtwFood(int amount, float saturation, boolean isWolfFood, boolean returnBowl) {
        super(amount, saturation, isWolfFood);
        this.returnBowl = returnBowl;
        if (returnBowl) {
            setMaxStackSize(16);
        }
    }

    @Override
    public ItemStack onItemUseFinish(ItemStack stack, World worldIn, EntityLivingBase entityLiving) {
        ItemStack res = super.onItemUseFinish(stack, worldIn, entityLiving);
        if (returnBowl && res.isEmpty()) {
            return new ItemStack(Items.BOWL);
        }
        return res;
    }
}
