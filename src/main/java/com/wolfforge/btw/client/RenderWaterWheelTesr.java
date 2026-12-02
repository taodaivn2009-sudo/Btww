package com.wolfforge.btw.client;

import com.wolfforge.btw.block.TileWaterWheelAnchor;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;

/**
 * Giant Animated 3D BTW Water Wheel Renderer:
 * Renders an 8-paddle spoked wooden water wheel rotating steadily when touching water.
 */
public class RenderWaterWheelTesr extends TileEntitySpecialRenderer<TileWaterWheelAnchor> {

    @Override
    public void render(TileWaterWheelAnchor te, double x, double y, double z, float partialTicks, int destroyStage, float alpha) {
        if (te == null || te.getWorld() == null) return;

        int torque = te.getCurrentTorque();
        float angle = (torque > 0)
            ? ((te.getWorld().getTotalWorldTime() + partialTicks) * 1.4f) % 360.0f
            : 0.0f;

        GlStateManager.pushMatrix();
        GlStateManager.translate(x + 0.5, y + 0.5, z + 0.5);
        GlStateManager.disableTexture2D();
        GlStateManager.disableLighting();
        GlStateManager.disableCull();

        GlStateManager.rotate(angle, 0.0f, 0.0f, 1.0f);

        // Wet timber center hub
        TesrBoxHelper.drawBox(-0.38, -0.38, -0.56, 0.38, 0.38, 0.56, 0x452C1B, 255);

        // 8 wooden spokes + wide water paddles + rim segments
        for (int i = 0; i < 8; i++) {
            GlStateManager.pushMatrix();
            GlStateManager.rotate(i * 45.0f, 0.0f, 0.0f, 1.0f);

            // Spoke beam
            TesrBoxHelper.drawBox(-0.10, 0.30, -0.10, 0.10, 2.75, 0.10, 0x6B4428, 255);
            // Wide wooden water paddle bucket
            TesrBoxHelper.drawBox(-0.14, 2.10, -0.52, 0.14, 2.85, 0.52, 0x855834, 255);
            // Rim brace
            TesrBoxHelper.drawBox(-0.85, 2.25, -0.45, 0.85, 2.40, -0.35, 0x452C1B, 255);
            TesrBoxHelper.drawBox(-0.85, 2.25, 0.35, 0.85, 2.40, 0.45, 0x452C1B, 255);

            GlStateManager.popMatrix();
        }

        GlStateManager.enableCull();
        GlStateManager.enableLighting();
        GlStateManager.enableTexture2D();
        GlStateManager.popMatrix();
    }
}
