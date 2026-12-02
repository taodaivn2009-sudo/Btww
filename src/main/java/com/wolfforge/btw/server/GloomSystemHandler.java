package com.wolfforge.btw.server;

import com.wolfforge.btw.common.BtwConfig;
import com.wolfforge.btw.common.SurvivalPenaltyMath;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.MobEffects;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class GloomSystemHandler {
    private static final DamageSource GLOOM_DAMAGE = new DamageSource("btw_gloom").setDamageBypassesArmor();
    private static final Map<UUID, Integer> PLAYER_GLOOM = new ConcurrentHashMap<>();

    public static int getPlayerGloom(UUID uuid) {
        Integer value = PLAYER_GLOOM.get(uuid);
        return value == null ? 0 : value;
    }

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (!BtwConfig.gloomEnabled || event.phase != TickEvent.Phase.END || event.player.world.isRemote) {
            return;
        }
        EntityPlayer player = event.player;
        if (player.isCreative() || player.isSpectator()) {
            PLAYER_GLOOM.remove(player.getUniqueID());
            return;
        }

        BlockPos pos = new BlockPos(player.posX, player.posY + 1.0, player.posZ);
        int light = player.world.getLight(pos, true);
        int current = getPlayerGloom(player.getUniqueID());

        if (light <= 1) {
            int step = Math.max(1, Math.round(BtwConfig.gloomBuildRate * (light == 0 ? 2.0f : 1.0f)));
            current = Math.min(2000, current + step);
        } else {
            current = Math.max(0, current - 6);
        }
        PLAYER_GLOOM.put(player.getUniqueID(), current);

        int stage = SurvivalPenaltyMath.computeGloomStage(current);
        if (stage >= 2 && player.ticksExisted % 60 == 0) {
            player.addPotionEffect(new PotionEffect(MobEffects.BLINDNESS, 80, 0, true, false));
        }
        if (stage >= 3 && player.ticksExisted % 40 == 0) {
            player.attackEntityFrom(GLOOM_DAMAGE, 2.0f);
        }
    }
}
