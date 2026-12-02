package com.wolfforge.btw.server;

import com.wolfforge.btw.common.BtwConfig;
import com.wolfforge.btw.registry.BtwRegistry;
import net.minecraft.block.Block;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.monster.EntitySpider;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntityCow;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.fml.common.eventhandler.Event;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.List;

/**
 * BTW Hardcore Farming, Hardcore Husbandry (Cow kickback, animal herd panic, Wolf Dung),
 * and Hardcore Mob AI (extended awareness, Spider web traps).
 */
public class HardcoreFarmingAndMobHandler {

    @SubscribeEvent
    public void onCropGrow(BlockEvent.CropGrowEvent.Pre event) {
        if (event.getWorld().isRemote) {
            return;
        }
        // Crops in a fertilized pottery Planter bypass the slow vanilla penalty!
        Block soil = event.getWorld().getBlockState(event.getPos().down()).getBlock();
        if (soil == BtwRegistry.PLANTER) {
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
    public void onLivingAttack(LivingAttackEvent event) {
        if (event.getEntityLiving().world.isRemote) {
            return;
        }

        // Hardcore Animals: Cows kick back and nearby herd panics!
        if (BtwConfig.hardcoreAnimals && event.getEntityLiving() instanceof EntityAnimal
            && event.getSource().getTrueSource() instanceof EntityPlayer) {
            EntityAnimal victim = (EntityAnimal) event.getEntityLiving();
            EntityPlayer attacker = (EntityPlayer) event.getSource().getTrueSource();

            if (victim instanceof EntityCow && !attacker.isCreative() && victim.world.rand.nextFloat() < 0.45f) {
                attacker.attackEntityFrom(DamageSource.causeMobDamage(victim), 3.0f);
                attacker.knockBack(victim, 0.7f, victim.posX - attacker.posX, victim.posZ - attacker.posZ);
            }

            AxisAlignedBB herdBox = victim.getEntityBoundingBox().grow(10.0D);
            List<EntityAnimal> herd = victim.world.getEntitiesWithinAABB(EntityAnimal.class, herdBox);
            for (EntityAnimal friend : herd) {
                friend.setRevengeTarget(attacker);
            }
        }

        // Hardcore Mob AI: Spiders trap prey with temporary Cobweb!
        if (BtwConfig.hardcoreMobAI && event.getSource().getTrueSource() instanceof EntitySpider
            && event.getEntityLiving() instanceof EntityPlayer) {
            EntityLivingBase target = event.getEntityLiving();
            if (target.world.rand.nextFloat() < 0.28f) {
                BlockPos feet = new BlockPos(target.posX, target.posY, target.posZ);
                if (target.world.isAirBlock(feet)) {
                    target.world.setBlockState(feet, Blocks.WEB.getDefaultState(), 3);
                }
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
            if (followRange != null && followRange.getBaseValue() < 36.0) {
                followRange.setBaseValue(36.0);
            }
        }
    }
}
