package com.barelytethered.core;

/**
 * Runtime configuration values populated exclusively by each mod loader's native config system.
 */
public final class BarelyTetheredConfigValues {
    private int maxRangeSameDimension = 64;
    private int baseItemsPerOperation = 8;
    private int speedUpgradeItemsMultiplier = 4;
    private int baseFluidMbPerOperation = 1000;
    private int speedUpgradeFluidMultiplier = 4;
    private int baseEnergyFePerOperation = 2048;
    private int speedUpgradeEnergyMultiplier = 4;
    private int transferIntervalTicks = 10;
    private int speedUpgradeIntervalTicks = 2;
    private int maxNetworksPerPlayer = 16;
    private int maxChunkLoadersPerPlayer = 8;
    private boolean allowCrossDimensionWithUpgrade = true;
    private float frameGlowAlpha = 0.55f;

    public int maxRangeSameDimension() {
        return maxRangeSameDimension;
    }

    public void setMaxRangeSameDimension(int maxRangeSameDimension) {
        this.maxRangeSameDimension = maxRangeSameDimension;
    }

    public int baseItemsPerOperation() {
        return baseItemsPerOperation;
    }

    public void setBaseItemsPerOperation(int baseItemsPerOperation) {
        this.baseItemsPerOperation = Math.max(1, baseItemsPerOperation);
    }

    public int speedUpgradeItemsMultiplier() {
        return speedUpgradeItemsMultiplier;
    }

    public void setSpeedUpgradeItemsMultiplier(int speedUpgradeItemsMultiplier) {
        this.speedUpgradeItemsMultiplier = Math.max(1, speedUpgradeItemsMultiplier);
    }

    public int baseFluidMbPerOperation() {
        return baseFluidMbPerOperation;
    }

    public void setBaseFluidMbPerOperation(int baseFluidMbPerOperation) {
        this.baseFluidMbPerOperation = Math.max(1, baseFluidMbPerOperation);
    }

    public int speedUpgradeFluidMultiplier() {
        return speedUpgradeFluidMultiplier;
    }

    public void setSpeedUpgradeFluidMultiplier(int speedUpgradeFluidMultiplier) {
        this.speedUpgradeFluidMultiplier = Math.max(1, speedUpgradeFluidMultiplier);
    }

    public int baseEnergyFePerOperation() {
        return baseEnergyFePerOperation;
    }

    public void setBaseEnergyFePerOperation(int baseEnergyFePerOperation) {
        this.baseEnergyFePerOperation = Math.max(1, baseEnergyFePerOperation);
    }

    public int speedUpgradeEnergyMultiplier() {
        return speedUpgradeEnergyMultiplier;
    }

    public void setSpeedUpgradeEnergyMultiplier(int speedUpgradeEnergyMultiplier) {
        this.speedUpgradeEnergyMultiplier = Math.max(1, speedUpgradeEnergyMultiplier);
    }

    public int transferIntervalTicks() {
        return transferIntervalTicks;
    }

    public void setTransferIntervalTicks(int transferIntervalTicks) {
        this.transferIntervalTicks = Math.max(1, transferIntervalTicks);
    }

    public int speedUpgradeIntervalTicks() {
        return speedUpgradeIntervalTicks;
    }

    public void setSpeedUpgradeIntervalTicks(int speedUpgradeIntervalTicks) {
        this.speedUpgradeIntervalTicks = Math.max(1, speedUpgradeIntervalTicks);
    }

    public int maxNetworksPerPlayer() {
        return maxNetworksPerPlayer;
    }

    public void setMaxNetworksPerPlayer(int maxNetworksPerPlayer) {
        this.maxNetworksPerPlayer = Math.max(1, maxNetworksPerPlayer);
    }

    public int maxChunkLoadersPerPlayer() {
        return maxChunkLoadersPerPlayer;
    }

    public void setMaxChunkLoadersPerPlayer(int maxChunkLoadersPerPlayer) {
        this.maxChunkLoadersPerPlayer = Math.max(0, maxChunkLoadersPerPlayer);
    }

    public boolean allowCrossDimensionWithUpgrade() {
        return allowCrossDimensionWithUpgrade;
    }

    public void setAllowCrossDimensionWithUpgrade(boolean allowCrossDimensionWithUpgrade) {
        this.allowCrossDimensionWithUpgrade = allowCrossDimensionWithUpgrade;
    }

    public float frameGlowAlpha() {
        return frameGlowAlpha;
    }

    public void setFrameGlowAlpha(float frameGlowAlpha) {
        this.frameGlowAlpha = Math.max(0.1f, Math.min(1.0f, frameGlowAlpha));
    }
}
