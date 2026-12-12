package com.barelytethered.client;

import com.barelytethered.BarelyTetheredMod;
import com.barelytethered.core.TetherNetwork;
import com.barelytethered.core.TetherNode;
import com.barelytethered.platform.VersionBridge;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Renders glowing wireframe frame overlays on tethered blocks in MC 1.21.1.
 */
public final class TetherFrameRenderer121 {
    private TetherFrameRenderer121() {}

    public static void render(PoseStack poseStack, Camera camera) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        String dim = VersionBridge.get().getDimensionId(mc.level);
        List<TetherNode> nodes = ClientTetherCache.getNodesInDimension(dim);
        if (nodes.isEmpty()) return;

        Vec3 camPos = camera.getPosition();
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        VertexConsumer consumer = buffers.getBuffer(RenderType.lines());
        float alpha = BarelyTetheredMod.CONFIG.frameGlowAlpha();

        poseStack.pushPose();
        poseStack.translate(-camPos.x, -camPos.y, -camPos.z);

        for (TetherNode node : nodes) {
            double dx = node.x() + 0.5 - camPos.x;
            double dy = node.y() + 0.5 - camPos.y;
            double dz = node.z() + 0.5 - camPos.z;
            if (dx * dx + dy * dy + dz * dz > 96.0 * 96.0) continue;

            int rgb = 0x38BDF8;
            TetherNetwork net = ClientTetherCache.getNetwork(node.networkId());
            if (net != null) {
                rgb = net.colorRgb();
            }
            if (!node.isActive()) {
                rgb = 0x64748B;
            }
            float r = ((rgb >> 16) & 0xFF) / 255.0f;
            float g = ((rgb >> 8) & 0xFF) / 255.0f;
            float b = (rgb & 0xFF) / 255.0f;

            AABB box = new AABB(
                    node.x() - 0.004, node.y() - 0.004, node.z() - 0.004,
                    node.x() + 1.004, node.y() + 1.004, node.z() + 1.004
            );
            LevelRenderer.renderLineBox(poseStack, consumer, box, r, g, b, alpha);
        }

        poseStack.popPose();
        buffers.endBatch(RenderType.lines());
    }
}
