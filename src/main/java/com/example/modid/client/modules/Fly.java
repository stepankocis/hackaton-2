package com.example.modid.client.modules;

import net.minecraft.client.Minecraft;
import net.minecraft.network.play.client.CPacketPlayer;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/**
 * Client-side flight that works on vanilla servers.
 * Enables creative-like flight by setting allowFlying every tick
 * and spoofing onGround packets to prevent kick for "flying is not enabled".
 */
public class Fly {

    public static boolean isEnabled = false;
    private int tickCounter = 0;

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;

        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null || mc.world == null) return;

        if (isEnabled) {
            // Force-enable flight capabilities every tick
            mc.player.capabilities.allowFlying = true;

            // If the player is actively flying, spoof onGround packets periodically
            // to prevent vanilla anti-cheat kick ("Flying is not enabled on this server")
            if (mc.player.capabilities.isFlying) {
                tickCounter++;
                // Every 40 ticks (~2 seconds), send a spoofed onGround packet
                if (tickCounter >= 40) {
                    tickCounter = 0;
                    mc.player.connection.sendPacket(new CPacketPlayer(true));
                }
            } else {
                tickCounter = 0;
            }
        }
    }

    /**
     * Called when the module is toggled.
     * Handles enabling/disabling flight state.
     */
    public static void onToggle() {
        isEnabled = !isEnabled;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null) return;

        if (isEnabled) {
            mc.player.capabilities.allowFlying = true;
        } else {
            // Only disable if player isn't in creative mode
            if (!mc.player.capabilities.isCreativeMode) {
                mc.player.capabilities.isFlying = false;
                mc.player.capabilities.allowFlying = false;
            }
        }
    }
}
