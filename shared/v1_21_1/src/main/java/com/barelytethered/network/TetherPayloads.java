package com.barelytethered.network;

import com.barelytethered.BarelyTetheredMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public final class TetherPayloads {
    private TetherPayloads() {}

    public record SyncPacket(TetherSyncPayload data) implements CustomPacketPayload {
        public static final Type<SyncPacket> TYPE = new Type<>(
                ResourceLocation.fromNamespaceAndPath(BarelyTetheredMod.MOD_ID, "sync"));
        public static final StreamCodec<RegistryFriendlyByteBuf, SyncPacket> STREAM_CODEC = StreamCodec.of(
                (buf, pkt) -> pkt.data.write(buf),
                buf -> new SyncPacket(TetherSyncPayload.read(buf))
        );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record NodeUpdatePacket(TetherNodeUpdatePayload data) implements CustomPacketPayload {
        public static final Type<NodeUpdatePacket> TYPE = new Type<>(
                ResourceLocation.fromNamespaceAndPath(BarelyTetheredMod.MOD_ID, "node_update"));
        public static final StreamCodec<RegistryFriendlyByteBuf, NodeUpdatePacket> STREAM_CODEC = StreamCodec.of(
                (buf, pkt) -> pkt.data.write(buf),
                buf -> new NodeUpdatePacket(TetherNodeUpdatePayload.read(buf))
        );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record NetworkActionPacket(NetworkActionPayload data) implements CustomPacketPayload {
        public static final Type<NetworkActionPacket> TYPE = new Type<>(
                ResourceLocation.fromNamespaceAndPath(BarelyTetheredMod.MOD_ID, "network_action"));
        public static final StreamCodec<RegistryFriendlyByteBuf, NetworkActionPacket> STREAM_CODEC = StreamCodec.of(
                (buf, pkt) -> pkt.data.write(buf),
                buf -> new NetworkActionPacket(NetworkActionPayload.read(buf))
        );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }
}
