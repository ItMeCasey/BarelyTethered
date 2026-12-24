package com.barelytethered.world;

import com.barelytethered.BarelyTetheredMod;
import com.barelytethered.core.*;
import com.barelytethered.network.TetherSyncPayload;
import com.google.gson.*;
import net.minecraft.core.BlockPos;

import java.util.*;

/**
 * Version-independent world state for all Tether Networks, Tether Nodes, active chunk loaders, and redstone channels.
 * Persisted via each MC version's SavedData wrapper using JSON serialization.
 */
public final class TetherWorldSavedData {
    private static final Gson GSON = new GsonBuilder().create();
    private static final int[] DEFAULT_PALETTE = {
            0x38BDF8, 0x34D399, 0xFBBF24, 0xF472B6, 0xA78BFA, 0xFB7185, 0x2DD4BF, 0x60A5FA
    };

    private final Map<String, TetherNetwork> networks = new LinkedHashMap<>();
    private final Map<String, TetherNode> nodes = new LinkedHashMap<>();
    private final Map<String, Integer> redstoneSignals = new HashMap<>();
    private final Map<String, Boolean> prevLocalSignals = new HashMap<>();
    private final Set<String> forcedChunkKeys = new HashSet<>();
    private final Map<String, Long> pendingPulses = new HashMap<>();
    private final Set<String> pulsedPairs = new HashSet<>();
    private Runnable dirtyCallback = () -> {};

    public void setDirtyCallback(Runnable dirtyCallback) {
        this.dirtyCallback = dirtyCallback != null ? dirtyCallback : () -> {};
    }

    public void markDirty() {
        dirtyCallback.run();
    }

    public Map<String, TetherNetwork> networks() {
        return networks;
    }

    public Map<String, TetherNode> nodes() {
        return nodes;
    }

    public Map<String, Integer> redstoneSignals() {
        return redstoneSignals;
    }

    public Map<String, Boolean> prevLocalSignals() {
        return prevLocalSignals;
    }

    public Set<String> forcedChunkKeys() {
        return forcedChunkKeys;
    }

    /** Tethers in Pulse mode that saw a new signal, and the last tick it counts for. */
    public Map<String, Long> pendingPulses() {
        return pendingPulses;
    }

    /** The pairs that have run for a pulse that still counts. */
    public Set<String> pulsedPairs() {
        return pulsedPairs;
    }

    public static String posKey(String dimension, BlockPos pos) {
        return dimension + "|" + pos.getX() + "," + pos.getY() + "," + pos.getZ();
    }

    public TetherNode getNode(String dimension, BlockPos pos) {
        return nodes.get(posKey(dimension, pos));
    }

    public void putNode(TetherNode node) {
        nodes.put(node.posKey(), node);
        markDirty();
    }

    public TetherNode removeNode(String dimension, BlockPos pos) {
        TetherNode removed = nodes.remove(posKey(dimension, pos));
        if (removed != null) {
            prevLocalSignals.remove(removed.posKey());
            pendingPulses.remove(removed.posKey());
            markDirty();
        }
        return removed;
    }

    public TetherNetwork getOrCreateDefaultNetwork(String ownerUuid, String ownerName) {
        for (TetherNetwork net : networks.values()) {
            if (net.ownerUuid().equals(ownerUuid)) {
                return net;
            }
        }
        return createNetwork(ownerName + "'s Network", ownerUuid, ownerName, NetworkVisibility.PRIVATE);
    }

    public TetherNetwork createNetwork(String name, String ownerUuid, String ownerName, NetworkVisibility visibility) {
        long owned = networks.values().stream().filter(n -> n.ownerUuid().equals(ownerUuid)).count();
        if (owned >= BarelyTetheredMod.CONFIG.maxNetworksPerPlayer()) {
            return null;
        }
        String id = UUID.randomUUID().toString().substring(0, 8);
        int color = DEFAULT_PALETTE[networks.size() % DEFAULT_PALETTE.length];
        TetherNetwork net = new TetherNetwork(id, name, ownerUuid, ownerName, visibility, color);
        networks.put(id, net);
        markDirty();
        return net;
    }

    public TetherSyncPayload toSyncPayload() {
        return new TetherSyncPayload(
                new ArrayList<>(networks.values()),
                new ArrayList<>(nodes.values()),
                new HashMap<>(redstoneSignals)
        );
    }

    /** The JSON in pieces: Minecraft cannot save one text of more than 65,535 bytes and would save nothing at all. */
    public List<String> serializeParts() {
        String json = serializeJson();
        List<String> parts = new ArrayList<>();
        for (int i = 0; i < json.length(); i += 16_000) {
            parts.add(json.substring(i, Math.min(json.length(), i + 16_000)));
        }
        return parts;
    }

    public String serializeJson() {
        JsonObject root = new JsonObject();
        JsonArray netArr = new JsonArray();
        for (TetherNetwork net : networks.values()) {
            JsonObject o = new JsonObject();
            o.addProperty("id", net.id());
            o.addProperty("name", net.name());
            o.addProperty("ownerUuid", net.ownerUuid());
            o.addProperty("ownerName", net.ownerName());
            o.addProperty("visibility", net.visibility().id());
            o.addProperty("colorRgb", net.colorRgb());
            JsonArray members = new JsonArray();
            for (String m : net.teamMembers()) {
                members.add(m);
            }
            o.add("teamMembers", members);
            netArr.add(o);
        }
        root.add("networks", netArr);

        JsonArray nodeArr = new JsonArray();
        for (TetherNode node : nodes.values()) {
            JsonObject o = new JsonObject();
            o.addProperty("dimension", node.dimension());
            o.addProperty("x", node.x());
            o.addProperty("y", node.y());
            o.addProperty("z", node.z());
            o.addProperty("networkId", node.networkId());
            o.addProperty("ownerUuid", node.ownerUuid());
            o.addProperty("face", node.face().id());
            o.addProperty("itemMode", node.itemMode().id());
            o.addProperty("fluidMode", node.fluidMode().id());
            o.addProperty("energyMode", node.energyMode().id());
            o.addProperty("redstoneMode", node.redstoneMode().id());
            JsonArray smArr = new JsonArray();
            TetherMode[][] sm = node.copySideModes();
            for (int s = 0; s < 6; s++) {
                JsonArray row = new JsonArray();
                for (int c = 0; c < 4; c++) {
                    row.add(sm[s][c].id());
                }
                smArr.add(row);
            }
            o.add("sideModes", smArr);
            o.addProperty("redstoneCondition", node.redstoneCondition().id());
            o.addProperty("redstoneChannel", node.redstoneChannel());
            o.addProperty("priority", node.priority());
            o.addProperty("active", node.isActive());

            JsonArray upgs = new JsonArray();
            for (TetherUpgradeType u : node.upgrades()) {
                upgs.add(u.itemId());
            }
            o.add("upgrades", upgs);

            JsonObject f = new JsonObject();
            f.addProperty("whitelist", node.filter().isWhitelist());
            f.addProperty("matchNbt", node.filter().isMatchNbt());
            JsonArray entries = new JsonArray();
            for (String e : node.filter().entries()) {
                entries.add(e);
            }
            f.add("entries", entries);
            o.add("filter", f);

            nodeArr.add(o);
        }
        root.add("nodes", nodeArr);

        JsonArray forced = new JsonArray();
        forcedChunkKeys.forEach(forced::add);
        root.add("forcedChunks", forced);
        return GSON.toJson(root);
    }

    /** False when the text as a whole could not be read. */
    public boolean deserializeJson(String json) {
        networks.clear();
        nodes.clear();
        forcedChunkKeys.clear();
        if (json == null || json.isBlank()) {
            return true;
        }
        try {
            JsonObject root = JsonParser.parseString(json).getAsJsonObject();
            if (root.has("networks")) {
                for (JsonElement el : root.getAsJsonArray("networks")) {
                    try {
                    JsonObject o = el.getAsJsonObject();
                    TetherNetwork net = new TetherNetwork(
                            o.get("id").getAsString(),
                            o.get("name").getAsString(),
                            o.get("ownerUuid").getAsString(),
                            o.has("ownerName") ? o.get("ownerName").getAsString() : "Player",
                            NetworkVisibility.fromId(o.get("visibility").getAsString()),
                            o.has("colorRgb") ? o.get("colorRgb").getAsInt() : 0x38BDF8
                    );
                    if (o.has("teamMembers")) {
                        for (JsonElement m : o.getAsJsonArray("teamMembers")) {
                            net.addTeamMember(m.getAsString());
                        }
                    }
                    networks.put(net.id(), net);
                    } catch (RuntimeException ex) {
                        BarelyTetheredMod.LOGGER.error("Skipped a network that could not be read: {}", el, ex);
                    }
                }
            }
            if (root.has("forcedChunks")) {
                for (JsonElement el : root.getAsJsonArray("forcedChunks")) {
                    forcedChunkKeys.add(el.getAsString());
                }
            }
            if (root.has("nodes")) {
                for (JsonElement el : root.getAsJsonArray("nodes")) {
                    try {
                    JsonObject o = el.getAsJsonObject();
                    TetherNode node = new TetherNode(
                            o.get("dimension").getAsString(),
                            o.get("x").getAsInt(),
                            o.get("y").getAsInt(),
                            o.get("z").getAsInt(),
                            o.get("networkId").getAsString(),
                            o.has("ownerUuid") ? o.get("ownerUuid").getAsString() : ""
                    );
                    node.setFace(TetherFace.fromId(o.get("face").getAsString()));
                    node.setItemMode(TetherMode.fromId(o.get("itemMode").getAsString()));
                    node.setFluidMode(TetherMode.fromId(o.get("fluidMode").getAsString()));
                    node.setEnergyMode(TetherMode.fromId(o.get("energyMode").getAsString()));
                    node.setRedstoneMode(TetherMode.fromId(o.get("redstoneMode").getAsString()));
                    if (o.has("sideModes")) {
                        JsonArray smArr = o.getAsJsonArray("sideModes");
                        TetherMode[][] sm = new TetherMode[6][4];
                        for (int s = 0; s < Math.min(6, smArr.size()); s++) {
                            JsonArray row = smArr.get(s).getAsJsonArray();
                            for (int c = 0; c < Math.min(4, row.size()); c++) {
                                sm[s][c] = TetherMode.fromId(row.get(c).getAsString());
                            }
                        }
                        node.setSideModes(sm);
                    }
                    node.setRedstoneCondition(RedstoneCondition.fromId(o.get("redstoneCondition").getAsString()));
                    node.setRedstoneChannel(o.get("redstoneChannel").getAsInt());
                    node.setPriority(o.get("priority").getAsInt());
                    node.setActive(o.get("active").getAsBoolean());
                    if (o.has("upgrades")) {
                        for (JsonElement u : o.getAsJsonArray("upgrades")) {
                            TetherUpgradeType t = TetherUpgradeType.fromId(u.getAsString());
                            if (t != null) {
                                node.addUpgrade(t);
                            }
                        }
                    }
                    if (o.has("filter")) {
                        JsonObject f = o.getAsJsonObject("filter");
                        List<String> entries = new ArrayList<>();
                        if (f.has("entries")) {
                            for (JsonElement fe : f.getAsJsonArray("entries")) {
                                entries.add(fe.getAsString());
                            }
                        }
                        node.setFilter(new TetherFilterConfig(
                                !f.has("whitelist") || f.get("whitelist").getAsBoolean(),
                                f.has("matchNbt") && f.get("matchNbt").getAsBoolean(),
                                entries
                        ));
                    }
                    nodes.put(node.posKey(), node);
                    } catch (RuntimeException ex) {
                        BarelyTetheredMod.LOGGER.error("Skipped a tether that could not be read: {}", el, ex);
                    }
                }
            }
            return true;
        } catch (Exception ex) {
            BarelyTetheredMod.LOGGER.error("Failed to parse TetherWorldSavedData JSON", ex);
            return false;
        }
    }
}
