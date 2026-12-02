package com.wolfforge.btw.client;

import com.wolfforge.btw.block.BlockMechanicalAxle;
import com.wolfforge.btw.block.TileMechanicalAxle;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.util.EnumFacing;

/**
 * Animated 3D Rotating Wooden Mechanical Axle TESR:
 * Spins a slender wooden shaft + iron torque collar smoothly around the block's X, Y, or Z axis!
 */
public class RenderAxleTesr extends TileEntitySpecialRenderer<TileMechanicalAxle> {

    @Override
    public void render(TileMechanicalAxle te, double x, double y, double z, float partialTicks, int destroyStage, float alpha) {
        if (te == null || te.getWorld() == null) return;
        IBlockState state = te.getWorld().getBlockState(te.getPos());
        if (!(state.getBlock() instanceof BlockMechanicalAxle)) return;

        EnumFacing.Axis axis = state.getValue(BlockMechanicalAxle.AXIS);
        boolean powered = state.getValue(BlockMechanicalAxle.POWERED) || te.getCurrentTorque() > 0;
        float angle = powered
            ? ((te.getWorld().getTotalWorldTime() + partialTicks) * 9.0f) % 360.0f
            : 0.0f;

        GlStateManager.pushMatrix();
        GlStateManager.translate(x + 0.5, y + 0.5, z + 0.5);
        GlStateManager.disableTexture2D();
        GlStateManager.disableLighting();

        if (axis == EnumFacing.Axis.X) {
            GlStateManager.rotate(90.0f, 0.0f, 0.0f, 1.0f);
        } else if (axis == EnumFacing.Axis.Z) {
            GlStateManager.rotate(90.0f, 1.0f, 0.0f, 0.0f);
        }

        GlStateManager.rotate(angle, 0.0f, 1.0f, 0.0f);

        // Rotating wooden shaft core + iron torque collar rings
        TesrBoxHelper.drawBox(-0.14, -0.50, -0.14, 0.14, 0.50, 0.14, 0x785032, 255);
        int collarColor = powered ? 0xD97706 : 0x64748B;
        TesrBoxHelper.drawBox(-0.19, -0.12, -0.19, 0.19, 0.12, 0.19, collarColor, 255);

        GlStateManager.enableLighting();
        GlStateManager.enableTexture2D();
        GlStateManager.popMatrix();
    }
}
