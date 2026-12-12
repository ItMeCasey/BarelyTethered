package com.barelytethered.core;

import java.util.Collections;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Named player/team/public tether network grouping connected tether nodes.
 */
public final class TetherNetwork {
    private final String id;
    private String name;
    private String ownerUuid;
    private String ownerName;
    private NetworkVisibility visibility;
    private int colorRgb;
    private final Set<String> teamMembers;

    public TetherNetwork(String id, String name, String ownerUuid, String ownerName, NetworkVisibility visibility, int colorRgb) {
        this.id = Objects.requireNonNull(id, "id");
        this.name = (name == null || name.isBlank()) ? "Tether Network" : name.trim();
        this.ownerUuid = ownerUuid == null ? "" : ownerUuid;
        this.ownerName = ownerName == null ? "Player" : ownerName;
        this.visibility = visibility == null ? NetworkVisibility.PRIVATE : visibility;
        this.colorRgb = colorRgb & 0xFFFFFF;
        this.teamMembers = new HashSet<>();
    }

    public String id() {
        return id;
    }

    public String name() {
        return name;
    }

    public void setName(String name) {
        if (name != null && !name.isBlank()) {
            this.name = name.trim();
        }
    }

    public String ownerUuid() {
        return ownerUuid;
    }

    public void setOwnerUuid(String ownerUuid) {
        this.ownerUuid = ownerUuid == null ? "" : ownerUuid;
    }

    public String ownerName() {
        return ownerName;
    }

    public void setOwnerName(String ownerName) {
        if (ownerName != null && !ownerName.isBlank()) {
            this.ownerName = ownerName;
        }
    }

    public NetworkVisibility visibility() {
        return visibility;
    }

    public void setVisibility(NetworkVisibility visibility) {
        this.visibility = visibility == null ? NetworkVisibility.PRIVATE : visibility;
    }

    public int colorRgb() {
        return colorRgb;
    }

    public void setColorRgb(int colorRgb) {
        this.colorRgb = colorRgb & 0xFFFFFF;
    }

    public Set<String> teamMembers() {
        return Collections.unmodifiableSet(teamMembers);
    }

    public void addTeamMember(String memberUuid) {
        if (memberUuid != null && !memberUuid.isBlank()) {
            teamMembers.add(memberUuid);
        }
    }

    public void removeTeamMember(String memberUuid) {
        if (memberUuid != null) {
            teamMembers.remove(memberUuid);
        }
    }
}
