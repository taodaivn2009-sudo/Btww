package com.wolfforge.btw.client;

import com.wolfforge.btw.block.TileBellows;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;

/**
 * Animated 3D BTW Bellows TESR:
 * Smoothly inflates & compresses the wooden lid and leather accordion pleats when mechanically powered!
 */
public class RenderBellowsTesr extends TileEntitySpecialRenderer<TileBellows> {

    @Override
    public void render(TileBellows te, double x, double y, double z, float partialTicks, int destroyStage, float alpha) {
        if (te == null || te.getWorld() == null) return;

        double phase = te.isPumping()
            ? 0.5 + 0.5 * Math.sin((te.getWorld().getTotalWorldTime() + partialTicks) * 0.35)
            : 1.0;
        double topHeight = 0.38 + phase * 0.42;

        GlStateManager.pushMatrix();
        GlStateManager.translate(x, y, z);
        GlStateManager.disableTexture2D();
        GlStateManager.disableLighting();

        // Pleated tanned leather bellows midsection stretching vertically with phase
        TesrBoxHelper.drawBox(0.14, 0.18, 0.14, 0.86, topHeight, 0.86, 0x92400E, 255);
        // Moving top wooden compression paddle
        TesrBoxHelper.drawBox(0.06, topHeight, 0.06, 0.94, topHeight + 0.14, 0.94, 0x6B4428, 255);

        GlStateManager.enableLighting();
        GlStateManager.enableTexture2D();
        GlStateManager.popMatrix();
    }
}
