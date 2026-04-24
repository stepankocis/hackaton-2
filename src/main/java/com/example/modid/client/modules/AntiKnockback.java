package com.example.modid.client.modules;

import net.minecraft.client.Minecraft;
import net.minecraft.network.play.server.SPacketEntityVelocity;
import net.minecraft.network.play.server.SPacketExplosion;
import net.minecraftforge.event.entity.living.LivingKnockBackEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/**
 * Anti-Knockback module.
 *
 * Negotiates velocity changes from the server and local combat.
 */
public class AntiKnockback {

    public static boolean isEnabled = false;

    @SubscribeEvent
    public void onKnockback(LivingKnockBackEvent event) {
        if (!isEnabled) return;

        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null) return;

        if (event.getEntityLiving() == mc.player) {
            event.setCanceled(true);
        }
    }

    private double savedMotionX, savedMotionY, savedMotionZ;
    private boolean hasSaved = false;

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (!isEnabled) {
            hasSaved = false;
            return;
        }

        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null) {
            hasSaved = false;
            return;
        }

        // Visual fix: Reset hurtTime to stop the camera from shaking when hit
        if (mc.player.hurtTime > 0) {
            mc.player.hurtTime = 0;
        }

        if (event.phase == TickEvent.Phase.START) {
            if (hasSaved) {
                // Restore previous motion, overwriting any velocity packets 
                // that arrived between ticks.
                mc.player.motionX = savedMotionX;
                mc.player.motionY = savedMotionY;
                mc.player.motionZ = savedMotionZ;
            }
        } else { // Phase.END
            // Save the motion result of the player's own movement logic
            savedMotionX = mc.player.motionX;
            savedMotionY = mc.player.motionY;
            savedMotionZ = mc.player.motionZ;
            hasSaved = true;
        }
    }
}
