package com.barelytethered.fabric;

import com.barelytethered.network.NetworkActionPayload;
import com.barelytethered.network.TetherNodeUpdatePayload;
import com.barelytethered.network.TetherPayloads;
import com.barelytethered.network.TetherSyncPayload;
import com.barelytethered.platform.PlatformBridge;
import com.barelytethered.platform.VersionBridge;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageUtil;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import team.reborn.energy.api.EnergyStorage;
import team.reborn.energy.api.EnergyStorageUtil;

import java.util.function.Predicate;

public class FabricPlatformBridge implements PlatformBridge {

    @Override
    public void sendSyncToPlayer(ServerPlayer player, TetherSyncPayload payload) {
        ServerPlayNetworking.send(player, new TetherPayloads.SyncPacket(payload));
    }

    @Override
    public void broadcastSyncToAll(MinecraftServer server, TetherSyncPayload payload) {
        TetherPayloads.SyncPacket pkt = new TetherPayloads.SyncPacket(payload);
        for (ServerPlayer player : PlayerLookup.all(server)) {
            ServerPlayNetworking.send(player, pkt);
        }
    }

    @Override
    public void sendNodeUpdateToServer(TetherNodeUpdatePayload payload) {
        FabricVersionInit.sendToServer(new TetherPayloads.NodeUpdatePacket(payload));
    }

    @Override
    public void sendNetworkActionToServer(NetworkActionPayload payload) {
        FabricVersionInit.sendToServer(new TetherPayloads.NetworkActionPacket(payload));
    }

    @Override
    public void openTetherSettingsScreen(BlockPos pos, String dimensionId) {
        FabricVersionInit.openTetherSettingsScreen(pos, dimensionId);
    }

    @Override
    public void openNetworkManagerScreen(ItemStack cardStack) {
        FabricVersionInit.openNetworkManagerScreen(cardStack);
    }

    @Override
    public int transferItems(ServerLevel srcLevel, BlockPos srcPos, Direction srcFace,
                             ServerLevel dstLevel, BlockPos dstPos, Direction dstFace,
                             int maxItems, Predicate<ItemStack> filter) {
        Storage<ItemVariant> src = ItemStorage.SIDED.find(srcLevel, srcPos, srcFace);
        Storage<ItemVariant> dst = ItemStorage.SIDED.find(dstLevel, dstPos, dstFace);
        if (src == null || dst == null) return 0;

        long moved = 0;
        try (Transaction tx = Transaction.openOuter()) {
            for (StorageView<ItemVariant> view : src) {
                if (view.isResourceBlank() || view.getAmount() <= 0) continue;
                ItemVariant variant = view.getResource();
                if (!filter.test(variant.toStack())) continue;
                long want = Math.min(maxItems - moved, view.getAmount());
                if (want <= 0) break;
                long pulled = view.extract(variant, want, tx);
                if (pulled > 0) {
                    long inserted = dst.insert(variant, pulled, tx);
                    if (inserted < pulled) {
                        // Rollback partial by aborting or only moving what fits
                        long exact = StorageUtil.move(src, dst, v -> v.equals(variant), inserted, tx);
                        moved += exact;
                    } else {
                        moved += inserted;
                    }
                }
                if (moved >= maxItems) break;
            }
            tx.commit();
        }
        return (int) moved;
    }

    @Override
    public int transferFluids(ServerLevel srcLevel, BlockPos srcPos, Direction srcFace,
                              ServerLevel dstLevel, BlockPos dstPos, Direction dstFace,
                              int maxMb, Predicate<String> fluidIdFilter) {
        Storage<FluidVariant> src = FluidStorage.SIDED.find(srcLevel, srcPos, srcFace);
        Storage<FluidVariant> dst = FluidStorage.SIDED.find(dstLevel, dstPos, dstFace);
        if (src == null || dst == null) return 0;

        long maxDroplets = (long) maxMb * (FluidConstants.BUCKET / 1000L);
        try (Transaction tx = Transaction.openOuter()) {
            long moved = StorageUtil.move(src, dst, v -> {
                String id = VersionBridge.get().getFluidId(v.getFluid());
                return fluidIdFilter.test(id);
            }, maxDroplets, tx);
            tx.commit();
            return (int) (moved / (FluidConstants.BUCKET / 1000L));
        }
    }

    @Override
    public int transferEnergy(ServerLevel srcLevel, BlockPos srcPos, Direction srcFace,
                              ServerLevel dstLevel, BlockPos dstPos, Direction dstFace,
                              int maxFe) {
        if (maxFe <= 0) return 0;
        EnergyStorage src = EnergyStorage.SIDED.find(srcLevel, srcPos, srcFace);
        EnergyStorage dst = EnergyStorage.SIDED.find(dstLevel, dstPos, dstFace);
        if (src == null || dst == null || !src.supportsExtraction() || !dst.supportsInsertion()) return 0;
        // Team Reborn Energy units count one to one with FE.
        return (int) EnergyStorageUtil.move(src, dst, maxFe, null);
    }
}
