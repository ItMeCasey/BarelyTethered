package com.barelytethered.network;

import net.minecraft.network.FriendlyByteBuf;

/**
 * Client-to-server payload for managing Tether Networks from the Network Manager GUI.
 */
public record NetworkActionPayload(
        Action action,
        String networkId,
        String textArg,
        int intArg,
        boolean mainHand
) {
    public enum Action {
        CREATE,
        RENAME,
        SET_VISIBILITY,
        SET_COLOR,
        DELETE,
        SELECT_ON_CARD,
        ADD_TEAM_MEMBER,
        REMOVE_TEAM_MEMBER
    }

    public void write(FriendlyByteBuf buf) {
        buf.writeVarInt(action.ordinal());
        buf.writeUtf(networkId == null ? "" : networkId);
        buf.writeUtf(textArg == null ? "" : textArg);
        buf.writeInt(intArg);
        buf.writeBoolean(mainHand);
    }

    public static NetworkActionPayload read(FriendlyByteBuf buf) {
        int ord = buf.readVarInt();
        Action act = Action.values()[Math.max(0, Math.min(Action.values().length - 1, ord))];
        String netId = buf.readUtf();
        String textArg = buf.readUtf();
        int intArg = buf.readInt();
        boolean mainHand = buf.readBoolean();
        return new NetworkActionPayload(act, netId, textArg, intArg, mainHand);
    }
}
