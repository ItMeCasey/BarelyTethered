package com.barelytethered.client;

import com.barelytethered.core.TetherNetwork;
import com.barelytethered.core.TetherNode;
import com.barelytethered.network.TetherSyncPayload;
import net.minecraft.core.BlockPos;

import java.util.*;

/**
 * Client-side cache of synced Tether Networks, Tether Nodes, and Redstone Channel states.
 */
public final class ClientTetherCache {
    private static final Map<String, TetherNetwork> NETWORKS = new LinkedHashMap<>();
    private static final Map<String, TetherNode> NODES = new LinkedHashMap<>();
    private static final Map<String, List<TetherNode>> BY_DIMENSION = new HashMap<>();
    private static final Map<String, Integer> REDSTONE_SIGNALS = new HashMap<>();
    private static Runnable onSyncListener;

    private ClientTetherCache() {}

    public static void setOnSyncListener(Runnable listener) {
        onSyncListener = listener;
    }

    public static synchronized void applySync(TetherSyncPayload payload) {
        NETWORKS.clear();
        NODES.clear();
        BY_DIMENSION.clear();
        REDSTONE_SIGNALS.clear();

        for (TetherNetwork net : payload.networks()) {
            NETWORKS.put(net.id(), net);
        }
        for (TetherNode node : payload.nodes()) {
            NODES.put(node.posKey(), node);
            BY_DIMENSION.computeIfAbsent(node.dimension(), k -> new ArrayList<>()).add(node);
        }
        REDSTONE_SIGNALS.putAll(payload.redstoneSignals());
        Runnable listener = onSyncListener;
        if (listener != null) {
            listener.run();
        }
    }

    public static synchronized void clear() {
        NETWORKS.clear();
        NODES.clear();
        BY_DIMENSION.clear();
        REDSTONE_SIGNALS.clear();
    }

    public static synchronized TetherNode getNode(String dimension, BlockPos pos) {
        return NODES.get(dimension + "|" + pos.getX() + "," + pos.getY() + "," + pos.getZ());
    }

    public static synchronized List<TetherNode> getNodesInDimension(String dimension) {
        List<TetherNode> list = BY_DIMENSION.get(dimension);
        return list == null ? List.of() : List.copyOf(list);
    }

    public static synchronized TetherNetwork getNetwork(String networkId) {
        return NETWORKS.get(networkId);
    }

    public static synchronized List<TetherNetwork> getAllNetworks() {
        return new ArrayList<>(NETWORKS.values());
    }

    public static synchronized int getNodeCountForNetwork(String networkId) {
        int count = 0;
        for (TetherNode node : NODES.values()) {
            if (node.networkId().equals(networkId)) {
                count++;
            }
        }
        return count;
    }

    public static synchronized int getRedstoneSignal(String networkId, int channel) {
        return REDSTONE_SIGNALS.getOrDefault(networkId + ":" + channel, 0);
    }
}
