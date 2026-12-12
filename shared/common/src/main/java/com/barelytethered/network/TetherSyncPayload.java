package com.barelytethered.network;

import com.barelytethered.core.*;
import net.minecraft.network.FriendlyByteBuf;

import java.util.*;

/**
 * Server-to-client full/incremental sync of tether networks, nodes, and redstone channel signals.
 */
public record TetherSyncPayload(
        List<TetherNetwork> networks,
        List<TetherNode> nodes,
        Map<String, Integer> redstoneSignals
) {
    public void write(FriendlyByteBuf buf) {
        buf.writeVarInt(networks.size());
        for (TetherNetwork net : networks) {
            buf.writeUtf(net.id());
            buf.writeUtf(net.name());
            buf.writeUtf(net.ownerUuid());
            buf.writeUtf(net.ownerName());
            buf.writeVarInt(net.visibility().ordinal());
            buf.writeInt(net.colorRgb());
            buf.writeVarInt(net.teamMembers().size());
            for (String m : net.teamMembers()) {
                buf.writeUtf(m);
            }
        }
        buf.writeVarInt(nodes.size());
        for (TetherNode node : nodes) {
            buf.writeUtf(node.dimension());
            buf.writeInt(node.x());
            buf.writeInt(node.y());
            buf.writeInt(node.z());
            buf.writeUtf(node.networkId());
            buf.writeUtf(node.ownerUuid());
            buf.writeVarInt(node.face().ordinal());
            buf.writeVarInt(node.itemMode().ordinal());
            buf.writeVarInt(node.fluidMode().ordinal());
            buf.writeVarInt(node.energyMode().ordinal());
            buf.writeVarInt(node.redstoneMode().ordinal());
            TetherMode[][] sm = node.copySideModes();
            for (int s = 0; s < 6; s++) {
                for (int c = 0; c < 4; c++) {
                    buf.writeVarInt(sm[s][c].ordinal());
                }
            }
            buf.writeVarInt(node.redstoneCondition().ordinal());
            buf.writeVarInt(node.redstoneChannel());
            buf.writeVarInt(node.priority());
            buf.writeBoolean(node.isActive());
            buf.writeVarInt(node.upgrades().size());
            for (TetherUpgradeType upg : node.upgrades()) {
                buf.writeVarInt(upg.ordinal());
            }
            buf.writeBoolean(node.filter().isWhitelist());
            buf.writeBoolean(node.filter().isMatchNbt());
            buf.writeVarInt(node.filter().entries().size());
            for (String e : node.filter().entries()) {
                buf.writeUtf(e);
            }
        }
        buf.writeVarInt(redstoneSignals.size());
        for (Map.Entry<String, Integer> e : redstoneSignals.entrySet()) {
            buf.writeUtf(e.getKey());
            buf.writeVarInt(e.getValue());
        }
    }

    public static TetherSyncPayload read(FriendlyByteBuf buf) {
        int netCount = buf.readVarInt();
        List<TetherNetwork> networks = new ArrayList<>(netCount);
        for (int i = 0; i < netCount; i++) {
            String id = buf.readUtf();
            String name = buf.readUtf();
            String ownerUuid = buf.readUtf();
            String ownerName = buf.readUtf();
            NetworkVisibility vis = NetworkVisibility.values()[Math.max(0, Math.min(NetworkVisibility.values().length - 1, buf.readVarInt()))];
            int color = buf.readInt();
            TetherNetwork net = new TetherNetwork(id, name, ownerUuid, ownerName, vis, color);
            int tmCount = buf.readVarInt();
            for (int t = 0; t < tmCount; t++) {
                net.addTeamMember(buf.readUtf());
            }
            networks.add(net);
        }

        int nodeCount = buf.readVarInt();
        List<TetherNode> nodes = new ArrayList<>(nodeCount);
        for (int i = 0; i < nodeCount; i++) {
            String dim = buf.readUtf();
            int x = buf.readInt();
            int y = buf.readInt();
            int z = buf.readInt();
            String netId = buf.readUtf();
            String ownerUuid = buf.readUtf();
            TetherNode node = new TetherNode(dim, x, y, z, netId, ownerUuid);
            node.setFace(TetherFace.values()[Math.max(0, Math.min(TetherFace.values().length - 1, buf.readVarInt()))]);
            node.setItemMode(TetherMode.values()[Math.max(0, Math.min(TetherMode.values().length - 1, buf.readVarInt()))]);
            node.setFluidMode(TetherMode.values()[Math.max(0, Math.min(TetherMode.values().length - 1, buf.readVarInt()))]);
            node.setEnergyMode(TetherMode.values()[Math.max(0, Math.min(TetherMode.values().length - 1, buf.readVarInt()))]);
            node.setRedstoneMode(TetherMode.values()[Math.max(0, Math.min(TetherMode.values().length - 1, buf.readVarInt()))]);
            TetherMode[][] sm = new TetherMode[6][4];
            TetherMode[] modes = TetherMode.values();
            for (int s = 0; s < 6; s++) {
                for (int c = 0; c < 4; c++) {
                    int ord = buf.readVarInt();
                    sm[s][c] = modes[Math.max(0, Math.min(modes.length - 1, ord))];
                }
            }
            node.setSideModes(sm);
            node.setRedstoneCondition(RedstoneCondition.values()[Math.max(0, Math.min(RedstoneCondition.values().length - 1, buf.readVarInt()))]);
            node.setRedstoneChannel(buf.readVarInt());
            node.setPriority(buf.readVarInt());
            node.setActive(buf.readBoolean());
            int upgCount = buf.readVarInt();
            for (int u = 0; u < upgCount; u++) {
                int ord = buf.readVarInt();
                if (ord >= 0 && ord < TetherUpgradeType.values().length) {
                    node.addUpgrade(TetherUpgradeType.values()[ord]);
                }
            }
            boolean wl = buf.readBoolean();
            boolean nbt = buf.readBoolean();
            int fCount = buf.readVarInt();
            List<String> entries = new ArrayList<>(fCount);
            for (int f = 0; f < fCount; f++) {
                entries.add(buf.readUtf());
            }
            node.setFilter(new TetherFilterConfig(wl, nbt, entries));
            nodes.add(node);
        }

        int rsCount = buf.readVarInt();
        Map<String, Integer> rs = new HashMap<>(rsCount);
        for (int i = 0; i < rsCount; i++) {
            rs.put(buf.readUtf(), buf.readVarInt());
        }
        return new TetherSyncPayload(networks, nodes, rs);
    }
}
