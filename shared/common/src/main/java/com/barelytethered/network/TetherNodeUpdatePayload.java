package com.barelytethered.network;

import com.barelytethered.core.*;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;

import java.util.ArrayList;
import java.util.List;

/**
 * Client-to-server payload updating a single tethered block's configuration or removing it / popping an upgrade.
 */
public record TetherNodeUpdatePayload(
        String dimension,
        BlockPos pos,
        String networkId,
        TetherFace face,
        TetherMode itemMode,
        TetherMode fluidMode,
        TetherMode energyMode,
        TetherMode redstoneMode,
        TetherMode[][] sideModes,
        RedstoneCondition redstoneCondition,
        int redstoneChannel,
        int priority,
        boolean active,
        boolean removeTether,
        boolean filterWhitelist,
        boolean filterMatchNbt,
        List<String> filterEntries,
        String removeUpgradeId
) {
    public void write(FriendlyByteBuf buf) {
        buf.writeUtf(dimension);
        buf.writeBlockPos(pos);
        buf.writeUtf(networkId);
        buf.writeVarInt(face.ordinal());
        buf.writeVarInt(itemMode.ordinal());
        buf.writeVarInt(fluidMode.ordinal());
        buf.writeVarInt(energyMode.ordinal());
        buf.writeVarInt(redstoneMode.ordinal());
        for (int s = 0; s < 6; s++) {
            for (int c = 0; c < 4; c++) {
                TetherMode m = (sideModes != null && s < sideModes.length && sideModes[s] != null && c < sideModes[s].length && sideModes[s][c] != null)
                        ? sideModes[s][c] : TetherMode.DISABLED;
                buf.writeVarInt(m.ordinal());
            }
        }
        buf.writeVarInt(redstoneCondition.ordinal());
        buf.writeVarInt(redstoneChannel);
        buf.writeVarInt(priority);
        buf.writeBoolean(active);
        buf.writeBoolean(removeTether);
        buf.writeBoolean(filterWhitelist);
        buf.writeBoolean(filterMatchNbt);
        buf.writeVarInt(filterEntries.size());
        for (String e : filterEntries) {
            buf.writeUtf(e);
        }
        buf.writeUtf(removeUpgradeId == null ? "" : removeUpgradeId);
    }

    /** More than the 160 characters of the settings screen's filter box can hold, so only a modified client reaches these. */
    private static final int MAX_FILTER_ENTRIES = 160;
    private static final int MAX_FILTER_LENGTH = 256;

    public static TetherNodeUpdatePayload read(FriendlyByteBuf buf) {
        String dim = buf.readUtf();
        BlockPos pos = buf.readBlockPos();
        String netId = buf.readUtf();
        TetherFace face = TetherFace.values()[Math.max(0, Math.min(TetherFace.values().length - 1, buf.readVarInt()))];
        TetherMode itemMode = TetherMode.values()[Math.max(0, Math.min(TetherMode.values().length - 1, buf.readVarInt()))];
        TetherMode fluidMode = TetherMode.values()[Math.max(0, Math.min(TetherMode.values().length - 1, buf.readVarInt()))];
        TetherMode energyMode = TetherMode.values()[Math.max(0, Math.min(TetherMode.values().length - 1, buf.readVarInt()))];
        TetherMode redstoneMode = TetherMode.values()[Math.max(0, Math.min(TetherMode.values().length - 1, buf.readVarInt()))];
        TetherMode[][] sideModes = new TetherMode[6][4];
        TetherMode[] modes = TetherMode.values();
        for (int s = 0; s < 6; s++) {
            for (int c = 0; c < 4; c++) {
                int ord = buf.readVarInt();
                sideModes[s][c] = modes[Math.max(0, Math.min(modes.length - 1, ord))];
            }
        }
        RedstoneCondition rsCond = RedstoneCondition.values()[Math.max(0, Math.min(RedstoneCondition.values().length - 1, buf.readVarInt()))];
        int rsChannel = buf.readVarInt();
        int priority = buf.readVarInt();
        boolean active = buf.readBoolean();
        boolean removeTether = buf.readBoolean();
        boolean wl = buf.readBoolean();
        boolean nbt = buf.readBoolean();
        int fCount = buf.readVarInt();
        List<String> entries = new ArrayList<>();
        for (int i = 0; i < fCount; i++) {
            String entry = buf.readUtf();
            if (entries.size() < MAX_FILTER_ENTRIES && entry.length() <= MAX_FILTER_LENGTH) entries.add(entry);
        }
        String removeUpgrade = buf.readUtf();
        return new TetherNodeUpdatePayload(
                dim, pos, netId, face, itemMode, fluidMode, energyMode, redstoneMode, sideModes,
                rsCond, rsChannel, priority, active, removeTether, wl, nbt, entries, removeUpgrade
        );
    }
}
