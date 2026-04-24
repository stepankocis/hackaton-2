package com.example.modid.client.modules;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.List;

public class Reach {

    public static boolean isEnabled = false;
    public static final double REACH_DISTANCE = 30.0D; // Extended reach distance

    @SubscribeEvent
    public void onMouse(MouseEvent event) {
        if (!isEnabled || !event.isButtonstate()) return;
        
        int button = event.getButton();
        if (button != 0 && button != 1) return; // Only process left (0) and right (1) clicks

        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null || mc.world == null || mc.getRenderViewEntity() == null) return;

        Entity viewEntity = mc.getRenderViewEntity();
        
        Vec3d eyePosition = viewEntity.getPositionEyes(mc.getRenderPartialTicks());
        Vec3d lookVector = viewEntity.getLook(mc.getRenderPartialTicks());
        Vec3d reachVector = new Vec3d(eyePosition.x + lookVector.x * REACH_DISTANCE, eyePosition.y + lookVector.y * REACH_DISTANCE, eyePosition.z + lookVector.z * REACH_DISTANCE);

        // 1. Raytrace for Blocks
        RayTraceResult blockTrace = viewEntity.rayTrace(REACH_DISTANCE, mc.getRenderPartialTicks());
        double blockDist = blockTrace != null ? eyePosition.distanceTo(blockTrace.hitVec) : REACH_DISTANCE;

        // 2. Raytrace for Entities
        Entity pointedEntity = null;
        Vec3d hitVec = null;
        double closestEntityDist = REACH_DISTANCE;

        List<Entity> list = mc.world.getEntitiesWithinAABBExcludingEntity(viewEntity, viewEntity.getEntityBoundingBox().expand(lookVector.x * REACH_DISTANCE, lookVector.y * REACH_DISTANCE, lookVector.z * REACH_DISTANCE).grow(1.0D, 1.0D, 1.0D));

        for (Entity entity : list) {
            if (entity.canBeCollidedWith()) {
                float collisionBorderSize = entity.getCollisionBorderSize();
                AxisAlignedBB axisalignedbb = entity.getEntityBoundingBox().grow((double)collisionBorderSize);
                RayTraceResult raytraceresult = axisalignedbb.calculateIntercept(eyePosition, reachVector);

                if (axisalignedbb.contains(eyePosition)) {
                    if (closestEntityDist >= 0.0D) {
                        pointedEntity = entity;
                        hitVec = raytraceresult == null ? eyePosition : raytraceresult.hitVec;
                        closestEntityDist = 0.0D;
                    }
                } else if (raytraceresult != null) {
                    double distanceToHit = eyePosition.distanceTo(raytraceresult.hitVec);

                    if (distanceToHit < closestEntityDist || closestEntityDist == 0.0D) {
                        pointedEntity = entity;
                        hitVec = raytraceresult.hitVec;
                        closestEntityDist = distanceToHit;
                    }
                }
            }
        }

        // Action Logic based on what we hit first (Entity or Block)
        if (pointedEntity != null && closestEntityDist <= blockDist) {
            // We hit an entity!
            if (button == 0 && closestEntityDist > 3.0D) { // Left Click (Attack)
                mc.playerController.attackEntity(mc.player, pointedEntity);
                mc.player.swingArm(net.minecraft.util.EnumHand.MAIN_HAND);
                event.setCanceled(true); // Cancel original event to prevent ghost interactions
            } else if (button == 1 && closestEntityDist > 3.0D) { // Right Click (Interact)
                mc.playerController.interactWithEntity(mc.player, pointedEntity, net.minecraft.util.EnumHand.MAIN_HAND);
                mc.player.swingArm(net.minecraft.util.EnumHand.MAIN_HAND);
                event.setCanceled(true);
            }
        } else if (blockTrace != null && blockTrace.typeOfHit == RayTraceResult.Type.BLOCK) {
            // We hit a block!
            if (button == 1 && blockDist > mc.playerController.getBlockReachDistance()) { // Right Click (Interact)
                mc.playerController.processRightClickBlock(mc.player, mc.world, blockTrace.getBlockPos(), blockTrace.sideHit, blockTrace.hitVec, net.minecraft.util.EnumHand.MAIN_HAND);
                mc.player.swingArm(net.minecraft.util.EnumHand.MAIN_HAND);
                event.setCanceled(true);
            }
        }
    }
}
