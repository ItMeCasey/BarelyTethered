package com.barelytethered.platform;

import com.barelytethered.world.TetherWorldSavedData;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;

import java.util.Set;

/**
 * Abstraction over Minecraft version differences (1.21.1 vs 26.1.2-26.3 vs 26.4).
 */
public interface VersionBridge {

    Item.Properties withItemId(Item.Properties properties, String path);

    String getCustomString(ItemStack stack, String key);

    void setCustomString(ItemStack stack, String key, String value);

    boolean isClientShiftDown();

    boolean isClientControlDown();

    void playSound(Level level, BlockPos pos, SoundEvent sound);

    Level getPlayerLevel(ServerPlayer player);

    MinecraftServer getServer(ServerPlayer player);

    void sendActionBar(ServerPlayer player, net.minecraft.network.chat.Component message);

    String getDimensionId(Level level);

    ServerLevel getServerLevel(MinecraftServer server, String dimensionId);

    String getItemId(ItemStack stack);

    ItemStack resolveItemStack(String itemId);

    Set<String> getItemTags(ItemStack stack);

    String getFluidId(Fluid fluid);

    Set<String> getFluidTags(Fluid fluid);

    void setChunkForced(ServerLevel level, int chunkX, int chunkZ, boolean forced);

    TetherWorldSavedData getOrCreateSavedData(MinecraftServer server);

    static VersionBridge get() {
        return Holder.INSTANCE;
    }

    final class Holder {
        private static VersionBridge INSTANCE;

        public static void init(VersionBridge bridge) {
            INSTANCE = bridge;
        }
    }
}
