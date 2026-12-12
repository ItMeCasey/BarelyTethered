package com.barelytethered.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Filter rules for a tether node (active when the Filter Upgrade is installed).
 */
public final class TetherFilterConfig {
    private boolean whitelist;
    private boolean matchNbt;
    private final List<String> entries;

    public TetherFilterConfig() {
        this(true, false, List.of());
    }

    public TetherFilterConfig(boolean whitelist, boolean matchNbt, List<String> entries) {
        this.whitelist = whitelist;
        this.matchNbt = matchNbt;
        this.entries = new ArrayList<>();
        if (entries != null) {
            for (String e : entries) {
                if (e != null && !e.isBlank()) {
                    this.entries.add(e.trim());
                }
            }
        }
    }

    public boolean isWhitelist() {
        return whitelist;
    }

    public void setWhitelist(boolean whitelist) {
        this.whitelist = whitelist;
    }

    public boolean isMatchNbt() {
        return matchNbt;
    }

    public void setMatchNbt(boolean matchNbt) {
        this.matchNbt = matchNbt;
    }

    public List<String> entries() {
        return Collections.unmodifiableList(entries);
    }

    public void setEntries(List<String> newEntries) {
        this.entries.clear();
        if (newEntries != null) {
            for (String e : newEntries) {
                if (e != null && !e.isBlank()) {
                    this.entries.add(e.trim());
                }
            }
        }
    }

    public TetherFilterConfig copy() {
        return new TetherFilterConfig(whitelist, matchNbt, new ArrayList<>(entries));
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TetherFilterConfig that)) return false;
        return whitelist == that.whitelist && matchNbt == that.matchNbt && Objects.equals(entries, that.entries);
    }

    @Override
    public int hashCode() {
        return Objects.hash(whitelist, matchNbt, entries);
    }
}
