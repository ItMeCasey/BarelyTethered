package com.barelytethered.platform;

import com.barelytethered.world.TetherWorldSavedData;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.Set;
import java.util.stream.Collectors;

public class VersionBridgeImpl implements VersionBridge {

    @Override
    public Item.Properties withItemId(Item.Properties properties, String path) {
        return properties;
    }

    @Override
    public String getCustomString(ItemStack stack, String key) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null) return "";
        CompoundTag tag = data.copyTag();
        return tag.contains(key) ? tag.getString(key) : "";
    }

    @Override
    public void setCustomString(ItemStack stack, String key, String value) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putString(key, value));
    }

    @Override
    public boolean isClientShiftDown() {
        return Screen.hasShiftDown();
    }

    @Override
    public boolean isClientControlDown() {
        return Screen.hasControlDown();
    }

    @Override
    public void playSound(Level level, BlockPos pos, SoundEvent sound) {
        level.playSound(null, pos, sound, SoundSource.BLOCKS, 0.7f, 1.1f);
    }

    @Override
    public Level getPlayerLevel(ServerPlayer player) {
        return player.serverLevel();
    }

    @Override
    public MinecraftServer getServer(ServerPlayer player) {
        return player.getServer();
    }

    @Override
    public void sendActionBar(ServerPlayer player, net.minecraft.network.chat.Component message) {
        player.displayClientMessage(message, true);
    }

    @Override
    public String getDimensionId(Level level) {
        return level.dimension().location().toString();
    }

    @Override
    public ServerLevel getServerLevel(MinecraftServer server, String dimensionId) {
        ResourceLocation rl = ResourceLocation.tryParse(dimensionId);
        if (rl == null) return null;
        return server.getLevel(ResourceKey.create(Registries.DIMENSION, rl));
    }

    @Override
    public String getItemId(ItemStack stack) {
        return BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
    }

    @Override
    public ItemStack resolveItemStack(String itemId) {
        if (itemId == null || itemId.isBlank() || itemId.startsWith("#")) return ItemStack.EMPTY;
        ResourceLocation rl = ResourceLocation.tryParse(itemId.trim());
        if (rl == null) return ItemStack.EMPTY;
        Item item = BuiltInRegistries.ITEM.get(rl);
        return item == net.minecraft.world.item.Items.AIR ? ItemStack.EMPTY : new ItemStack(item);
    }

    @Override
    public Set<String> getItemTags(ItemStack stack) {
        return stack.getTags().map(t -> t.location().toString()).collect(Collectors.toSet());
    }

    @Override
    public String getFluidId(Fluid fluid) {
        return BuiltInRegistries.FLUID.getKey(fluid).toString();
    }

    @Override
    public Set<String> getFluidTags(Fluid fluid) {
        return BuiltInRegistries.FLUID.wrapAsHolder(fluid).tags().map(t -> t.location().toString()).collect(Collectors.toSet());
    }

    @Override
    public void setChunkForced(ServerLevel level, int chunkX, int chunkZ, boolean forced) {
        level.setChunkForced(chunkX, chunkZ, forced);
    }

    @Override
    public TetherWorldSavedData getOrCreateSavedData(MinecraftServer server) {
        TetherSavedData121 saved = server.overworld().getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(TetherSavedData121::new, TetherSavedData121::load, null),
                "barelytethered_data"
        );
        return saved.inner();
    }

    private static final class TetherSavedData121 extends SavedData {
        private final TetherWorldSavedData inner = new TetherWorldSavedData();

        TetherSavedData121() {
            inner.setDirtyCallback(this::setDirty);
        }

        TetherWorldSavedData inner() {
            return inner;
        }

        static TetherSavedData121 load(CompoundTag tag, HolderLookup.Provider registries) {
            TetherSavedData121 data = new TetherSavedData121();
            var parts = tag.getList("json_parts", net.minecraft.nbt.Tag.TAG_STRING);
            if (!parts.isEmpty()) {
                StringBuilder json = new StringBuilder();
                for (int i = 0; i < parts.size(); i++) {
                    json.append(parts.getString(i));
                }
                data.inner.deserializeJson(json.toString());
            } else if (tag.contains("json")) {
                data.inner.deserializeJson(tag.getString("json"));
            }
            return data;
        }

        @Override
        public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
            var parts = new net.minecraft.nbt.ListTag();
            inner.serializeParts().forEach(part -> parts.add(net.minecraft.nbt.StringTag.valueOf(part)));
            tag.put("json_parts", parts);
            return tag;
        }
    }
}
