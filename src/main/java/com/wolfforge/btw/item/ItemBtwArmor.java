package com.wolfforge.btw.item;

import com.wolfforge.btw.BtwForgeMod;
import net.minecraft.entity.Entity;
import net.minecraft.init.SoundEvents;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.util.EnumHelper;

public class ItemBtwArmor extends ItemArmor {
    public static final ArmorMaterial TANNED_MAT = EnumHelper.addArmorMaterial(
        "BTW_TANNED", BtwForgeMod.MOD_ID + ":tanned", 14, new int[]{2, 4, 5, 2}, 12,
        SoundEvents.ITEM_ARMOR_EQUIP_LEATHER, 0.5f
    );

    public static final ArmorMaterial PLATE_MAT = EnumHelper.addArmorMaterial(
        "BTW_PLATE", BtwForgeMod.MOD_ID + ":plate", 42, new int[]{4, 7, 9, 4}, 16,
        SoundEvents.ITEM_ARMOR_EQUIP_IRON, 3.0f
    );

    private final String layerPrefix;

    public ItemBtwArmor(ArmorMaterial material, EntityEquipmentSlot slot, String layerPrefix) {
        super(material, 0, slot);
        this.layerPrefix = layerPrefix;
    }

    @Override
    public String getArmorTexture(ItemStack stack, Entity entity, EntityEquipmentSlot slot, String type) {
        int layer = (slot == EntityEquipmentSlot.LEGS) ? 2 : 1;
        return BtwForgeMod.MOD_ID + ":textures/models/armor/" + layerPrefix + "_layer_" + layer + ".png";
    }
}
