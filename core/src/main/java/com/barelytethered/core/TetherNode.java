package com.barelytethered.core;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;

/**
 * Pure-Java representation of a single tethered block overlay in the world.
 */
public final class TetherNode {
    public static final int CH_ITEM = 0;
    public static final int CH_FLUID = 1;
    public static final int CH_ENERGY = 2;
    public static final int CH_REDSTONE = 3;
    public static final TetherFace[] SIDES = {
            TetherFace.DOWN, TetherFace.UP, TetherFace.NORTH,
            TetherFace.SOUTH, TetherFace.WEST, TetherFace.EAST
    };

    private final String dimension;
    private final int x;
    private final int y;
    private final int z;

    private String networkId;
    private String ownerUuid;
    private TetherFace face;
    private TetherMode itemMode;
    private TetherMode fluidMode;
    private TetherMode energyMode;
    private TetherMode redstoneMode;
    private final TetherMode[][] sideModes = new TetherMode[6][4];
    private RedstoneCondition redstoneCondition;
    private int redstoneChannel;
    private int priority;
    private boolean active;
    private final EnumSet<TetherUpgradeType> upgrades;
    private TetherFilterConfig filter;

    public TetherNode(String dimension, int x, int y, int z, String networkId, String ownerUuid) {
        this.dimension = Objects.requireNonNull(dimension, "dimension");
        this.x = x;
        this.y = y;
        this.z = z;
        this.networkId = networkId == null ? "" : networkId;
        this.ownerUuid = ownerUuid == null ? "" : ownerUuid;
        this.face = TetherFace.ALL;
        this.itemMode = TetherMode.DISABLED;
        this.fluidMode = TetherMode.DISABLED;
        this.energyMode = TetherMode.DISABLED;
        this.redstoneMode = TetherMode.DISABLED;
        for (int s = 0; s < 6; s++) {
            Arrays.fill(this.sideModes[s], TetherMode.DISABLED);
        }
        this.redstoneCondition = RedstoneCondition.ALWAYS;
        this.redstoneChannel = 0;
        this.priority = 0;
        this.active = true;
        this.upgrades = EnumSet.noneOf(TetherUpgradeType.class);
        this.filter = new TetherFilterConfig();
    }

    public String dimension() {
        return dimension;
    }

    public int x() {
        return x;
    }

    public int y() {
        return y;
    }

    public int z() {
        return z;
    }

    public String posKey() {
        return dimension + "|" + x + "," + y + "," + z;
    }

    public String networkId() {
        return networkId;
    }

    public void setNetworkId(String networkId) {
        this.networkId = networkId == null ? "" : networkId;
    }

    public String ownerUuid() {
        return ownerUuid;
    }

    public void setOwnerUuid(String ownerUuid) {
        this.ownerUuid = ownerUuid == null ? "" : ownerUuid;
    }

    public TetherFace face() {
        return face;
    }

    public void setFace(TetherFace face) {
        this.face = face == null ? TetherFace.ALL : face;
    }

    public TetherMode itemMode() {
        return aggregateMode(CH_ITEM, itemMode);
    }

    public void setItemMode(TetherMode itemMode) {
        this.itemMode = itemMode == null ? TetherMode.DISABLED : itemMode;
        setAllSidesMode(CH_ITEM, this.itemMode);
    }

    public TetherMode fluidMode() {
        return aggregateMode(CH_FLUID, fluidMode);
    }

    public void setFluidMode(TetherMode fluidMode) {
        this.fluidMode = fluidMode == null ? TetherMode.DISABLED : fluidMode;
        setAllSidesMode(CH_FLUID, this.fluidMode);
    }

    public TetherMode energyMode() {
        return aggregateMode(CH_ENERGY, energyMode);
    }

    public void setEnergyMode(TetherMode energyMode) {
        this.energyMode = energyMode == null ? TetherMode.DISABLED : energyMode;
        setAllSidesMode(CH_ENERGY, this.energyMode);
    }

    public TetherMode redstoneMode() {
        return aggregateMode(CH_REDSTONE, redstoneMode);
    }

    public void setRedstoneMode(TetherMode redstoneMode) {
        this.redstoneMode = redstoneMode == null ? TetherMode.DISABLED : redstoneMode;
        setAllSidesMode(CH_REDSTONE, this.redstoneMode);
    }

    public static int sideIndex(TetherFace side) {
        if (side == null || side == TetherFace.ALL) return -1;
        return side.ordinal() - 1;
    }

    public TetherMode sideMode(TetherFace side, int channel) {
        int idx = sideIndex(side);
        if (idx < 0 || idx >= 6 || channel < 0 || channel >= 4) {
            return TetherMode.DISABLED;
        }
        return sideModes[idx][channel];
    }

    public void setSideMode(TetherFace side, int channel, TetherMode mode) {
        if (channel < 0 || channel >= 4) return;
        TetherMode safe = mode == null ? TetherMode.DISABLED : mode;
        if (side == TetherFace.ALL) {
            setAllSidesMode(channel, safe);
            return;
        }
        int idx = sideIndex(side);
        if (idx >= 0 && idx < 6) {
            sideModes[idx][channel] = safe;
        }
    }

    private void setAllSidesMode(int channel, TetherMode mode) {
        for (int s = 0; s < 6; s++) {
            sideModes[s][channel] = mode;
        }
    }

    private TetherMode aggregateMode(int channel, TetherMode fallback) {
        boolean imp = false;
        boolean exp = false;
        for (int s = 0; s < 6; s++) {
            TetherMode m = sideModes[s][channel];
            if (m.canImport()) imp = true;
            if (m.canExport()) exp = true;
        }
        if (imp && exp) return TetherMode.BOTH;
        if (imp) return TetherMode.IMPORT;
        if (exp) return TetherMode.EXPORT;
        return fallback == null ? TetherMode.DISABLED : fallback;
    }

    public TetherMode itemMode(TetherFace side) { return sideMode(side, CH_ITEM); }
    public TetherMode fluidMode(TetherFace side) { return sideMode(side, CH_FLUID); }
    public TetherMode energyMode(TetherFace side) { return sideMode(side, CH_ENERGY); }
    public TetherMode redstoneMode(TetherFace side) { return sideMode(side, CH_REDSTONE); }

    public TetherMode[][] copySideModes() {
        TetherMode[][] copy = new TetherMode[6][4];
        for (int s = 0; s < 6; s++) {
            System.arraycopy(sideModes[s], 0, copy[s], 0, 4);
        }
        return copy;
    }

    public void setSideModes(TetherMode[][] modes) {
        if (modes == null) return;
        for (int s = 0; s < Math.min(6, modes.length); s++) {
            if (modes[s] == null) continue;
            for (int c = 0; c < Math.min(4, modes[s].length); c++) {
                sideModes[s][c] = modes[s][c] == null ? TetherMode.DISABLED : modes[s][c];
            }
        }
    }

    public RedstoneCondition redstoneCondition() {
        return redstoneCondition;
    }

    public void setRedstoneCondition(RedstoneCondition redstoneCondition) {
        this.redstoneCondition = redstoneCondition == null ? RedstoneCondition.ALWAYS : redstoneCondition;
    }

    public int redstoneChannel() {
        return redstoneChannel;
    }

    public void setRedstoneChannel(int redstoneChannel) {
        this.redstoneChannel = Math.max(0, Math.min(15, redstoneChannel));
    }

    public int priority() {
        return priority;
    }

    public void setPriority(int priority) {
        this.priority = priority;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public Set<TetherUpgradeType> upgrades() {
        return EnumSet.copyOf(upgrades);
    }

    public boolean hasUpgrade(TetherUpgradeType type) {
        return type != null && upgrades.contains(type);
    }

    public boolean addUpgrade(TetherUpgradeType type) {
        return type != null && upgrades.add(type);
    }

    public boolean removeUpgrade(TetherUpgradeType type) {
        return type != null && upgrades.remove(type);
    }

    public void setUpgrades(Set<TetherUpgradeType> newUpgrades) {
        this.upgrades.clear();
        if (newUpgrades != null) {
            this.upgrades.addAll(newUpgrades);
        }
    }

    public TetherFilterConfig filter() {
        return filter;
    }

    public void setFilter(TetherFilterConfig filter) {
        this.filter = filter == null ? new TetherFilterConfig() : filter.copy();
    }
}
