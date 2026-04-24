package com.example.modid.client.modules;

import net.minecraft.client.Minecraft;
import net.minecraft.network.play.client.CPacketPlayer;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;

public class Criticals {

    public static boolean isEnabled = false;

    @SubscribeEvent
    public void onAttack(AttackEntityEvent event) {
        if (!isEnabled) return;

        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null || event.getEntityPlayer() != mc.player) return;

        // Only spoof if the player is on the ground (no need if already in air)
        if (mc.player.onGround) {
            // Send spoofed position packets to trick the server into thinking we're falling
            // This triggers the critical hit check without actually jumping
            double x = mc.player.posX;
            double y = mc.player.posY;
            double z = mc.player.posZ;

            // Tiny upward offset followed by a return to ground - server sees us as "falling"
            mc.player.connection.sendPacket(new CPacketPlayer.Position(x, y + 0.0625D, z, false));
            mc.player.connection.sendPacket(new CPacketPlayer.Position(x, y, z, false));
            mc.player.connection.sendPacket(new CPacketPlayer.Position(x, y + 1.1E-5D, z, false));
            mc.player.connection.sendPacket(new CPacketPlayer.Position(x, y, z, false));
        }
    }
}
