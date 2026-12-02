package com.wolfforge.btw.client;

import com.wolfforge.btw.block.TileBtwProcessor;
import com.wolfforge.btw.registry.BtwRegistry;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;

/**
 * Animated 3D Processor Contents TESR:
 * - Cauldron: simmering broth/tannin liquid rising inside the hollow iron basin
 * - Crucible: glowing molten Soulforged Steel / Hellfire pool when Stoked
 * - Mill Stone: spinning upper grindstone wheel when mechanically powered!
 */
public class RenderProcessorContentsTesr extends TileEntitySpecialRenderer<TileBtwProcessor> {

    @Override
    public void render(TileBtwProcessor te, double x, double y, double z, float partialTicks, int destroyStage, float alpha) {
        if (te == null || te.getWorld() == null) return;
        Block self = te.getWorld().getBlockState(te.getPos()).getBlock();
        int power = te.getPowerState();

        GlStateManager.pushMatrix();
        GlStateManager.disableTexture2D();
        GlStateManager.disableLighting();

        if (self == BtwRegistry.CAULDRON && (power > 0 || te.hasAnyInput())) {
            double bubble = power > 0 ? Math.sin((te.getWorld().getTotalWorldTime() + partialTicks) * 0.4) * 0.025 : 0.0;
            int liquidColor = (power == 2) ? 0xD97706 : 0x0284C7;
            GlStateManager.translate(x, y, z);
            TesrBoxHelper.drawBox(0.16, 0.25, 0.16, 0.84, 0.72 + bubble, 0.84, liquidColor, 220);
        } else if (self == BtwRegistry.CRUCIBLE && (power > 0 || te.hasAnyInput())) {
            double pulse = power == 2 ? Math.sin((te.getWorld().getTotalWorldTime() + partialTicks) * 0.45) * 0.025 : 0.0;
            int moltenColor = (power == 2) ? 0xF97316 : 0x475569;
            GlStateManager.translate(x, y, z);
            TesrBoxHelper.drawBox(0.16, 0.25, 0.16, 0.84, 0.68 + pulse, 0.84, moltenColor, 240);
        } else if (self == BtwRegistry.MILL_STONE) {
            float angle = (power > 0)
                ? ((te.getWorld().getTotalWorldTime() + partialTicks) * 6.0f) % 360.0f
                : 0.0f;
            GlStateManager.translate(x + 0.5, y + 0.76, z + 0.5);
            GlStateManager.rotate(angle, 0.0f, 1.0f, 0.0f);
            // Rotating upper grindstone runner wheel + wooden drive cross
            TesrBoxHelper.drawBox(-0.42, -0.14, -0.42, 0.42, 0.18, 0.42, 0x94A3B8, 255);
            TesrBoxHelper.drawBox(-0.10, 0.18, -0.46, 0.10, 0.24, 0.46, 0x785032, 255);
        }

        GlStateManager.enableLighting();
        GlStateManager.enableTexture2D();
        GlStateManager.popMatrix();
    }
}
