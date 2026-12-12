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

    public static TetherNodeUpdatePayload read(FriendlyByteBuf buf) {
        String dim = buf.readUtf();
        BlockPos pos = buf.readBlockPos();
        String netId = buf.readUtf();
        TetherFace face = TetherFace.values()[Math.max(0, Math.min(TetherFace.values().length - 1, buf.readVarInt()))];
        TetherMode itemMode = TetherMode.values()[Math.max(0, Math.min(TetherMode.values().length - 1, buf.readVarInt()))];
        TetherMode fluidMode = TetherMode.values()[Math.max(0, Math.min(TetherMode.values().length - 1, buf.readVarInt()))];
        TetherMode energyMode = TetherMode.values()[Math.max(0, Math.min(TetherMode.values().length - 1, buf.readVarInt()))];
        TetherMode redstoneMode = TetherMode.values()[Math.max(0, Math.min(TetherMode.values().length - 1, buf.readVarInt()))];
        RedstoneCondition rsCond = RedstoneCondition.values()[Math.max(0, Math.min(RedstoneCondition.values().length - 1, buf.readVarInt()))];
        int rsChannel = buf.readVarInt();
        int priority = buf.readVarInt();
        boolean active = buf.readBoolean();
        boolean removeTether = buf.readBoolean();
        boolean wl = buf.readBoolean();
        boolean nbt = buf.readBoolean();
        int fCount = buf.readVarInt();
        List<String> entries = new ArrayList<>(fCount);
        for (int i = 0; i < fCount; i++) {
            entries.add(buf.readUtf());
        }
        String removeUpgrade = buf.readUtf();
        return new TetherNodeUpdatePayload(
                dim, pos, netId, face, itemMode, fluidMode, energyMode, redstoneMode,
                rsCond, rsChannel, priority, active, removeTether, wl, nbt, entries, removeUpgrade
        );
    }
}
