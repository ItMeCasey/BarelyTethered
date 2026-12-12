package com.barelytethered.core;

/**
 * Redstone gating condition for a tether node's operations.
 */
public enum RedstoneCondition {
    ALWAYS("always"),
    HIGH("high"),
    LOW("low"),
    PULSE("pulse");

    private final String id;

    RedstoneCondition(String id) {
        this.id = id;
    }

    public String id() {
        return id;
    }

    public RedstoneCondition next() {
        RedstoneCondition[] vals = values();
        return vals[(ordinal() + 1) % vals.length];
    }

    public static RedstoneCondition fromId(String id) {
        for (RedstoneCondition c : values()) {
            if (c.id.equalsIgnoreCase(id)) {
                return c;
            }
        }
        return ALWAYS;
    }
}
