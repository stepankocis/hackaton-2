package com.example.modid.client.gui;

import com.example.modid.client.modules.ModuleManager;
import com.example.modid.client.modules.ModuleManager.ModuleEntry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

import java.io.IOException;

public class ClickGUI extends GuiScreen {

    // -- Colors --
    private static final int ACCENT_PRIMARY = 0xFF6C63FF;
    private static final int ACCENT_SECONDARY = 0xFF48B6FF;
    private static final int BG_DARK = 0xE6101020;
    private static final int BG_CARD = 0xCC1A1A2E;
    private static final int BG_CARD_HOVER = 0xCC252545;
    private static final int TEXT_PRIMARY = 0xFFE0E0E0;
    private static final int TEXT_SECONDARY = 0xFF8888AA;
    private static final int TEXT_KEYBIND = 0xFF6C63FF;
    private static final int TEXT_KEYBIND_LISTENING = 0xFFFF6655;
    private static final int TOGGLE_ON = 0xFF6C63FF;
    private static final int TOGGLE_OFF = 0xFF3A3A4A;
    private static final int TOGGLE_ON_KNOB = 0xFFFFFFFF;
    private static final int TOGGLE_OFF_KNOB = 0xFF666680;
    private static final int SEPARATOR = 0x33FFFFFF;
    private static final int HEADER_BG = 0xFF16162A;
    private static final int KEYBIND_BG = 0x33FFFFFF;
    private static final int KEYBIND_BG_LISTENING = 0x55FF4444;

    // Tracks which module is currently listening for a new keybind (-1 = none)
    private int listeningIndex = -1;

    // Scroll offset for when we have many modules
    private int scrollOffset = 0;

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        // Full-screen overlay
        drawRect(0, 0, width, height, 0x88000000);

        ScaledResolution sr = new ScaledResolution(mc);
        int centerX = sr.getScaledWidth() / 2;
        int centerY = sr.getScaledHeight() / 2;

        int panelWidth = 260;
        int headerHeight = 36;
        int moduleRowHeight = 36;
        int footerHeight = 24;
        int moduleCount = ModuleManager.MODULES.size();
        int panelHeight = headerHeight + (moduleCount * moduleRowHeight) + footerHeight;
        int panelX = centerX - panelWidth / 2;
        int panelY = centerY - panelHeight / 2;

        // ---- Panel Shadow ----
        drawRect(panelX - 3, panelY - 3, panelX + panelWidth + 3, panelY + panelHeight + 3, 0x44000000);
        drawRect(panelX - 2, panelY - 2, panelX + panelWidth + 2, panelY + panelHeight + 2, 0x66000000);
        drawRect(panelX - 1, panelY - 1, panelX + panelWidth + 1, panelY + panelHeight + 1, 0x88000000);

        // ---- Main Background ----
        drawRect(panelX, panelY, panelX + panelWidth, panelY + panelHeight, BG_DARK);

        // ---- Header ----
        drawRect(panelX, panelY, panelX + panelWidth, panelY + headerHeight, HEADER_BG);
        drawGradientHorizontal(panelX, panelY, panelX + panelWidth, panelY + 2, ACCENT_PRIMARY, ACCENT_SECONDARY);

        fontRenderer.drawStringWithShadow("MODULES", panelX + 12, panelY + 13, TEXT_PRIMARY);

        // Enabled count badge
        int enabledCount = 0;
        for (ModuleEntry m : ModuleManager.MODULES) {
            if (m.isEnabled()) enabledCount++;
        }
        String badge = enabledCount + "/" + moduleCount;
        int badgeWidth = fontRenderer.getStringWidth(badge);
        drawRect(panelX + panelWidth - badgeWidth - 20, panelY + 10, panelX + panelWidth - 10, panelY + 22, ACCENT_PRIMARY);
        fontRenderer.drawStringWithShadow(badge, panelX + panelWidth - badgeWidth - 15, panelY + 13, 0xFFFFFFFF);

        // ---- Module Rows ----
        int currentY = panelY + headerHeight;
        for (int i = 0; i < moduleCount; i++) {
            ModuleEntry entry = ModuleManager.MODULES.get(i);
            boolean enabled = entry.isEnabled();
            boolean isListening = (listeningIndex == i);

            int rowX = panelX;
            int rowY = currentY;
            int rowW = panelWidth;
            int rowH = moduleRowHeight;

            boolean hovered = mouseX >= rowX && mouseX <= rowX + rowW && mouseY >= rowY && mouseY <= rowY + rowH;

            // Row background
            drawRect(rowX, rowY, rowX + rowW, rowY + rowH, hovered ? BG_CARD_HOVER : BG_CARD);

            // Left accent bar when enabled
            if (enabled) {
                drawRect(rowX, rowY + 4, rowX + 3, rowY + rowH - 4, ACCENT_PRIMARY);
            }

            // Module name
            fontRenderer.drawStringWithShadow(entry.name, rowX + 12, rowY + 7, enabled ? 0xFFFFFFFF : TEXT_PRIMARY);

            // Description
            fontRenderer.drawStringWithShadow(entry.description, rowX + 12, rowY + 19, TEXT_SECONDARY);

            // Keybind badge (clickable area)
            String keyText = isListening ? "..." : entry.getKeyName();
            int keyWidth = fontRenderer.getStringWidth(keyText);
            int keyBadgeX = rowX + rowW - keyWidth - 55;
            int keyBadgeY = rowY + 11;
            int keyBgColor = isListening ? KEYBIND_BG_LISTENING : KEYBIND_BG;
            int keyTextColor = isListening ? TEXT_KEYBIND_LISTENING : TEXT_KEYBIND;
            drawRect(keyBadgeX - 4, keyBadgeY - 3, keyBadgeX + keyWidth + 4, keyBadgeY + 10, keyBgColor);
            fontRenderer.drawStringWithShadow(keyText, keyBadgeX, keyBadgeY, keyTextColor);

            // Toggle switch
            int toggleX = rowX + rowW - 30;
            int toggleY = rowY + 11;
            int toggleWidth = 18;
            int toggleHeight = 10;
            drawRect(toggleX, toggleY, toggleX + toggleWidth, toggleY + toggleHeight, enabled ? TOGGLE_ON : TOGGLE_OFF);
            int knobX = enabled ? toggleX + toggleWidth - 6 : toggleX + 1;
            drawRect(knobX, toggleY + 1, knobX + 5, toggleY + toggleHeight - 1, enabled ? TOGGLE_ON_KNOB : TOGGLE_OFF_KNOB);

            // Separator
            if (i < moduleCount - 1) {
                drawRect(rowX + 10, rowY + rowH - 1, rowX + rowW - 10, rowY + rowH, SEPARATOR);
            }

            currentY += moduleRowHeight;
        }

        // ---- Footer ----
        int footerY = currentY;
        drawRect(panelX, footerY, panelX + panelWidth, footerY + footerHeight, HEADER_BG);
        drawGradientHorizontal(panelX, footerY + footerHeight - 2, panelX + panelWidth, footerY + footerHeight, ACCENT_SECONDARY, ACCENT_PRIMARY);

        String footerText = listeningIndex >= 0 ? "Press a key to bind... (ESC to unbind)" : "Left-click: Toggle | Right-click: Bind key";
        int footerTextWidth = fontRenderer.getStringWidth(footerText);
        fontRenderer.drawStringWithShadow(footerText, centerX - footerTextWidth / 2, footerY + 8, listeningIndex >= 0 ? TEXT_KEYBIND_LISTENING : TEXT_SECONDARY);

        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        super.mouseClicked(mouseX, mouseY, mouseButton);

        ScaledResolution sr = new ScaledResolution(mc);
        int centerX = sr.getScaledWidth() / 2;
        int centerY = sr.getScaledHeight() / 2;

        int panelWidth = 260;
        int headerHeight = 36;
        int moduleRowHeight = 36;
        int footerHeight = 24;
        int moduleCount = ModuleManager.MODULES.size();
        int panelHeight = headerHeight + (moduleCount * moduleRowHeight) + footerHeight;
        int panelX = centerX - panelWidth / 2;
        int panelY = centerY - panelHeight / 2;

        int currentY = panelY + headerHeight;
        for (int i = 0; i < moduleCount; i++) {
            int rowX = panelX;
            int rowY = currentY;
            int rowW = panelWidth;
            int rowH = moduleRowHeight;

            if (mouseX >= rowX && mouseX <= rowX + rowW && mouseY >= rowY && mouseY <= rowY + rowH) {
                if (mouseButton == 0) {
                    // Left click: toggle module
                    if (listeningIndex < 0) {
                        ModuleManager.MODULES.get(i).toggle();
                        mc.getSoundHandler().playSound(net.minecraft.client.audio.PositionedSoundRecord.getMasterRecord(net.minecraft.init.SoundEvents.UI_BUTTON_CLICK, 1.0F));
                    }
                } else if (mouseButton == 1) {
                    // Right click: start listening for new keybind
                    listeningIndex = i;
                    mc.getSoundHandler().playSound(net.minecraft.client.audio.PositionedSoundRecord.getMasterRecord(net.minecraft.init.SoundEvents.UI_BUTTON_CLICK, 0.8F));
                }
                break;
            }
            currentY += moduleRowHeight;
        }
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        if (listeningIndex >= 0) {
            // We are listening for a keybind
            if (keyCode == Keyboard.KEY_ESCAPE) {
                // Unbind the key
                ModuleManager.MODULES.get(listeningIndex).keyCode = 0;
            } else {
                // Assign new key
                ModuleManager.MODULES.get(listeningIndex).keyCode = keyCode;
            }
            listeningIndex = -1;
            return; // Don't pass ESC to super (which would close the GUI)
        }

        // Normal key handling: ESC or Right Shift to close
        if (keyCode == Keyboard.KEY_ESCAPE || keyCode == Keyboard.KEY_RSHIFT) {
            mc.displayGuiScreen(null);
        }
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    // ---- Horizontal gradient helper ----
    private void drawGradientHorizontal(int left, int top, int right, int bottom, int colorLeft, int colorRight) {
        GlStateManager.disableTexture2D();
        GlStateManager.enableBlend();
        GlStateManager.disableAlpha();
        GlStateManager.tryBlendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
        GlStateManager.shadeModel(GL11.GL_SMOOTH);

        float a1 = (float)(colorLeft >> 24 & 255) / 255.0F;
        float r1 = (float)(colorLeft >> 16 & 255) / 255.0F;
        float g1 = (float)(colorLeft >> 8 & 255) / 255.0F;
        float b1 = (float)(colorLeft & 255) / 255.0F;
        float a2 = (float)(colorRight >> 24 & 255) / 255.0F;
        float r2 = (float)(colorRight >> 16 & 255) / 255.0F;
        float g2 = (float)(colorRight >> 8 & 255) / 255.0F;
        float b2 = (float)(colorRight & 255) / 255.0F;

        net.minecraft.client.renderer.Tessellator tessellator = net.minecraft.client.renderer.Tessellator.getInstance();
        net.minecraft.client.renderer.BufferBuilder buffer = tessellator.getBuffer();
        buffer.begin(GL11.GL_QUADS, net.minecraft.client.renderer.vertex.DefaultVertexFormats.POSITION_COLOR);
        buffer.pos(left, bottom, 0).color(r1, g1, b1, a1).endVertex();
        buffer.pos(right, bottom, 0).color(r2, g2, b2, a2).endVertex();
        buffer.pos(right, top, 0).color(r2, g2, b2, a2).endVertex();
        buffer.pos(left, top, 0).color(r1, g1, b1, a1).endVertex();
        tessellator.draw();

        GlStateManager.shadeModel(GL11.GL_FLAT);
        GlStateManager.disableBlend();
        GlStateManager.enableAlpha();
        GlStateManager.enableTexture2D();
    }
}
