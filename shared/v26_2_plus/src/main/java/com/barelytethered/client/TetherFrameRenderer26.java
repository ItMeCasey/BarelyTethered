package com.barelytethered.client;

import com.barelytethered.BarelyTetheredMod;
import com.barelytethered.core.TetherNetwork;
import com.barelytethered.core.TetherNode;
import com.barelytethered.platform.VersionBridge;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Renders glowing wireframe frame overlays on tethered blocks in MC 26.2 - 26.4 via Gizmos.
 */
public final class TetherFrameRenderer26 {
    private TetherFrameRenderer26() {}

    public static void render(PoseStack poseStack) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        String dim = VersionBridge.get().getDimensionId(mc.level);
        List<TetherNode> nodes = ClientTetherCache.getNodesInDimension(dim);
        if (nodes.isEmpty()) return;

        Vec3 camPos = mc.gameRenderer.mainCamera().position();
        int alpha = Math.max(32, Math.min(255, (int) (BarelyTetheredMod.CONFIG.frameGlowAlpha() * 255.0f)));

        for (TetherNode node : nodes) {
            double dx = node.x() + 0.5 - camPos.x;
            double dy = node.y() + 0.5 - camPos.y;
            double dz = node.z() + 0.5 - camPos.z;
            if (dx * dx + dy * dy + dz * dz > 96.0 * 96.0) continue;

            int rgb = 0x38BDF8;
            TetherNetwork net = ClientTetherCache.getNetwork(node.networkId());
            if (net != null) rgb = net.colorRgb();
            if (!node.isActive()) rgb = 0x64748B;

            int argb = (alpha << 24) | (rgb & 0xFFFFFF);
            AABB box = new AABB(
                    node.x() - 0.004, node.y() - 0.004, node.z() - 0.004,
                    node.x() + 1.004, node.y() + 1.004, node.z() + 1.004
            );
            Gizmos.cuboid(box, GizmoStyle.stroke(argb, 2.0f));
        }
    }
}
