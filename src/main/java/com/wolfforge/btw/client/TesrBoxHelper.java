package com.wolfforge.btw.client;

import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import org.lwjgl.opengl.GL11;

/**
 * Clean Minecraft-shaded 3D box primitive builder for WolfForge animated TESRs
 * (Windmill sails, Water Wheel paddles, rotating Axle shafts, pumping Bellows, molten Crucible).
 */
public final class TesrBoxHelper {
    private TesrBoxHelper() {}

    public static void drawBox(
        double minX, double minY, double minZ,
        double maxX, double maxY, double maxZ,
        int rgb, int alpha
    ) {
        int r = (rgb >> 16) & 0xFF;
        int g = (rgb >> 8) & 0xFF;
        int b = rgb & 0xFF;

        int rTop = Math.min(255, (int) (r * 1.12f));
        int gTop = Math.min(255, (int) (g * 1.12f));
        int bTop = Math.min(255, (int) (b * 1.12f));

        int rSide = (int) (r * 0.86f);
        int gSide = (int) (g * 0.86f);
        int bSide = (int) (b * 0.86f);

        int rBot = (int) (r * 0.65f);
        int gBot = (int) (g * 0.65f);
        int bBot = (int) (b * 0.65f);

        Tessellator tess = Tessellator.getInstance();
        BufferBuilder buf = tess.getBuffer();
        buf.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR);

        // Top (+Y)
        buf.pos(minX, maxY, maxZ).color(rTop, gTop, bTop, alpha).endVertex();
        buf.pos(maxX, maxY, maxZ).color(rTop, gTop, bTop, alpha).endVertex();
        buf.pos(maxX, maxY, minZ).color(rTop, gTop, bTop, alpha).endVertex();
        buf.pos(minX, maxY, minZ).color(rTop, gTop, bTop, alpha).endVertex();

        // Bottom (-Y)
        buf.pos(minX, minY, minZ).color(rBot, gBot, bBot, alpha).endVertex();
        buf.pos(maxX, minY, minZ).color(rBot, gBot, bBot, alpha).endVertex();
        buf.pos(maxX, minY, maxZ).color(rBot, gBot, bBot, alpha).endVertex();
        buf.pos(minX, minY, maxZ).color(rBot, gBot, bBot, alpha).endVertex();

        // North (-Z)
        buf.pos(maxX, minY, minZ).color(rSide, gSide, bSide, alpha).endVertex();
        buf.pos(minX, minY, minZ).color(rSide, gSide, bSide, alpha).endVertex();
        buf.pos(minX, maxY, minZ).color(rSide, gSide, bSide, alpha).endVertex();
        buf.pos(maxX, maxY, minZ).color(rSide, gSide, bSide, alpha).endVertex();

        // South (+Z)
        buf.pos(minX, minY, maxZ).color(rSide, gSide, bSide, alpha).endVertex();
        buf.pos(maxX, minY, maxZ).color(rSide, gSide, bSide, alpha).endVertex();
        buf.pos(maxX, maxY, maxZ).color(rSide, gSide, bSide, alpha).endVertex();
        buf.pos(minX, maxY, maxZ).color(rSide, gSide, bSide, alpha).endVertex();

        // West (-X)
        buf.pos(minX, minY, minZ).color(r, g, b, alpha).endVertex();
        buf.pos(minX, minY, maxZ).color(r, g, b, alpha).endVertex();
        buf.pos(minX, maxY, maxZ).color(r, g, b, alpha).endVertex();
        buf.pos(minX, maxY, minZ).color(r, g, b, alpha).endVertex();

        // East (+X)
        buf.pos(maxX, minY, maxZ).color(r, g, b, alpha).endVertex();
        buf.pos(maxX, minY, minZ).color(r, g, b, alpha).endVertex();
        buf.pos(maxX, maxY, minZ).color(r, g, b, alpha).endVertex();
        buf.pos(maxX, maxY, maxZ).color(r, g, b, alpha).endVertex();

        tess.draw();
    }
}
