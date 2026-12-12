package com.barelytethered.fabric;

import com.barelytethered.BarelyTetheredMod;
import com.barelytethered.client.ClientGuiHelper;
import com.barelytethered.client.ClientTetherCache;
import com.barelytethered.client.TetherFrameRenderer26;
import com.barelytethered.network.TetherPayloads;
import com.barelytethered.platform.VersionBridge;
import com.barelytethered.platform.VersionBridgeImpl;
import com.barelytethered.world.TetherServerHandlers;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

import java.util.function.Consumer;
import java.util.function.Supplier;

public final class FabricVersionInit {
    private FabricVersionInit() {}

    public static void init() {
        VersionBridge.Holder.init(new VersionBridgeImpl());
    }

    public static Item registerItem(String path, Item item) {
        return Registry.register(BuiltInRegistries.ITEM,
                Identifier.fromNamespaceAndPath(BarelyTetheredMod.MOD_ID, path), item);
    }

    public static void registerCreativeTab(String path, Supplier<ItemStack> icon, Consumer<Consumer<ItemLike>> items) {
        CreativeModeTab tab = FabricCreativeModeTab.builder()
                .title(Component.translatable("itemGroup.barelytethered"))
                .icon(icon)
                .displayItems((params, output) -> items.accept(output::accept))
                .build();
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB,
                Identifier.fromNamespaceAndPath(BarelyTetheredMod.MOD_ID, path), tab);
    }

    public static void initNetworking() {
        PayloadTypeRegistry.clientboundPlay().register(TetherPayloads.SyncPacket.TYPE, TetherPayloads.SyncPacket.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(TetherPayloads.NodeUpdatePacket.TYPE, TetherPayloads.NodeUpdatePacket.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(TetherPayloads.NetworkActionPacket.TYPE, TetherPayloads.NetworkActionPacket.STREAM_CODEC);

        ServerPlayNetworking.registerGlobalReceiver(TetherPayloads.NodeUpdatePacket.TYPE, (pkt, ctx) ->
                ctx.server().execute(() -> TetherServerHandlers.handleNodeUpdate(ctx.player(), pkt.data())));
        ServerPlayNetworking.registerGlobalReceiver(TetherPayloads.NetworkActionPacket.TYPE, (pkt, ctx) ->
                ctx.server().execute(() -> TetherServerHandlers.handleNetworkAction(ctx.player(), pkt.data())));
    }

    public static void initClient() {
        ClientPlayNetworking.registerGlobalReceiver(TetherPayloads.SyncPacket.TYPE, (pkt, ctx) ->
                ctx.client().execute(() -> ClientTetherCache.applySync(pkt.data())));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> ClientTetherCache.clear());
        LevelRenderEvents.AFTER_TRANSLUCENT_TERRAIN.register(ctx ->
                TetherFrameRenderer26.render(ctx.poseStack()));
    }

    public static void sendToServer(CustomPacketPayload payload) {
        ClientPlayNetworking.send(payload);
    }

    public static void openTetherSettingsScreen(BlockPos pos, String dimensionId) {
        ClientGuiHelper.openTetherSettingsScreen(pos, dimensionId);
    }

    public static void openNetworkManagerScreen(ItemStack cardStack) {
        ClientGuiHelper.openNetworkManagerScreen(cardStack);
    }
}
