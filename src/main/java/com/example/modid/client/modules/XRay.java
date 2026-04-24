package com.example.modid.client.modules;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.opengl.GL11;

import java.awt.Color;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class XRay {

    public static boolean isEnabled = false;
    private final Map<BlockPos, Color> oreBlocks = new ConcurrentHashMap<>();
    private int tickCounter = 0;
    private boolean isScanning = false;

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (!isEnabled || event.phase != TickEvent.Phase.END) return;
        
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.world == null || mc.player == null) return;

        tickCounter++;
        // Scan around the player every 2 seconds (40 ticks) to avoid lag
        if (tickCounter >= 40) {
            tickCounter = 0;
            if (!isScanning) {
                scanOresAsync(mc);
            }
        }
    }

    private void scanOresAsync(Minecraft mc) {
        BlockPos playerPos = mc.player.getPosition();
        isScanning = true;
        
        new Thread(() -> {
            Map<BlockPos, Color> newOres = new ConcurrentHashMap<>();
            int radius = 32;
            for (int x = -radius; x <= radius; x++) {
                for (int y = -radius; y <= radius; y++) {
                    for (int z = -radius; z <= radius; z++) {
                        BlockPos pos = playerPos.add(x, y, z);
                        if (pos.getY() < 0 || pos.getY() > 255) continue;
                        
                        IBlockState state = mc.world.getBlockState(pos);
                        Block block = state.getBlock();
                        
                        if (block == Blocks.DIAMOND_ORE) {
                            newOres.put(pos, Color.CYAN);
                        } else if (block == Blocks.GOLD_ORE) {
                            newOres.put(pos, Color.YELLOW);
                        } else if (block == Blocks.IRON_ORE) {
                            newOres.put(pos, new Color(255, 200, 150));
                        } else if (block == Blocks.EMERALD_ORE) {
                            newOres.put(pos, Color.GREEN);
                        } else if (block == Blocks.LAPIS_ORE) {
                            newOres.put(pos, Color.BLUE);
                        } else if (block == Blocks.REDSTONE_ORE || block == Blocks.LIT_REDSTONE_ORE) {
                            newOres.put(pos, Color.RED);
                        } else if (block == Blocks.COAL_ORE) {
                            newOres.put(pos, Color.DARK_GRAY);
                        }
                    }
                }
            }
            oreBlocks.clear();
            oreBlocks.putAll(newOres);
            isScanning = false;
        }).start();
    }

    @SubscribeEvent
    public void onRenderWorldLast(RenderWorldLastEvent event) {
        if (!isEnabled || oreBlocks.isEmpty()) return;

        Minecraft mc = Minecraft.getMinecraft();
        double renderPosX = mc.getRenderManager().viewerPosX;
        double renderPosY = mc.getRenderManager().viewerPosY;
        double renderPosZ = mc.getRenderManager().viewerPosZ;

        GlStateManager.pushMatrix();
        GlStateManager.enableBlend();
        GlStateManager.disableDepth();
        GlStateManager.disableTexture2D();
        GlStateManager.disableLighting();
        GlStateManager.depthMask(false);
        GlStateManager.tryBlendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
        GL11.glLineWidth(2.0f);

        for (Map.Entry<BlockPos, Color> entry : oreBlocks.entrySet()) {
            BlockPos pos = entry.getKey();
            Color color = entry.getValue();

            double x = pos.getX() - renderPosX;
            double y = pos.getY() - renderPosY;
            double z = pos.getZ() - renderPosZ;

            AxisAlignedBB bb = new AxisAlignedBB(x, y, z, x + 1.0D, y + 1.0D, z + 1.0D);
            RenderGlobal.drawSelectionBoundingBox(bb, color.getRed() / 255.0f, color.getGreen() / 255.0f, color.getBlue() / 255.0f, 1.0f);
        }

        GlStateManager.depthMask(true);
        GlStateManager.enableDepth();
        GlStateManager.enableTexture2D();
        GlStateManager.enableLighting();
        GlStateManager.disableBlend();
        GlStateManager.popMatrix();
    }
}
