package com.barelytethered.core;

import java.util.Set;

/**
 * Pure-Java business logic for tether connectivity, throughput, filtering, redstone gating, and access control.
 */
public final class TetherLogic {
    private TetherLogic() {}

    public static boolean canConnect(TetherNode source, TetherNode target, BarelyTetheredConfigValues config) {
        if (source == null || target == null || config == null) {
            return false;
        }
        if (!source.isActive() || !target.isActive()) {
            return false;
        }
        if (source.networkId().isEmpty() || !source.networkId().equals(target.networkId())) {
            return false;
        }
        if (source.posKey().equals(target.posKey())) {
            return false;
        }
        boolean sameDim = source.dimension().equals(target.dimension());
        if (!sameDim) {
            if (!config.allowCrossDimensionWithUpgrade()) {
                return false;
            }
            return source.hasUpgrade(TetherUpgradeType.DIMENSIONAL) || target.hasUpgrade(TetherUpgradeType.DIMENSIONAL);
        }
        int maxRange = config.maxRangeSameDimension();
        if (maxRange < 0 || source.hasUpgrade(TetherUpgradeType.DIMENSIONAL) || target.hasUpgrade(TetherUpgradeType.DIMENSIONAL)) {
            return true;
        }
        long dx = (long) source.x() - target.x();
        long dy = (long) source.y() - target.y();
        long dz = (long) source.z() - target.z();
        double distSq = (double) dx * dx + (double) dy * dy + (double) dz * dz;
        return distSq <= (double) maxRange * maxRange;
    }

    public static int effectiveInterval(TetherNode a, TetherNode b, BarelyTetheredConfigValues config) {
        boolean fast = (a != null && a.hasUpgrade(TetherUpgradeType.SPEED))
                || (b != null && b.hasUpgrade(TetherUpgradeType.SPEED));
        return fast ? config.speedUpgradeIntervalTicks() : config.transferIntervalTicks();
    }

    public static int effectiveItemRate(TetherNode a, TetherNode b, BarelyTetheredConfigValues config) {
        boolean fast = (a != null && a.hasUpgrade(TetherUpgradeType.SPEED))
                || (b != null && b.hasUpgrade(TetherUpgradeType.SPEED));
        return fast ? config.baseItemsPerOperation() * config.speedUpgradeItemsMultiplier() : config.baseItemsPerOperation();
    }

    public static int effectiveFluidRate(TetherNode a, TetherNode b, BarelyTetheredConfigValues config) {
        boolean fast = (a != null && a.hasUpgrade(TetherUpgradeType.SPEED))
                || (b != null && b.hasUpgrade(TetherUpgradeType.SPEED));
        return fast ? config.baseFluidMbPerOperation() * config.speedUpgradeFluidMultiplier() : config.baseFluidMbPerOperation();
    }

    public static int effectiveEnergyRate(TetherNode a, TetherNode b, BarelyTetheredConfigValues config) {
        boolean fast = (a != null && a.hasUpgrade(TetherUpgradeType.SPEED))
                || (b != null && b.hasUpgrade(TetherUpgradeType.SPEED));
        return fast ? config.baseEnergyFePerOperation() * config.speedUpgradeEnergyMultiplier() : config.baseEnergyFePerOperation();
    }

    public static boolean matchesFilter(TetherNode node, String resourceId, Set<String> tagIds) {
        if (node == null || !node.hasUpgrade(TetherUpgradeType.FILTER)) {
            return true;
        }
        TetherFilterConfig filter = node.filter();
        if (filter.entries().isEmpty()) {
            return filter.isWhitelist() ? false : true;
        }
        boolean matched = false;
        for (String entry : filter.entries()) {
            if (entry.startsWith("#")) {
                String tag = entry.substring(1);
                if (tagIds != null && tagIds.contains(tag)) {
                    matched = true;
                    break;
                }
            } else if (entry.equalsIgnoreCase(resourceId)) {
                matched = true;
                break;
            }
        }
        return filter.isWhitelist() == matched;
    }

    public static boolean shouldOperateRedstone(RedstoneCondition condition, int localSignal, int networkSignal, boolean risingEdge) {
        int effectiveSignal = Math.max(localSignal, networkSignal);
        return switch (condition) {
            case ALWAYS -> true;
            case HIGH -> effectiveSignal > 0;
            case LOW -> effectiveSignal == 0;
            case PULSE -> risingEdge;
        };
    }

    public static boolean canAccess(TetherNetwork network, String playerUuid) {
        if (network == null) {
            return false;
        }
        if (network.visibility() == NetworkVisibility.PUBLIC) {
            return true;
        }
        if (playerUuid == null || playerUuid.isEmpty()) {
            return false;
        }
        if (network.ownerUuid().equals(playerUuid)) {
            return true;
        }
        return network.visibility() == NetworkVisibility.TEAM && network.teamMembers().contains(playerUuid);
    }
}
