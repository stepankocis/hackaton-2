package com.example.modid.client.modules;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class KillAura {

    public static boolean isEnabled = false;
    private static final double DEFAULT_RANGE = 4.0D;

    private double getRange() {
        return Reach.isEnabled ? Reach.REACH_DISTANCE : DEFAULT_RANGE;
    }

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (!isEnabled || event.phase != TickEvent.Phase.END) return;

        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null || mc.world == null || mc.player.isDead) return;

        double range = getRange();

        // In 1.12.2, we must respect attack cooldown to actually deal damage.
        if (mc.player.getCooledAttackStrength(0.0F) >= 1.0F) {
            
            // Find valid targets within range
            List<Entity> targets = mc.world.loadedEntityList.stream()
                .filter(entity -> entity != mc.player)
                .filter(entity -> entity.isEntityAlive())
                .filter(entity -> entity instanceof IMob || entity instanceof EntityPlayer)
                .filter(entity -> mc.player.getDistance(entity) <= range)
                .filter(entity -> mc.player.canEntityBeSeen(entity)) // Ensure line of sight
                .sorted(Comparator.comparingDouble(entity -> mc.player.getDistanceSq(entity)))
                .collect(Collectors.toList());

            if (!targets.isEmpty()) {
                Entity target = targets.get(0); // Attack the closest valid target
                mc.playerController.attackEntity(mc.player, target);
                mc.player.swingArm(net.minecraft.util.EnumHand.MAIN_HAND);
            }
        }
    }
}
