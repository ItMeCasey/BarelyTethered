package com.barelytethered.neoforge;

import com.barelytethered.BarelyTetheredMod;
import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Native NeoForge ModConfigSpec configuration.
 */
public final class BarelyTetheredNeoForgeConfig {
    public static final ModConfigSpec SPEC;

    public static final ModConfigSpec.IntValue MAX_RANGE_SAME_DIMENSION;
    public static final ModConfigSpec.IntValue BASE_ITEMS_PER_OPERATION;
    public static final ModConfigSpec.IntValue SPEED_UPGRADE_ITEMS_MULTIPLIER;
    public static final ModConfigSpec.IntValue BASE_FLUID_MB_PER_OPERATION;
    public static final ModConfigSpec.IntValue SPEED_UPGRADE_FLUID_MULTIPLIER;
    public static final ModConfigSpec.IntValue BASE_ENERGY_FE_PER_OPERATION;
    public static final ModConfigSpec.IntValue SPEED_UPGRADE_ENERGY_MULTIPLIER;
    public static final ModConfigSpec.IntValue TRANSFER_INTERVAL_TICKS;
    public static final ModConfigSpec.IntValue SPEED_UPGRADE_INTERVAL_TICKS;
    public static final ModConfigSpec.IntValue MAX_NETWORKS_PER_PLAYER;
    public static final ModConfigSpec.IntValue MAX_CHUNK_LOADERS_PER_PLAYER;
    public static final ModConfigSpec.BooleanValue ALLOW_CROSS_DIMENSION_WITH_UPGRADE;
    public static final ModConfigSpec.DoubleValue FRAME_GLOW_ALPHA;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        builder.push("tether");
        MAX_RANGE_SAME_DIMENSION = builder
                .comment("Maximum block distance in the same dimension without a Dimensional Upgrade (-1 for unlimited).")
                .defineInRange("maxRangeSameDimension", 64, -1, 100000);
        ALLOW_CROSS_DIMENSION_WITH_UPGRADE = builder
                .comment("Whether the Dimensional Upgrade allows cross-dimension tethering.")
                .define("allowCrossDimensionWithUpgrade", true);
        MAX_NETWORKS_PER_PLAYER = builder
                .comment("Maximum number of networks a single player can own.")
                .defineInRange("maxNetworksPerPlayer", 16, 1, 256);
        MAX_CHUNK_LOADERS_PER_PLAYER = builder
                .comment("Maximum number of active Chunk-Loader Upgrades per player.")
                .defineInRange("maxChunkLoadersPerPlayer", 8, 0, 128);
        builder.pop();

        builder.push("throughput");
        TRANSFER_INTERVAL_TICKS = builder
                .comment("Base ticks between transfer operations.")
                .defineInRange("transferIntervalTicks", 10, 1, 1200);
        SPEED_UPGRADE_INTERVAL_TICKS = builder
                .comment("Ticks between transfer operations with a Speed Upgrade.")
                .defineInRange("speedUpgradeIntervalTicks", 2, 1, 1200);
        BASE_ITEMS_PER_OPERATION = builder.defineInRange("baseItemsPerOperation", 8, 1, 64);
        SPEED_UPGRADE_ITEMS_MULTIPLIER = builder.defineInRange("speedUpgradeItemsMultiplier", 4, 1, 16);
        BASE_FLUID_MB_PER_OPERATION = builder.defineInRange("baseFluidMbPerOperation", 1000, 1, 1000000);
        SPEED_UPGRADE_FLUID_MULTIPLIER = builder.defineInRange("speedUpgradeFluidMultiplier", 4, 1, 64);
        BASE_ENERGY_FE_PER_OPERATION = builder.defineInRange("baseEnergyFePerOperation", 2048, 1, 10000000);
        SPEED_UPGRADE_ENERGY_MULTIPLIER = builder.defineInRange("speedUpgradeEnergyMultiplier", 4, 1, 64);
        builder.pop();

        builder.push("visuals");
        FRAME_GLOW_ALPHA = builder
                .comment("Opacity of the glowing Tether Frame overlay.")
                .defineInRange("frameGlowAlpha", 0.80, 0.1, 1.0);
        builder.pop();

        SPEC = builder.build();
    }

    private BarelyTetheredNeoForgeConfig() {}

    public static void bake() {
        BarelyTetheredMod.CONFIG.setMaxRangeSameDimension(MAX_RANGE_SAME_DIMENSION.get());
        BarelyTetheredMod.CONFIG.setAllowCrossDimensionWithUpgrade(ALLOW_CROSS_DIMENSION_WITH_UPGRADE.get());
        BarelyTetheredMod.CONFIG.setMaxNetworksPerPlayer(MAX_NETWORKS_PER_PLAYER.get());
        BarelyTetheredMod.CONFIG.setMaxChunkLoadersPerPlayer(MAX_CHUNK_LOADERS_PER_PLAYER.get());
        BarelyTetheredMod.CONFIG.setTransferIntervalTicks(TRANSFER_INTERVAL_TICKS.get());
        BarelyTetheredMod.CONFIG.setSpeedUpgradeIntervalTicks(SPEED_UPGRADE_INTERVAL_TICKS.get());
        BarelyTetheredMod.CONFIG.setBaseItemsPerOperation(BASE_ITEMS_PER_OPERATION.get());
        BarelyTetheredMod.CONFIG.setSpeedUpgradeItemsMultiplier(SPEED_UPGRADE_ITEMS_MULTIPLIER.get());
        BarelyTetheredMod.CONFIG.setBaseFluidMbPerOperation(BASE_FLUID_MB_PER_OPERATION.get());
        BarelyTetheredMod.CONFIG.setSpeedUpgradeFluidMultiplier(SPEED_UPGRADE_FLUID_MULTIPLIER.get());
        BarelyTetheredMod.CONFIG.setBaseEnergyFePerOperation(BASE_ENERGY_FE_PER_OPERATION.get());
        BarelyTetheredMod.CONFIG.setSpeedUpgradeEnergyMultiplier(SPEED_UPGRADE_ENERGY_MULTIPLIER.get());
        BarelyTetheredMod.CONFIG.setFrameGlowAlpha(FRAME_GLOW_ALPHA.get().floatValue());
    }
}
