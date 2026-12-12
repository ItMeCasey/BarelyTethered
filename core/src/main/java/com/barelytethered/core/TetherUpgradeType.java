package com.barelytethered.core;

/**
 * Upgrades that can be installed into a tether frame.
 */
public enum TetherUpgradeType {
    DIMENSIONAL("dimensional_upgrade"),
    SPEED("speed_upgrade"),
    FILTER("filter_upgrade"),
    CHUNK_LOADER("chunk_loader_upgrade");

    private final String itemId;

    TetherUpgradeType(String itemId) {
        this.itemId = itemId;
    }

    public String itemId() {
        return itemId;
    }

    public static TetherUpgradeType fromId(String id) {
        for (TetherUpgradeType t : values()) {
            if (t.name().equalsIgnoreCase(id) || t.itemId.equalsIgnoreCase(id)) {
                return t;
            }
        }
        return null;
    }
}
