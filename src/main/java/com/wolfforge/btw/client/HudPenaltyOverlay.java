package com.wolfforge.btw.client;

import com.wolfforge.btw.common.SurvivalPenaltyMath;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class HudPenaltyOverlay {
    private static final String[] HUNGER_LABELS = {"", "Peckish", "Famished", "Starving", "Dying (Hunger)"};
    private static final String[] INJURY_LABELS = {"", "Hurt", "Wounded", "Crippled", "Dying (Injury)"};
    private static final String[] GLOOM_LABELS = {"", "Gloom", "Terror", "DREAD"};

    @SubscribeEvent
    public void onRenderOverlay(RenderGameOverlayEvent.Post event) {
        if (event.getType() != RenderGameOverlayEvent.ElementType.ALL) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayer player = mc.player;
        if (player == null || player.isCreative() || player.isSpectator()) {
            return;
        }

        ScaledResolution res = event.getResolution();
        int width = res.getScaledWidth();
        int height = res.getScaledHeight();

        int gloomStage = SurvivalPenaltyMath.computeGloomStage(ClientSurvivalCache.getGloomTicks());
        if (gloomStage > 0) {
            int alpha = gloomStage == 3 ? 165 : (gloomStage == 2 ? 105 : 48);
            int border = gloomStage == 3 ? 28 : (gloomStage == 2 ? 20 : 12);
            int color = (alpha << 24) | 0x05050A;
            Gui.drawRect(0, 0, width, border, color);
            Gui.drawRect(0, height - border, width, height, color);
            Gui.drawRect(0, border, border, height - border, color);
            Gui.drawRect(width - border, border, width, height - border, color);
        }

        int hungerStage = ClientSurvivalCache.getHungerStage();
        int injuryStage = ClientSurvivalCache.getInjuryStage();
        int armorWeight = ClientSurvivalCache.getArmorWeight();
        float moveMult = ClientSurvivalCache.getMoveMultiplier();
        float mineMult = ClientSurvivalCache.getMineMultiplier();

        if (hungerStage > 0 || injuryStage > 0 || gloomStage > 0 || armorWeight >= 18) {
            String status = buildStatusLabel(hungerStage, injuryStage, gloomStage, armorWeight, moveMult, mineMult);
            int textWidth = mc.fontRenderer.getStringWidth(status);
            int x = (width - textWidth) / 2;
            int y = height - 54;
            int color = (gloomStage >= 2 || hungerStage >= 3 || injuryStage >= 3) ? 0xEF4444 : 0xF59E0B;
            mc.fontRenderer.drawStringWithShadow(status, x, y, color);
        }
    }

    private String buildStatusLabel(
        int hungerStage,
        int injuryStage,
        int gloomStage,
        int armorWeight,
        float moveMult,
        float mineMult
    ) {
        StringBuilder sb = new StringBuilder();
        if (hungerStage > 0 && hungerStage < HUNGER_LABELS.length) {
            sb.append(HUNGER_LABELS[hungerStage]);
        }
        if (injuryStage > 0 && injuryStage < INJURY_LABELS.length) {
            if (sb.length() > 0) sb.append(" | ");
            sb.append(INJURY_LABELS[injuryStage]);
        }
        if (gloomStage > 0 && gloomStage < GLOOM_LABELS.length) {
            if (sb.length() > 0) sb.append(" | ");
            sb.append(GLOOM_LABELS[gloomStage]);
        }
        if (armorWeight >= 18) {
            if (sb.length() > 0) sb.append(" | ");
            sb.append("Heavy Armor");
        }
        if (moveMult < 0.99f || mineMult < 0.99f) {
            if (sb.length() > 0) sb.append(" · ");
            sb.append("Spd ").append(Math.round(moveMult * 100)).append("% / Dig ")
              .append(Math.round(mineMult * 100)).append("%");
        }
        return sb.toString();
    }
}
