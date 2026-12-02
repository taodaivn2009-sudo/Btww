package com.wolfforge.btw.client;

import com.wolfforge.btw.common.SurvivalPenaltyMath;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class HudPenaltyOverlay {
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
            int alpha = gloomStage == 3 ? 135 : (gloomStage == 2 ? 85 : 40);
            int color = (alpha << 24) | 0x05050A;
            Gui.drawRect(0, 0, width, 18, color);
            Gui.drawRect(0, height - 18, width, height, color);
        }

        float moveMult = ClientSurvivalCache.getMoveMultiplier();
        float mineMult = ClientSurvivalCache.getMineMultiplier();
        if (moveMult < 0.99f || mineMult < 0.99f || gloomStage > 0) {
            String status = buildStatusLabel(moveMult, mineMult, gloomStage);
            int textWidth = mc.fontRenderer.getStringWidth(status);
            int x = (width - textWidth) / 2;
            int y = height - 54;
            mc.fontRenderer.drawStringWithShadow(status, x, y, gloomStage >= 2 ? 0xEF4444 : 0xF59E0B);
        }
    }

    private String buildStatusLabel(float moveMult, float mineMult, int gloomStage) {
        StringBuilder sb = new StringBuilder();
        if (moveMult < 0.99f) {
            sb.append("Speed ").append(Math.round(moveMult * 100)).append("%");
        }
        if (mineMult < 0.99f) {
            if (sb.length() > 0) sb.append(" | ");
            sb.append("Dig ").append(Math.round(mineMult * 100)).append("%");
        }
        if (gloomStage > 0) {
            if (sb.length() > 0) sb.append(" | ");
            sb.append(gloomStage == 3 ? "DREAD" : (gloomStage == 2 ? "TERROR" : "GLOOM"));
        }
        return sb.toString();
    }
}
