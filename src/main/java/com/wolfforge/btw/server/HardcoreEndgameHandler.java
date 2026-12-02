package com.wolfforge.btw.server;

import com.wolfforge.btw.common.BtwConfig;
import com.wolfforge.btw.registry.BtwRegistry;
import net.minecraft.block.Block;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.init.MobEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/**
 * Age 4 Endgame Systems:
 * - Hardcore Beacons / Companion Cube ambient sanctuary aura (blocks Gloom & heals/hastes!)
 * - Hardcore Villager BTW trade exchanges (Soulforged Steel, Tanned Leather, Fired Urn -> Emeralds / XP)
 */
public class HardcoreEndgameHandler {

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (!BtwConfig.hardcoreBeacons || event.phase != TickEvent.Phase.END || event.player.world.isRemote) {
            return;
        }
        EntityPlayer player = event.player;
        if (player.ticksExisted % 60 != 0) {
            return;
        }
        BlockPos origin = new BlockPos(player.posX, player.posY, player.posZ);
        boolean nearCompanion = false;
        boolean nearBeacon = false;

        for (int dx = -6; dx <= 6 && !nearBeacon; dx += 2) {
            for (int dy = -3; dy <= 3 && !nearBeacon; dy += 2) {
                for (int dz = -6; dz <= 6; dz += 2) {
                    Block b = player.world.getBlockState(origin.add(dx, dy, dz)).getBlock();
                    if (b == BtwRegistry.COMPANION_CUBE) {
                        nearCompanion = true;
                    } else if (b == Blocks.BEACON) {
                        nearBeacon = true;
                        break;
                    }
                }
            }
        }

        if (nearCompanion) {
            player.addPotionEffect(new PotionEffect(MobEffects.REGENERATION, 100, 0, true, false));
        }
        if (nearBeacon) {
            player.addPotionEffect(new PotionEffect(MobEffects.HASTE, 120, 1, true, false));
            player.addPotionEffect(new PotionEffect(MobEffects.RESISTANCE, 120, 0, true, false));
        }
    }

    @SubscribeEvent
    public void onVillagerInteract(PlayerInteractEvent.EntityInteract event) {
        if (!BtwConfig.hardcoreVillagers || event.getWorld().isRemote) {
            return;
        }
        if (!(event.getTarget() instanceof EntityVillager)) {
            return;
        }
        EntityPlayer player = event.getEntityPlayer();
        ItemStack held = player.getHeldItem(event.getHand());
        if (held.isEmpty()) {
            return;
        }
        if (held.getItem() == BtwRegistry.SOULFORGED_STEEL) {
            held.shrink(1);
            player.addItemStackToInventory(new ItemStack(Items.EMERALD, 6));
            player.sendStatusMessage(new TextComponentString("Villager forged trade: +6 Emeralds for Soulforged Steel"), true);
            event.setCanceled(true);
        } else if (held.getItem() == BtwRegistry.FIRED_URN) {
            held.shrink(1);
            player.addItemStackToInventory(new ItemStack(Items.EMERALD, 2));
            player.sendStatusMessage(new TextComponentString("Villager pottery trade: +2 Emeralds for Fired Urn"), true);
            event.setCanceled(true);
        } else if (held.getItem() == BtwRegistry.TANNED_LEATHER) {
            held.shrink(1);
            player.addItemStackToInventory(new ItemStack(Items.EMERALD, 1));
            player.sendStatusMessage(new TextComponentString("Villager tannery trade: +1 Emerald for Tanned Leather"), true);
            event.setCanceled(true);
        }
    }
}
