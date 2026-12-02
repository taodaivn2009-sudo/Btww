package com.wolfforge.btw.client;

import com.wolfforge.btw.BtwForgeMod;
import com.wolfforge.btw.gui.ContainerBtwMachine;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.util.ResourceLocation;

/**
 * Multi-slot BTW Machine GUI (Client-Only):
 * Supports Cauldron, Crucible, Mill Stone, Brick Oven, Kiln, Filtered Hopper, and Block Dispenser.
 */
public class GuiBtwMachine extends GuiContainer {
    private static final ResourceLocation BG_TEX =
        new ResourceLocation(BtwForgeMod.MOD_ID, "textures/gui/btw_machine.png");

    private final IInventory machineInv;
    private final int guiType;

    public GuiBtwMachine(InventoryPlayer playerInv, IInventory machineInv, int guiType) {
        super(new ContainerBtwMachine(playerInv, machineInv, guiType));
        this.machineInv = machineInv;
        this.guiType = guiType;
        this.xSize = 176;
        this.ySize = 166;
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawDefaultBackground();
        super.drawScreen(mouseX, mouseY, partialTicks);
        this.renderHoveredToolTip(mouseX, mouseY);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        int left = this.guiLeft;
        int top = this.guiTop;

        // Bind generated background texture and also draw crisp vector frame + slot wells
        this.mc.getTextureManager().bindTexture(BG_TEX);
        this.drawTexturedModalRect(left, top, 0, 0, this.xSize, this.ySize);

        // Outer beveled Minecraft-style frame
        drawRect(left, top, left + this.xSize, top + this.ySize, 0xFFC6C6C6);
        drawRect(left + 2, top + 2, left + this.xSize - 2, top + this.ySize - 2, 0xFFD4D0C8);
        drawRect(left, top, left + this.xSize, top + 2, 0xFFFFFFFF);
        drawRect(left, top, left + 2, top + this.ySize, 0xFFFFFFFF);
        drawRect(left, top + this.ySize - 2, left + this.xSize, top + this.ySize, 0xFF555555);
        drawRect(left + this.xSize - 2, top, left + this.xSize, top + this.ySize, 0xFF555555);

        // Draw crisp recessed wells behind every container slot
        for (int i = 0; i < this.inventorySlots.inventorySlots.size(); i++) {
            Slot slot = this.inventorySlots.inventorySlots.get(i);
            int sx = left + slot.xPos - 1;
            int sy = top + slot.yPos - 1;
            drawRect(sx, sy, sx + 18, sy + 18, 0xFF373737);
            drawRect(sx + 1, sy + 1, sx + 18, sy + 18, 0xFFFFFFFF);
            drawRect(sx + 1, sy + 1, sx + 17, sy + 17, 0xFF8B8B8B);
        }

        // Processor progress bar & heat/torque badge
        if (guiType == ContainerBtwMachine.GUI_PROCESSOR) {
            int progress = machineInv.getField(0);
            int maxTicks = Math.max(1, machineInv.getField(1));
            int powerState = machineInv.getField(2);

            int barX = left + 86;
            int barY = top + 40;
            int barW = 32;
            int barH = 10;
            drawRect(barX, barY, barX + barW, barY + barH, 0xFF373737);
            int filled = Math.min(barW - 2, (progress * (barW - 2)) / maxTicks);
            if (filled > 0) {
                int fillColor = (powerState == 2) ? 0xFF38BDF8 : 0xFFF59E0B;
                drawRect(barX + 1, barY + 1, barX + 1 + filled, barY + barH - 1, fillColor);
            }

            // Heat / Power indicator lamp above progress bar
            int lampX = left + 96;
            int lampY = top + 24;
            int lampColor = (powerState == 2) ? 0xFF0284C7 : (powerState == 1 ? 0xFFEA580C : 0xFF64748B);
            drawRect(lampX, lampY, lampX + 12, lampY + 12, 0xFF1E293B);
            drawRect(lampX + 1, lampY + 1, lampX + 11, lampY + 11, lampColor);
        }
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        String title = machineInv.getName();
        this.fontRenderer.drawString(title, 8, 6, 0x303030);
        this.fontRenderer.drawString("Inventory", 8, 73, 0x404040);

        if (guiType == ContainerBtwMachine.GUI_PROCESSOR) {
            int powerState = machineInv.getField(2);
            String badge = (powerState == 2) ? "STOKED" : (powerState == 1 ? "ACTIVE" : "IDLE");
            int color = (powerState == 2) ? 0x0369A1 : (powerState == 1 ? 0xB45309 : 0x64748B);
            this.fontRenderer.drawString(badge, 84, 56, color);
        } else if (guiType == ContainerBtwMachine.GUI_HOPPER) {
            this.fontRenderer.drawString("Filter:", 46, 62, 0x404040);
            int powered = machineInv.getField(2);
            this.fontRenderer.drawString(powered > 0 ? "MECH ON" : "UNPOWERED", 104, 62, powered > 0 ? 0x15803D : 0x64748B);
        }
    }
}
