package com.barelytethered.platform;

import com.barelytethered.network.NetworkActionPayload;
import com.barelytethered.network.TetherNodeUpdatePayload;
import com.barelytethered.network.TetherSyncPayload;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import java.util.function.Predicate;

/**
 * Abstraction over loader differences (Fabric, Forge, NeoForge).
 */
public interface PlatformBridge {

    void sendSyncToPlayer(ServerPlayer player, TetherSyncPayload payload);

    void broadcastSyncToAll(MinecraftServer server, TetherSyncPayload payload);

    void sendNodeUpdateToServer(TetherNodeUpdatePayload payload);

    void sendNetworkActionToServer(NetworkActionPayload payload);

    void openTetherSettingsScreen(BlockPos pos, String dimensionId);

    void openNetworkManagerScreen(ItemStack cardStack);

    int transferItems(ServerLevel srcLevel, BlockPos srcPos, Direction srcFace,
                      ServerLevel dstLevel, BlockPos dstPos, Direction dstFace,
                      int maxItems, Predicate<ItemStack> filter);

    int transferFluids(ServerLevel srcLevel, BlockPos srcPos, Direction srcFace,
                       ServerLevel dstLevel, BlockPos dstPos, Direction dstFace,
                       int maxMb, Predicate<String> fluidIdFilter);

    int transferEnergy(ServerLevel srcLevel, BlockPos srcPos, Direction srcFace,
                       ServerLevel dstLevel, BlockPos dstPos, Direction dstFace,
                       int maxFe);

    static PlatformBridge get() {
        return Holder.INSTANCE;
    }

    final class Holder {
        private static PlatformBridge INSTANCE;

        public static void init(PlatformBridge bridge) {
            INSTANCE = bridge;
        }
    }
}
