package com.barelytethered.fabric;

import com.barelytethered.BarelyTetheredMod;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Standard Fabric config using FabricLoader.getInstance().getConfigDir().
 */
public final class BarelyTetheredFabricConfig {
    private BarelyTetheredFabricConfig() {}

    public static void load() {
        Path path = FabricLoader.getInstance().getConfigDir().resolve("barelytethered.properties");
        Properties props = new Properties();
        if (Files.exists(path)) {
            try (InputStream in = Files.newInputStream(path)) {
                props.load(in);
            } catch (IOException ex) {
                BarelyTetheredMod.LOGGER.warn("Failed to read Fabric config {}", path, ex);
            }
        }

        BarelyTetheredMod.CONFIG.setMaxRangeSameDimension(getInt(props, "maxRangeSameDimension", 64));
        BarelyTetheredMod.CONFIG.setAllowCrossDimensionWithUpgrade(getBool(props, "allowCrossDimensionWithUpgrade", true));
        BarelyTetheredMod.CONFIG.setMaxNetworksPerPlayer(getInt(props, "maxNetworksPerPlayer", 16));
        BarelyTetheredMod.CONFIG.setMaxChunkLoadersPerPlayer(getInt(props, "maxChunkLoadersPerPlayer", 8));
        BarelyTetheredMod.CONFIG.setTransferIntervalTicks(getInt(props, "transferIntervalTicks", 10));
        BarelyTetheredMod.CONFIG.setSpeedUpgradeIntervalTicks(getInt(props, "speedUpgradeIntervalTicks", 2));
        BarelyTetheredMod.CONFIG.setBaseItemsPerOperation(getInt(props, "baseItemsPerOperation", 8));
        BarelyTetheredMod.CONFIG.setSpeedUpgradeItemsMultiplier(getInt(props, "speedUpgradeItemsMultiplier", 4));
        BarelyTetheredMod.CONFIG.setBaseFluidMbPerOperation(getInt(props, "baseFluidMbPerOperation", 1000));
        BarelyTetheredMod.CONFIG.setSpeedUpgradeFluidMultiplier(getInt(props, "speedUpgradeFluidMultiplier", 4));
        BarelyTetheredMod.CONFIG.setBaseEnergyFePerOperation(getInt(props, "baseEnergyFePerOperation", 2048));
        BarelyTetheredMod.CONFIG.setSpeedUpgradeEnergyMultiplier(getInt(props, "speedUpgradeEnergyMultiplier", 4));
        BarelyTetheredMod.CONFIG.setFrameGlowAlpha(getFloat(props, "frameGlowAlpha", 0.80f));

        if (!Files.exists(path)) {
            try {
                Files.createDirectories(path.getParent());
                try (OutputStream out = Files.newOutputStream(path)) {
                    props.store(out, "Barely Tethered Fabric Configuration");
                }
            } catch (IOException ex) {
                BarelyTetheredMod.LOGGER.warn("Failed to write default Fabric config {}", path, ex);
            }
        }
    }

    private static int getInt(Properties p, String k, int def) {
        String v = p.getProperty(k);
        if (v == null) {
            p.setProperty(k, Integer.toString(def));
            return def;
        }
        try {
            return Integer.parseInt(v.trim());
        } catch (NumberFormatException e) {
            return def;
        }
    }

    private static boolean getBool(Properties p, String k, boolean def) {
        String v = p.getProperty(k);
        if (v == null) {
            p.setProperty(k, Boolean.toString(def));
            return def;
        }
        return Boolean.parseBoolean(v.trim());
    }

    private static float getFloat(Properties p, String k, float def) {
        String v = p.getProperty(k);
        if (v == null) {
            p.setProperty(k, Float.toString(def));
            return def;
        }
        try {
            return Float.parseFloat(v.trim());
        } catch (NumberFormatException e) {
            return def;
        }
    }
}
