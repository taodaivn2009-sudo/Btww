package com.wolfforge.btw.server;

import com.wolfforge.btw.common.SurvivalPenaltyMath;
import com.wolfforge.btw.network.BtwNetwork;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.util.UUID;

public class SurvivalPenaltyHandler {
    private static final UUID PENALTY_SPEED_UUID = UUID.fromString("92f4603a-7bc2-46c0-a31b-2970b6c8b112");

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.world.isRemote) {
            return;
        }
        if (event.player.ticksExisted % 10 != 0) {
            return;
        }
        EntityPlayer player = event.player;
        if (player.isCreative() || player.isSpectator()) {
            clearModifier(player);
            return;
        }

        int hunger = player.getFoodStats().getFoodLevel();
        float health = player.getHealth();
        float moveMult = SurvivalPenaltyMath.computeMoveSpeedMultiplier(hunger, health);
        float mineMult = SurvivalPenaltyMath.computeMiningSpeedMultiplier(hunger, health);

        if (!SurvivalPenaltyMath.canSprint(hunger, health) && player.isSprinting()) {
            player.setSprinting(false);
        }

        applyMoveModifier(player, moveMult - 1.0f);

        if (player instanceof EntityPlayerMP) {
            int gloom = GloomSystemHandler.getPlayerGloom(player.getUniqueID());
            BtwNetwork.sendSurvivalState((EntityPlayerMP) player, gloom, moveMult, mineMult);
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
