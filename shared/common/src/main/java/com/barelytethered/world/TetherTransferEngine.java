package com.barelytethered.world;

import com.barelytethered.BarelyTetheredMod;
import com.barelytethered.core.*;
import com.barelytethered.platform.PlatformBridge;
import com.barelytethered.platform.VersionBridge;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

import java.util.*;
import java.util.function.Predicate;

/**
 * Server-side tick engine for cross-block / cross-dimension Item, Fluid, Energy, Redstone, and Chunk-Loading.
 */
public final class TetherTransferEngine {
    private static long tickCounter = 0;

    private TetherTransferEngine() {}

    public static void onServerTick(MinecraftServer server) {
        if (server == null) {
            return;
        }
        tickCounter++;
        TetherWorldSavedData data = VersionBridge.get().getOrCreateSavedData(server);
        if (data.nodes().isEmpty()) {
            if (!data.forcedChunkKeys().isEmpty()) {
                reconcileChunkLoaders(server, data, Set.of());
            }
            return;
        }

        // 1. Reconcile chunk loaders every 20 ticks
        if (tickCounter % 20 == 0) {
            Set<String> desiredChunks = computeDesiredForcedChunks(data);
            reconcileChunkLoaders(server, data, desiredChunks);
        }

        if (tickCounter % 20 == 0) {
            TetherServerHandlers.removeOrphans(server, data);
        }

        // 2. Evaluate channel redstone every 2 ticks
        if (tickCounter % 2 == 0) {
            evaluateRedstoneChannels(server, data);
        }

        // 3. Group nodes by network
        Map<String, List<TetherNode>> byNetwork = new HashMap<>();
        for (TetherNode node : data.nodes().values()) {
            if (!node.isActive() || node.networkId().isEmpty()) {
                continue;
            }
            byNetwork.computeIfAbsent(node.networkId(), k -> new ArrayList<>()).add(node);
        }

        // 4. Process transfers per network
        for (List<TetherNode> netNodes : byNetwork.values()) {
            if (netNodes.size() < 2) {
                continue;
            }
            netNodes.sort(Comparator.comparingInt(TetherNode::priority).reversed());

            for (TetherNode src : netNodes) {
                boolean wantItems = src.itemMode().canExport();
                boolean wantFluids = src.fluidMode().canExport();
                boolean wantEnergy = src.energyMode().canExport();
                if (!wantItems && !wantFluids && !wantEnergy) {
                    continue;
                }
                ServerLevel srcLevel = VersionBridge.get().getServerLevel(server, src.dimension());
                if (srcLevel == null) {
                    continue;
                }
                BlockPos srcPos = new BlockPos(src.x(), src.y(), src.z());
                if (!srcLevel.isLoaded(srcPos)) {
                    continue;
                }
                if (!isRedstoneAllowed(srcLevel, srcPos, src, data)) {
                    continue;
                }

                for (TetherNode dst : netNodes) {
                    if (src == dst) {
                        continue;
                    }
                    if (!TetherLogic.canConnect(src, dst, BarelyTetheredMod.CONFIG)) {
                        continue;
                    }
                    int interval = TetherLogic.effectiveInterval(src, dst, BarelyTetheredMod.CONFIG);
                    if (tickCounter % interval != 0) {
                        continue;
                    }

                    ServerLevel dstLevel = VersionBridge.get().getServerLevel(server, dst.dimension());
                    if (dstLevel == null) {
                        continue;
                    }
                    BlockPos dstPos = new BlockPos(dst.x(), dst.y(), dst.z());
                    if (!dstLevel.isLoaded(dstPos)) {
                        continue;
                    }
                    if (!isRedstoneAllowed(dstLevel, dstPos, dst, data)) {
                        continue;
                    }

                    // a pulse counts for one longest interval, so that every pair gets its turn, but only one
                    if ((src.redstoneCondition() == RedstoneCondition.PULSE || dst.redstoneCondition() == RedstoneCondition.PULSE)
                            && !data.pulsedPairs().add(src.posKey() + ">" + dst.posKey())) {
                        continue;
                    }

                    if (wantItems && dst.itemMode().canImport()) {
                        int remaining = TetherLogic.effectiveItemRate(src, dst, BarelyTetheredMod.CONFIG);
                        Predicate<ItemStack> filter = stack -> {
                            String id = VersionBridge.get().getItemId(stack);
                            Set<String> tags = VersionBridge.get().getItemTags(stack);
                            return TetherLogic.matchesFilter(src, id, tags)
                                    && TetherLogic.matchesFilter(dst, id, tags);
                        };
                        for (TetherFace srcSide : TetherNode.SIDES) {
                            if (remaining <= 0) break;
                            if (!src.itemMode(srcSide).canExport()) continue;
                            for (TetherFace dstSide : TetherNode.SIDES) {
                                if (remaining <= 0) break;
                                if (!dst.itemMode(dstSide).canImport()) continue;
                                int moved = PlatformBridge.get().transferItems(
                                        srcLevel, srcPos, toDirection(srcSide),
                                        dstLevel, dstPos, toDirection(dstSide),
                                        remaining, filter);
                                remaining -= moved;
                            }
                        }
                    }

                    if (wantFluids && dst.fluidMode().canImport()) {
                        int remaining = TetherLogic.effectiveFluidRate(src, dst, BarelyTetheredMod.CONFIG);
                        Predicate<String> fluidFilter = fluidId -> {
                            Set<String> tags = fluidTags(fluidId);
                            return TetherLogic.matchesFilter(src, fluidId, tags)
                                    && TetherLogic.matchesFilter(dst, fluidId, tags);
                        };
                        for (TetherFace srcSide : TetherNode.SIDES) {
                            if (remaining <= 0) break;
                            if (!src.fluidMode(srcSide).canExport()) continue;
                            for (TetherFace dstSide : TetherNode.SIDES) {
                                if (remaining <= 0) break;
                                if (!dst.fluidMode(dstSide).canImport()) continue;
                                int moved = PlatformBridge.get().transferFluids(
                                        srcLevel, srcPos, toDirection(srcSide),
                                        dstLevel, dstPos, toDirection(dstSide),
                                        remaining, fluidFilter);
                                remaining -= moved;
                            }
                        }
                    }

                    if (wantEnergy && dst.energyMode().canImport()) {
                        int remaining = TetherLogic.effectiveEnergyRate(src, dst, BarelyTetheredMod.CONFIG);
                        for (TetherFace srcSide : TetherNode.SIDES) {
                            if (remaining <= 0) break;
                            if (!src.energyMode(srcSide).canExport()) continue;
                            for (TetherFace dstSide : TetherNode.SIDES) {
                                if (remaining <= 0) break;
                                if (!dst.energyMode(dstSide).canImport()) continue;
                                int moved = PlatformBridge.get().transferEnergy(
                                        srcLevel, srcPos, toDirection(srcSide),
                                        dstLevel, dstPos, toDirection(dstSide),
                                        remaining);
                                remaining -= moved;
                            }
                        }
                    }
                }
            }
        }
    }

    private static Set<String> computeDesiredForcedChunks(TetherWorldSavedData data) {
        Set<String> desired = new HashSet<>();
        Map<String, Integer> perPlayerCounts = new HashMap<>();
        int maxPerPlayer = BarelyTetheredMod.CONFIG.maxChunkLoadersPerPlayer();
        for (TetherNode node : data.nodes().values()) {
            if (!node.isActive() || !node.hasUpgrade(TetherUpgradeType.CHUNK_LOADER)) {
                continue;
            }
            String owner = node.ownerUuid();
            int count = perPlayerCounts.getOrDefault(owner, 0);
            if (count >= maxPerPlayer) {
                continue;
            }
            perPlayerCounts.put(owner, count + 1);
            int cx = node.x() >> 4;
            int cz = node.z() >> 4;
            desired.add(node.dimension() + "|" + cx + "," + cz);
        }
        return desired;
    }

    private static void reconcileChunkLoaders(MinecraftServer server, TetherWorldSavedData data, Set<String> desired) {
        Set<String> current = data.forcedChunkKeys();
        if (current.equals(desired)) {
            return;
        }
        for (String oldKey : new ArrayList<>(current)) {
            if (!desired.contains(oldKey)) {
                setChunkForcedByKey(server, oldKey, false);
                current.remove(oldKey);
            }
        }
        for (String newKey : desired) {
            if (!current.contains(newKey)) {
                setChunkForcedByKey(server, newKey, true);
                current.add(newKey);
            }
        }
        data.markDirty();
    }

    private static void setChunkForcedByKey(MinecraftServer server, String key, boolean forced) {
        int sep = key.indexOf('|');
        if (sep <= 0) {
            return;
        }
        String dim = key.substring(0, sep);
        String[] coords = key.substring(sep + 1).split(",");
        if (coords.length != 2) {
            return;
        }
        try {
            int cx = Integer.parseInt(coords[0]);
            int cz = Integer.parseInt(coords[1]);
            ServerLevel level = VersionBridge.get().getServerLevel(server, dim);
            if (level != null) {
                VersionBridge.get().setChunkForced(level, cx, cz, forced);
            }
        } catch (NumberFormatException ignored) {
        }
    }

    private static void evaluateRedstoneChannels(MinecraftServer server, TetherWorldSavedData data) {
        Map<String, Integer> nextSignals = new HashMap<>();
        data.pendingPulses().values().removeIf(until -> until < tickCounter);
        if (data.pendingPulses().isEmpty()) {
            data.pulsedPairs().clear();
        }
        for (TetherNode node : data.nodes().values()) {
            if (!node.isActive()) {
                continue;
            }
            ServerLevel level = VersionBridge.get().getServerLevel(server, node.dimension());
            if (level == null) {
                continue;
            }
            BlockPos pos = new BlockPos(node.x(), node.y(), node.z());
            if (!level.isLoaded(pos)) {
                continue;
            }
            int localSig = neighborSignal(level, pos);
            boolean highNow = localSig > 0;
            Boolean before = data.prevLocalSignals().put(node.posKey(), highNow);
            boolean wasHigh = before == null || before; // the first look after a start is not a pulse
            if (highNow && !wasHigh && node.redstoneCondition() == RedstoneCondition.PULSE) {
                int longest = Math.max(BarelyTetheredMod.CONFIG.transferIntervalTicks(), BarelyTetheredMod.CONFIG.speedUpgradeIntervalTicks());
                data.pendingPulses().put(node.posKey(), tickCounter + longest - 1);
                data.pulsedPairs().removeIf(pair -> pair.startsWith(node.posKey() + ">") || pair.endsWith(">" + node.posKey()));
            }

            if (node.redstoneMode().canImport() && !node.networkId().isEmpty()) {
                String key = node.networkId() + ":" + node.redstoneChannel();
                nextSignals.merge(key, localSig, Math::max);
            }
        }
        data.redstoneSignals().clear();
        data.redstoneSignals().putAll(nextSignals);
    }

    /** Like getBestNeighborSignal, without loading the chunk next door: a solid block asks its own neighbors too. */
    private static int neighborSignal(ServerLevel level, BlockPos pos) {
        int best = 0;
        for (Direction side : Direction.values()) {
            BlockPos next = pos.relative(side);
            if (best < 15 && level.isLoaded(next)) {
                boolean whole = true;
                for (Direction around : Direction.values()) whole &= level.isLoaded(next.relative(around));
                best = Math.max(best, whole ? level.getSignal(next, side) : level.getBlockState(next).getSignal(level, next, side));
            }
        }
        return best;
    }

    private static final Map<String, Fluid> FLUIDS = new HashMap<>();

    private static Set<String> fluidTags(String fluidId) {
        Fluid fluid = FLUIDS.computeIfAbsent(fluidId, id -> BuiltInRegistries.FLUID.stream()
                .filter(f -> VersionBridge.get().getFluidId(f).equals(id)).findFirst().orElse(Fluids.EMPTY));
        return VersionBridge.get().getFluidTags(fluid);
    }

    private static boolean isRedstoneAllowed(ServerLevel level, BlockPos pos, TetherNode node,
                                             TetherWorldSavedData data) {
        if (node.redstoneCondition() == RedstoneCondition.ALWAYS) {
            return true;
        }
        int localSig = neighborSignal(level, pos);
        String key = node.networkId() + ":" + node.redstoneChannel();
        int netSig = data.redstoneSignals().getOrDefault(key, 0);
        boolean rising = data.pendingPulses().getOrDefault(node.posKey(), 0L) >= tickCounter;
        return TetherLogic.shouldOperateRedstone(node.redstoneCondition(), localSig, netSig, rising);
    }

    public static Direction toDirection(TetherFace face) {
        return switch (face) {
            case ALL -> null;
            case DOWN -> Direction.DOWN;
            case UP -> Direction.UP;
            case NORTH -> Direction.NORTH;
            case SOUTH -> Direction.SOUTH;
            case WEST -> Direction.WEST;
            case EAST -> Direction.EAST;
        };
    }
}
