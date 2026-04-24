package com.example.modid.client.modules;

import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/**
 * Fullbright module - increases game gamma to maximum brightness
 * Makes everything visible even in complete darkness
 */
public class Fullbright {

    public static boolean isEnabled = false;
    private static final float MAX_GAMMA = 100.0F;
    private static final float NORMAL_GAMMA = 1.0F;

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;

        Minecraft mc = Minecraft.getMinecraft();
        if (mc.gameSettings == null) return;

        if (isEnabled) {
            // Set gamma to maximum for full brightness
            mc.gameSettings.gammaSetting = MAX_GAMMA;
        } else {
            // Restore normal gamma when disabled
            if (mc.gameSettings.gammaSetting == MAX_GAMMA) {
                mc.gameSettings.gammaSetting = NORMAL_GAMMA;
            }
        }
    }
}