package com.wolfforge.btw.server;

import com.wolfforge.btw.common.BtwConfig;
import com.wolfforge.btw.registry.BtwRegistry;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.fml.common.eventhandler.Event;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class HardcoreFarmingAndMobHandler {
    @SubscribeEvent
    public void onCropGrow(BlockEvent.CropGrowEvent.Pre event) {
        if (event.getWorld().isRemote) {
            return;
        }
        if (event.getWorld().rand.nextFloat() > BtwConfig.cropGrowthMultiplier) {
            event.setResult(Event.Result.DENY);
        }
    }

    @SubscribeEvent
    public void onLivingUpdate(LivingEvent.LivingUpdateEvent event) {
        if (event.getEntityLiving().world.isRemote) {
            return;
        }
        if (event.getEntityLiving() instanceof EntityWolf) {
            EntityWolf wolf = (EntityWolf) event.getEntityLiving();
            if (wolf.isTamed() && wolf.world.rand.nextInt(Math.max(200, BtwConfig.wolfDungIntervalTicks)) == 0) {
                EntityItem dung = new EntityItem(
                    wolf.world,
                    wolf.posX,
                    wolf.posY,
                    wolf.posZ,
                    new ItemStack(BtwRegistry.DUNG, 1)
                );
                wolf.world.spawnEntity(dung);
            }
        }
    }

    @SubscribeEvent
    public void onMobSpawn(EntityJoinWorldEvent event) {
        if (!BtwConfig.hardcoreMobAI || event.getWorld().isRemote) {
            return;
        }
        if (event.getEntity() instanceof EntityMob) {
            EntityMob mob = (EntityMob) event.getEntity();
            IAttributeInstance followRange = mob.getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE);
            if (followRange != null && followRange.getBaseValue() < 32.0) {
                followRange.setBaseValue(32.0);
            }
        }
    }
}
