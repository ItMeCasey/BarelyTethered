package com.barelytethered.client;

import com.barelytethered.BarelyTetheredMod;
import com.barelytethered.core.TetherNetwork;
import com.barelytethered.core.TetherNode;
import com.barelytethered.platform.VersionBridge;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

import java.util.List;

/**
 * Renders glowing 12-edge wireframe frame overlays on tethered blocks in MC 26.1.2.
 */
public final class TetherFrameRenderer26 {
    private TetherFrameRenderer26() {}

    public static void render(PoseStack poseStack) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        String dim = VersionBridge.get().getDimensionId(mc.level);
        List<TetherNode> nodes = ClientTetherCache.getNodesInDimension(dim);
        if (nodes.isEmpty()) return;

        Camera camera = mc.gameRenderer.getMainCamera();
        Vec3 camPos = camera.position();
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        VertexConsumer consumer = buffers.getBuffer(RenderTypes.lines());
        float alpha = BarelyTetheredMod.CONFIG.frameGlowAlpha();

        poseStack.pushPose();
        poseStack.translate(-camPos.x, -camPos.y, -camPos.z);
        Matrix4f mat = poseStack.last().pose();

        for (TetherNode node : nodes) {
            double dx = node.x() + 0.5 - camPos.x;
            double dy = node.y() + 0.5 - camPos.y;
            double dz = node.z() + 0.5 - camPos.z;
            if (dx * dx + dy * dy + dz * dz > 96.0 * 96.0) continue;

            int rgb = 0x38BDF8;
            TetherNetwork net = ClientTetherCache.getNetwork(node.networkId());
            if (net != null) rgb = net.colorRgb();
            if (!node.isActive()) rgb = 0x64748B;

            float r = ((rgb >> 16) & 0xFF) / 255.0f;
            float g = ((rgb >> 8) & 0xFF) / 255.0f;
            float b = (rgb & 0xFF) / 255.0f;

            drawWireBox(consumer, mat,
                    node.x() - 0.004f, node.y() - 0.004f, node.z() - 0.004f,
                    node.x() + 1.004f, node.y() + 1.004f, node.z() + 1.004f,
                    r, g, b, alpha);
        }

        poseStack.popPose();
        buffers.endBatch(RenderTypes.lines());
    }

    private static void drawWireBox(VertexConsumer c, Matrix4f m,
                                    float x0, float y0, float z0, float x1, float y1, float z1,
                                    float r, float g, float b, float a) {
        line(c, m, x0, y0, z0, x1, y0, z0, r, g, b, a);
        line(c, m, x1, y0, z0, x1, y0, z1, r, g, b, a);
        line(c, m, x1, y0, z1, x0, y0, z1, r, g, b, a);
        line(c, m, x0, y0, z1, x0, y0, z0, r, g, b, a);

        line(c, m, x0, y1, z0, x1, y1, z0, r, g, b, a);
        line(c, m, x1, y1, z0, x1, y1, z1, r, g, b, a);
        line(c, m, x1, y1, z1, x0, y1, z1, r, g, b, a);
        line(c, m, x0, y1, z1, x0, y1, z0, r, g, b, a);

        line(c, m, x0, y0, z0, x0, y1, z0, r, g, b, a);
        line(c, m, x1, y0, z0, x1, y1, z0, r, g, b, a);
        line(c, m, x1, y0, z1, x1, y1, z1, r, g, b, a);
        line(c, m, x0, y0, z1, x0, y1, z1, r, g, b, a);
    }

    private static void line(VertexConsumer c, Matrix4f m, float x0, float y0, float z0, float x1, float y1, float z1,
                             float r, float g, float b, float a) {
        c.addVertex(m, x0, y0, z0).setColor(r, g, b, a).setNormal(0, 1, 0);
        c.addVertex(m, x1, y1, z1).setColor(r, g, b, a).setNormal(0, 1, 0);
    }
}
