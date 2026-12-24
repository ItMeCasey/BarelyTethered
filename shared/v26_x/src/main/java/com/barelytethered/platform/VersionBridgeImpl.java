package com.barelytethered.platform;

import com.barelytethered.BarelyTetheredMod;
import com.barelytethered.world.TetherWorldSavedData;
import com.mojang.serialization.Codec;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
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
import net.minecraft.world.level.saveddata.SavedDataType;

import java.util.Set;
import java.util.stream.Collectors;

public class VersionBridgeImpl implements VersionBridge {

    @Override
    public Item.Properties withItemId(Item.Properties properties, String path) {
        return properties.setId(ResourceKey.create(Registries.ITEM,
                Identifier.fromNamespaceAndPath(BarelyTetheredMod.MOD_ID, path)));
    }

    @Override
    public String getCustomString(ItemStack stack, String key) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getStringOr(key, "");
    }

    @Override
    public void setCustomString(ItemStack stack, String key, String value) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putString(key, value));
    }

    @Override
    public boolean isClientShiftDown() {
        return Minecraft.getInstance().hasShiftDown();
    }

    @Override
    public boolean isClientControlDown() {
        return Minecraft.getInstance().hasControlDown();
    }

    @Override
    public void playSound(Level level, BlockPos pos, SoundEvent sound) {
        if (!level.isClientSide()) {
            level.playSound(null, pos, sound, SoundSource.BLOCKS, 0.7f, 1.1f);
        }
    }

    @Override
    public Level getPlayerLevel(ServerPlayer player) {
        return player.level();
    }

    @Override
    public MinecraftServer getServer(ServerPlayer player) {
        return player.level().getServer();
    }

    @Override
    public void sendActionBar(ServerPlayer player, net.minecraft.network.chat.Component message) {
        player.sendSystemMessage(message);
    }

    @Override
    public String getDimensionId(Level level) {
        return level.dimension().identifier().toString();
    }

    @Override
    public ServerLevel getServerLevel(MinecraftServer server, String dimensionId) {
        Identifier id = Identifier.tryParse(dimensionId);
        if (id == null) return null;
        return server.getLevel(ResourceKey.create(Registries.DIMENSION, id));
    }

    @Override
    public String getItemId(ItemStack stack) {
        return BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
    }

    @Override
    public ItemStack resolveItemStack(String itemId) {
        if (itemId == null || itemId.isBlank() || itemId.startsWith("#")) return ItemStack.EMPTY;
        Identifier id = Identifier.tryParse(itemId.trim());
        if (id == null) return ItemStack.EMPTY;
        Item item = BuiltInRegistries.ITEM.getValue(id);
        return item == net.minecraft.world.item.Items.AIR ? ItemStack.EMPTY : new ItemStack(item);
    }

    @Override
    public Set<String> getItemTags(ItemStack stack) {
        return stack.tags().map(t -> t.location().toString()).collect(Collectors.toSet());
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

    private static final SavedDataType<TetherSavedDataV26> SAVED_DATA_TYPE = new SavedDataType<>(
            Identifier.fromNamespaceAndPath(BarelyTetheredMod.MOD_ID, "data"),
            TetherSavedDataV26::new,
            com.mojang.serialization.codecs.RecordCodecBuilder.create(i -> i.group(
                    Codec.STRING.optionalFieldOf("json", "").forGetter(d -> ""),
                    Codec.STRING.listOf().optionalFieldOf("json_parts", java.util.List.of()).forGetter(TetherSavedDataV26::toParts)
            ).apply(i, (old, parts) -> TetherSavedDataV26.fromJson(parts.isEmpty() ? old : String.join("", parts)))),
            null
    );

    @Override
    public TetherWorldSavedData getOrCreateSavedData(MinecraftServer server) {
        TetherSavedDataV26 saved = server.overworld().getDataStorage().computeIfAbsent(SAVED_DATA_TYPE);
        if (saved.fresh) {
            saved.takeFrom1211(server);
            saved.fresh = false;
        }
        return saved.inner();
    }

    private static final class TetherSavedDataV26 extends SavedData {
        private final TetherWorldSavedData inner = new TetherWorldSavedData();
        private boolean fresh = true;

        TetherSavedDataV26() {
            inner.setDirtyCallback(this::setDirty);
        }

        TetherWorldSavedData inner() {
            return inner;
        }

        java.util.List<String> toParts() {
            return inner.serializeParts();
        }

        static TetherSavedDataV26 fromJson(String json) {
            TetherSavedDataV26 data = new TetherSavedDataV26();
            data.inner.deserializeJson(json);
            data.fresh = false;
            return data;
        }

        /** Minecraft 26.1 looks for saved data in another place and leaves the files of mods behind when it upgrades a world. */
        void takeFrom1211(MinecraftServer server) {
            java.nio.file.Path world = server.getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT);
            java.nio.file.Path file = world.resolve("data/barelytethered_data.dat");
            // a file of this version that exists but could not be read must not bring back the older tethers
            java.nio.file.Path current = world.resolve("dimensions/minecraft/overworld/data/" + BarelyTetheredMod.MOD_ID + "/data.dat");
            if (!java.nio.file.Files.exists(file) || java.nio.file.Files.exists(current)) {
                return;
            }
            try {
                var tag = net.minecraft.nbt.NbtIo.readCompressed(file, net.minecraft.nbt.NbtAccounter.unlimitedHeap()).getCompoundOrEmpty("data");
                StringBuilder json = new StringBuilder(tag.getStringOr("json", ""));
                tag.getListOrEmpty("json_parts").forEach(part -> json.append(part.asString().orElse("")));
                if (!inner.deserializeJson(json.toString())) {
                    throw new java.io.IOException("The tethers are not valid JSON");
                }
                setDirty();
            } catch (java.io.IOException | RuntimeException e) {
                setDirty(false); // saving without the tethers would hide the old file for good
                throw new IllegalStateException("Could not read the tethers in " + file, e);
            }
        }
    }
}
