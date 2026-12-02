package com.wolfforge.btw.item;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.MobEffects;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ActionResult;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.world.World;

import java.util.List;

/**
 * BTW Soul Urn: unleashes concentrated soul blast damaging nearby hostile mobs and breaking dark wards.
 */
public class ItemSoulUrn extends Item {
    public ItemSoulUrn() {
        setMaxStackSize(16);
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World worldIn, EntityPlayer playerIn, EnumHand handIn) {
        ItemStack stack = playerIn.getHeldItem(handIn);
        if (!worldIn.isRemote) {
            AxisAlignedBB area = playerIn.getEntityBoundingBox().grow(5.5D);
            List<EntityLivingBase> nearby = worldIn.getEntitiesWithinAABB(EntityLivingBase.class, area);
            for (EntityLivingBase target : nearby) {
                if (target != playerIn) {
                    target.attackEntityFrom(DamageSource.MAGIC, 8.0f);
                    target.addPotionEffect(new PotionEffect(MobEffects.WEAKNESS, 100, 1));
                }
            }
            if (!playerIn.isCreative()) {
                stack.shrink(1);
            }
        }
        return new ActionResult<>(EnumActionResult.SUCCESS, stack);
    }
}
