package com.barelytethered.neoforge;

import com.barelytethered.network.NetworkActionPayload;
import com.barelytethered.network.TetherNodeUpdatePayload;
import com.barelytethered.network.TetherPayloads;
import com.barelytethered.network.TetherSyncPayload;
import com.barelytethered.platform.PlatformBridge;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.function.Predicate;

public class NeoForgePlatformBridge implements PlatformBridge {

    @Override
    public void sendSyncToPlayer(ServerPlayer player, TetherSyncPayload payload) {
        PacketDistributor.sendToPlayer(player, new TetherPayloads.SyncPacket(payload));
    }

    @Override
    public void broadcastSyncToAll(MinecraftServer server, TetherSyncPayload payload) {
        PacketDistributor.sendToAllPlayers(new TetherPayloads.SyncPacket(payload));
    }

    @Override
    public void sendNodeUpdateToServer(TetherNodeUpdatePayload payload) {
        NeoForgeVersionInit.sendToServer(new TetherPayloads.NodeUpdatePacket(payload));
    }

    @Override
    public void sendNetworkActionToServer(NetworkActionPayload payload) {
        NeoForgeVersionInit.sendToServer(new TetherPayloads.NetworkActionPacket(payload));
    }

    @Override
    public void openTetherSettingsScreen(BlockPos pos, String dimensionId) {
        NeoForgeVersionInit.openTetherSettingsScreen(pos, dimensionId);
    }

    @Override
    public void openNetworkManagerScreen(ItemStack cardStack) {
        NeoForgeVersionInit.openNetworkManagerScreen(cardStack);
    }

    @Override
    public int transferItems(ServerLevel srcLevel, BlockPos srcPos, Direction srcFace,
                             ServerLevel dstLevel, BlockPos dstPos, Direction dstFace,
                             int maxItems, Predicate<ItemStack> filter) {
        return NeoForgeVersionInit.transferItems(srcLevel, srcPos, srcFace, dstLevel, dstPos, dstFace, maxItems, filter);
    }

    @Override
    public int transferFluids(ServerLevel srcLevel, BlockPos srcPos, Direction srcFace,
                              ServerLevel dstLevel, BlockPos dstPos, Direction dstFace,
                              int maxMb, Predicate<String> fluidIdFilter) {
        return NeoForgeVersionInit.transferFluids(srcLevel, srcPos, srcFace, dstLevel, dstPos, dstFace, maxMb, fluidIdFilter);
    }

    @Override
    public int transferEnergy(ServerLevel srcLevel, BlockPos srcPos, Direction srcFace,
                              ServerLevel dstLevel, BlockPos dstPos, Direction dstFace,
                              int maxFe) {
        return NeoForgeVersionInit.transferEnergy(srcLevel, srcPos, srcFace, dstLevel, dstPos, dstFace, maxFe);
    }
}
