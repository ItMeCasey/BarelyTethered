package com.barelytethered.core;

/**
 * Visibility and access scope for a tether network.
 */
public enum NetworkVisibility {
    PRIVATE("private"),
    TEAM("team"),
    PUBLIC("public");

    private final String id;

    NetworkVisibility(String id) {
        this.id = id;
    }

    public String id() {
        return id;
    }

    public NetworkVisibility next() {
        NetworkVisibility[] vals = values();
        return vals[(ordinal() + 1) % vals.length];
    }

    public static NetworkVisibility fromId(String id) {
        for (NetworkVisibility v : values()) {
            if (v.id.equalsIgnoreCase(id)) {
                return v;
            }
        }
        return PRIVATE;
    }
}
