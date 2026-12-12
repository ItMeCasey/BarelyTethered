package com.barelytethered.core;

/**
 * Target block face used when interacting with machine/container capabilities.
 */
public enum TetherFace {
    ALL("all"),
    DOWN("down"),
    UP("up"),
    NORTH("north"),
    SOUTH("south"),
    WEST("west"),
    EAST("east");

    private final String id;

    TetherFace(String id) {
        this.id = id;
    }

    public String id() {
        return id;
    }

    public TetherFace next() {
        TetherFace[] vals = values();
        return vals[(ordinal() + 1) % vals.length];
    }

    public static TetherFace fromId(String id) {
        for (TetherFace f : values()) {
            if (f.id.equalsIgnoreCase(id)) {
                return f;
            }
        }
        return ALL;
    }
}
