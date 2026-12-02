package com.wolfforge.btw.client;

import com.wolfforge.btw.block.TileWindmillAnchor;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;

/**
 * Giant Animated 3D BTW Windmill Renderer:
 * Renders 4 huge timber blades + woven Hemp Fabric sails rotating smoothly with wind & storms!
 */
public class RenderWindmillTesr extends TileEntitySpecialRenderer<TileWindmillAnchor> {

    @Override
    public void render(TileWindmillAnchor te, double x, double y, double z, float partialTicks, int destroyStage, float alpha) {
        if (te == null || te.getWorld() == null) return;

        int torque = te.getCurrentTorque();
        boolean storm = te.isOverloaded();
        float speed = torque <= 0 ? 0.0f : (storm ? 6.5f : (torque > 130 ? 3.2f : 1.6f));
        float angle = (speed > 0.0f)
            ? ((te.getWorld().getTotalWorldTime() + partialTicks) * speed) % 360.0f
            : 0.0f;

        GlStateManager.pushMatrix();
        GlStateManager.translate(x + 0.5, y + 0.5, z + 0.5);
        GlStateManager.disableTexture2D();
        GlStateManager.disableLighting();
        GlStateManager.disableCull();

        GlStateManager.rotate(angle, 0.0f, 0.0f, 1.0f);

        // Central hub (flashes amber-red when storm overloaded!)
        int hubColor = storm ? 0xDC2626 : 0x5C3A21;
        TesrBoxHelper.drawBox(-0.42, -0.42, -0.58, 0.42, 0.42, 0.58, hubColor, 255);

        // 4 massive 5.2-block Windmill blades with Hemp Fabric sails
        for (int blade = 0; blade < 4; blade++) {
            GlStateManager.pushMatrix();
            GlStateManager.rotate(blade * 90.0f, 0.0f, 0.0f, 1.0f);

            // Main timber spar
            TesrBoxHelper.drawBox(-0.14, 0.35, -0.14, 0.14, 5.4, 0.14, 0x6B4428, 255);

            // Cross ribs & woven Hemp Fabric sail panel (slight 12-degree pitch!)
            GlStateManager.rotate(12.0f, 0.0f, 1.0f, 0.0f);
            TesrBoxHelper.drawBox(0.14, 1.1, -0.05, 1.15, 5.2, 0.05, 0xEAE4D3, 255);
            // Wooden lattice slats across the sail
            for (double sy = 1.2; sy <= 5.1; sy += 0.95) {
                TesrBoxHelper.drawBox(0.12, sy, -0.08, 1.18, sy + 0.10, 0.08, 0x785032, 255);
            }
            // Outer sail rim timber
            TesrBoxHelper.drawBox(1.12, 1.1, -0.08, 1.22, 5.2, 0.08, 0x5C3A21, 255);

            GlStateManager.popMatrix();
        }

        GlStateManager.enableCull();
        GlStateManager.enableLighting();
        GlStateManager.enableTexture2D();
        GlStateManager.popMatrix();
    }
}
