package com.wolfforge.btw.server;

import com.wolfforge.btw.common.BtwConfig;
import com.wolfforge.btw.common.SurvivalPenaltyMath;
import com.wolfforge.btw.item.ItemBtwArmor;
import com.wolfforge.btw.network.BtwNetwork;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Items;
import net.minecraft.init.MobEffects;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.util.UUID;

/**
 * Full BTW Hardcore Hunger, Injury, Melee Penalty, Jump Penalty, Hardcore Healing, Raw Food Poisoning,
 * and Heavy Armor Weight engine.
 */
public class SurvivalPenaltyHandler {
    private static final UUID PENALTY_SPEED_UUID = UUID.fromString("92f4603a-7bc2-46c0-a31b-2970b6c8b112");

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.world.isRemote) {
            return;
        }
        EntityPlayer player = event.player;
        if (player.isCreative() || player.isSpectator()) {
            clearModifier(player);
            return;
        }

        // Enforce Hardcore Healing gamerule & slow BTW regeneration
        if (BtwConfig.hardcoreHealing && player.ticksExisted % 20 == 0) {
            if (player.world.getGameRules().getBoolean("naturalRegeneration")) {
                player.world.getGameRules().setOrCreateGameRule("naturalRegeneration", "false");
            }
            if (player.ticksExisted % 240 == 0
                && player.getHealth() < player.getMaxHealth()
                && player.getFoodStats().getFoodLevel() >= 18) {
                player.heal(1.0f);
                player.addExhaustion(2.5f);
            }
        }

        if (player.ticksExisted % 10 != 0) {
            return;
        }

        int hunger = player.getFoodStats().getFoodLevel();
        float health = player.getHealth();
        int hungerStage = SurvivalPenaltyMath.computeHungerStage(hunger);
        int injuryStage = SurvivalPenaltyMath.computeInjuryStage(health);
        int armorWeight = computeArmorWeight(player);

        float moveMult = SurvivalPenaltyMath.computeMoveSpeedMultiplier(hunger, health);
        float mineMult = SurvivalPenaltyMath.computeMiningSpeedMultiplier(hunger, health);

        // Heavy metal armor adds swim drag & exhaustion (Tanned Leather has 0 weight!)
        if (BtwConfig.hardcoreArmorWeight && armorWeight >= 12) {
            if (player.isInWater()) {
                player.motionY -= 0.018D * (armorWeight / 16.0D);
                moveMult *= 0.85f;
            }
            if (player.isSprinting()) {
                player.addExhaustion(0.08f * (armorWeight / 12.0f));
            }
        }

        if (!SurvivalPenaltyMath.canSprint(hunger, health) && player.isSprinting()) {
            player.setSprinting(false);
        }

        applyMoveModifier(player, moveMult - 1.0f);

        if (player instanceof EntityPlayerMP) {
            int gloom = GloomSystemHandler.getPlayerGloom(player.getUniqueID());
            BtwNetwork.sendSurvivalState(
                (EntityPlayerMP) player,
                gloom,
                moveMult,
                mineMult,
                hungerStage,
                injuryStage,
                armorWeight
            );
        }
    }

    @SubscribeEvent
    public void onMiningSpeed(PlayerEvent.BreakSpeed event) {
        EntityPlayer player = event.getEntityPlayer();
        if (player == null || player.isCreative()) {
            return;
        }
        float mineMult = SurvivalPenaltyMath.computeMiningSpeedMultiplier(
            player.getFoodStats().getFoodLevel(),
            player.getHealth()
        );
        if (mineMult < 1.0f) {
            event.setNewSpeed(event.getNewSpeed() * mineMult);
        }
    }

    @SubscribeEvent
    public void onLivingHurt(LivingHurtEvent event) {
        if (event.getSource().getTrueSource() instanceof EntityPlayer) {
            EntityPlayer attacker = (EntityPlayer) event.getSource().getTrueSource();
            if (!attacker.isCreative()) {
                float mult = SurvivalPenaltyMath.computeAttackDamageMultiplier(
                    attacker.getFoodStats().getFoodLevel(),
                    attacker.getHealth()
                );
                if (mult < 1.0f) {
                    event.setAmount(event.getAmount() * mult);
                }
            }
        }
    }

    @SubscribeEvent
    public void onLivingJump(LivingEvent.LivingJumpEvent event) {
        if (event.getEntityLiving() instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) event.getEntityLiving();
            if (!player.isCreative() && !SurvivalPenaltyMath.canJumpFullHeight(
                player.getFoodStats().getFoodLevel(),
                player.getHealth()
            )) {
                player.motionY *= 0.55D;
            }
        }
    }

    @SubscribeEvent
    public void onItemFinishUse(LivingEntityUseItemEvent.Finish event) {
        if (!(event.getEntityLiving() instanceof EntityPlayer) || event.getEntityLiving().world.isRemote) {
            return;
        }
        Item item = event.getItem().getItem();
        if (item == Items.BEEF || item == Items.PORKCHOP || item == Items.CHICKEN
            || item == Items.MUTTON || item == Items.RABBIT || item == Items.FISH) {
            if (event.getEntityLiving().world.rand.nextFloat() < 0.70f) {
                event.getEntityLiving().addPotionEffect(new PotionEffect(MobEffects.HUNGER, 400, 1));
            }
        }
    }

    private int computeArmorWeight(EntityPlayer player) {
        int weight = 0;
        for (ItemStack armor : player.getArmorInventoryList()) {
            if (armor.isEmpty() || !(armor.getItem() instanceof ItemArmor)) {
                continue;
            }
            ItemArmor itemArmor = (ItemArmor) armor.getItem();
            ItemArmor.ArmorMaterial mat = itemArmor.getArmorMaterial();
            if (mat == ItemArmor.ArmorMaterial.LEATHER || mat == ItemBtwArmor.TANNED_MAT) {
                continue; // Agile zero-weight leather
            }
            if (mat == ItemArmor.ArmorMaterial.CHAIN) {
                weight += 4;
            } else if (mat == ItemArmor.ArmorMaterial.IRON || mat == ItemArmor.ArmorMaterial.GOLD) {
                weight += 6;
            } else {
                weight += 7; // Diamond & Plate Armor
            }
        }
        return weight;
    }

    private void applyMoveModifier(EntityPlayer player, float delta) {
        IAttributeInstance attr = player.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED);
        AttributeModifier existing = attr.getModifier(PENALTY_SPEED_UUID);
        if (existing != null) {
            attr.removeModifier(existing);
        }
        if (delta < -0.01f) {
            attr.applyModifier(new AttributeModifier(PENALTY_SPEED_UUID, "btw_survival_penalty", delta, 2));
        }
    }

    private void clearModifier(EntityPlayer player) {
        IAttributeInstance attr = player.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED);
        AttributeModifier existing = attr.getModifier(PENALTY_SPEED_UUID);
        if (existing != null) {
            attr.removeModifier(existing);
        }
    }
}
