package com.barelytethered.core;

import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;

/**
 * Pure-Java representation of a single tethered block overlay in the world.
 */
public final class TetherNode {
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
        return itemMode;
    }

    public void setItemMode(TetherMode itemMode) {
        this.itemMode = itemMode == null ? TetherMode.DISABLED : itemMode;
    }

    public TetherMode fluidMode() {
        return fluidMode;
    }

    public void setFluidMode(TetherMode fluidMode) {
        this.fluidMode = fluidMode == null ? TetherMode.DISABLED : fluidMode;
    }

    public TetherMode energyMode() {
        return energyMode;
    }

    public void setEnergyMode(TetherMode energyMode) {
        this.energyMode = energyMode == null ? TetherMode.DISABLED : energyMode;
    }

    public TetherMode redstoneMode() {
        return redstoneMode;
    }

    public void setRedstoneMode(TetherMode redstoneMode) {
        this.redstoneMode = redstoneMode == null ? TetherMode.DISABLED : redstoneMode;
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
