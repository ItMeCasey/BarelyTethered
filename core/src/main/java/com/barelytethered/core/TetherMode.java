package com.barelytethered.core;

/**
 * Transfer direction mode for a single channel (item, fluid, energy, or redstone) on a tether node.
 */
public enum TetherMode {
    DISABLED("disabled"),
    IMPORT("import"),
    EXPORT("export"),
    BOTH("both");

    private final String id;

    TetherMode(String id) {
        this.id = id;
    }

    public String id() {
        return id;
    }

    public boolean canImport() {
        return this == IMPORT || this == BOTH;
    }

    public boolean canExport() {
        return this == EXPORT || this == BOTH;
    }

    public TetherMode next() {
        TetherMode[] vals = values();
        return vals[(ordinal() + 1) % vals.length];
    }

    public static TetherMode fromId(String id) {
        for (TetherMode m : values()) {
            if (m.id.equalsIgnoreCase(id)) {
                return m;
            }
        }
        return DISABLED;
    }
}
