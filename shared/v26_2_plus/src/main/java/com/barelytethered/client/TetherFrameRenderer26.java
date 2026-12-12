package com.barelytethered.client;

import com.barelytethered.BarelyTetheredMod;
import com.barelytethered.core.TetherNetwork;
import com.barelytethered.core.TetherNode;
import com.barelytethered.platform.VersionBridge;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Matrix4f;

import java.util.List;

/**
 * Renders the textured Tether Frame overlay on all 6 faces of each tethered block's bounding box (MC 26.2 - 26.4)
 * via Minecraft's native SubmitNodeCollector.submitCustomGeometry pipeline.
 */
public final class TetherFrameRenderer26 {
    private static final Identifier OVERLAY_TEX =
            Identifier.fromNamespaceAndPath(BarelyTetheredMod.MOD_ID, "textures/block/tether_frame_overlay.png");
    private static final int FULL_BRIGHT = 0x00D000D0;

    private TetherFrameRenderer26() {}

    public static void render(PoseStack poseStack) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        String dim = VersionBridge.get().getDimensionId(mc.level);
        List<TetherNode> nodes = ClientTetherCache.getNodesInDimension(dim);
        if (nodes.isEmpty()) return;

        Vec3 camPos = mc.gameRenderer.mainCamera().position();
        int a = Math.max(60, Math.min(200, (int) (BarelyTetheredMod.CONFIG.frameGlowAlpha() * 255.0f)));
        for (TetherNode node : nodes) {
            if (distSq(node, camPos) > 96.0 * 96.0) continue;
            int rgb = colorFor(node);
            BlockPos bp = new BlockPos(node.x(), node.y(), node.z());
            VoxelShape shape = mc.level.getBlockState(bp).getShape(mc.level, bp);
            AABB b = (shape.isEmpty() ? new AABB(0, 0, 0, 1, 1, 1) : shape.bounds()).move(bp).inflate(0.004);
            Gizmos.cuboid(b, GizmoStyle.stroke((a << 24) | rgb, 2.5f));
        }
    }

    public static void submit(PoseStack poseStack, SubmitNodeCollector collector) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || poseStack == null || collector == null) return;
        String dim = VersionBridge.get().getDimensionId(mc.level);
        List<TetherNode> nodes = ClientTetherCache.getNodesInDimension(dim);
        if (nodes.isEmpty()) return;

        Vec3 camPos = mc.gameRenderer.mainCamera().position();
        float alpha = BarelyTetheredMod.CONFIG.frameGlowAlpha();
        RenderType rt = RenderTypes.entityTranslucent(OVERLAY_TEX, false);

        poseStack.pushPose();
        poseStack.translate(-camPos.x, -camPos.y, -camPos.z);

        collector.submitCustomGeometry(poseStack, rt, (pose, vc) -> {
            Matrix4f mat = pose.pose();
            for (TetherNode node : nodes) {
                if (distSq(node, camPos) > 96.0 * 96.0) continue;
                int rgb = colorFor(node);
                float r = ((rgb >> 16) & 0xFF) / 255.0f;
                float g = ((rgb >> 8) & 0xFF) / 255.0f;
                float b = (rgb & 0xFF) / 255.0f;

                BlockPos bp = new BlockPos(node.x(), node.y(), node.z());
                VoxelShape shape = mc.level.getBlockState(bp).getShape(mc.level, bp);
                AABB box = (shape.isEmpty() ? new AABB(0, 0, 0, 1, 1, 1) : shape.bounds()).move(bp).inflate(0.004);
                emitTexturedCube(vc, mat, (float) box.minX, (float) box.minY, (float) box.minZ,
                        (float) box.maxX, (float) box.maxY, (float) box.maxZ, r, g, b, alpha);
            }
        });

        poseStack.popPose();
    }

    private static double distSq(TetherNode node, Vec3 camPos) {
        double dx = node.x() + 0.5 - camPos.x;
        double dy = node.y() + 0.5 - camPos.y;
        double dz = node.z() + 0.5 - camPos.z;
        return dx * dx + dy * dy + dz * dz;
    }

    private static int colorFor(TetherNode node) {
        if (!node.isActive()) return 0x64748B;
        TetherNetwork net = ClientTetherCache.getNetwork(node.networkId());
        return net != null ? net.colorRgb() : 0x38BDF8;
    }

    private static void emitTexturedCube(VertexConsumer vc, Matrix4f m,
                                         float x0, float y0, float z0, float x1, float y1, float z1,
                                         float r, float g, float b, float a) {
        quad(vc, m, x0, y0, z1, x0, y0, z0, x1, y0, z0, x1, y0, z1, 0, -1, 0, r, g, b, a);
        quad(vc, m, x0, y1, z0, x0, y1, z1, x1, y1, z1, x1, y1, z0, 0, 1, 0, r, g, b, a);
        quad(vc, m, x1, y1, z0, x1, y0, z0, x0, y0, z0, x0, y1, z0, 0, 0, -1, r, g, b, a);
        quad(vc, m, x0, y1, z1, x0, y0, z1, x1, y0, z1, x1, y1, z1, 0, 0, 1, r, g, b, a);
        quad(vc, m, x0, y1, z0, x0, y0, z0, x0, y0, z1, x0, y1, z1, -1, 0, 0, r, g, b, a);
        quad(vc, m, x1, y1, z1, x1, y0, z1, x1, y0, z0, x1, y1, z0, 1, 0, 0, r, g, b, a);
    }

    private static void quad(VertexConsumer vc, Matrix4f m,
                             float x0, float y0, float z0,
                             float x1, float y1, float z1,
                             float x2, float y2, float z2,
                             float x3, float y3, float z3,
                             float nx, float ny, float nz,
                             float r, float g, float b, float a) {
        vc.addVertex(m, x0, y0, z0).setColor(r, g, b, a).setUv(0, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(FULL_BRIGHT).setNormal(nx, ny, nz);
        vc.addVertex(m, x1, y1, z1).setColor(r, g, b, a).setUv(0, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(FULL_BRIGHT).setNormal(nx, ny, nz);
        vc.addVertex(m, x2, y2, z2).setColor(r, g, b, a).setUv(1, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(FULL_BRIGHT).setNormal(nx, ny, nz);
        vc.addVertex(m, x3, y3, z3).setColor(r, g, b, a).setUv(1, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(FULL_BRIGHT).setNormal(nx, ny, nz);
    }
}
