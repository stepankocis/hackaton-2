package com.example.modid.client.modules;

import net.minecraft.client.Minecraft;
import net.minecraft.network.play.client.CPacketPlayer;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

public class NoFall {

    public static boolean isEnabled = false;

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (!isEnabled || event.phase != TickEvent.Phase.END) return;

        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null || mc.world == null) return;

        // Spoof onGround = true when falling to prevent fall damage
        // Inspired by RavenBS++ NoFall "Spoof" mode
        if (mc.player.fallDistance > 2.0F) {
            mc.player.connection.sendPacket(new CPacketPlayer(true));
        }
    }
}
