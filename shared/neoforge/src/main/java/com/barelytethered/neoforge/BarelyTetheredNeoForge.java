package com.barelytethered.neoforge;

import com.barelytethered.BarelyTetheredMod;
import com.barelytethered.core.TetherUpgradeType;
import com.barelytethered.item.TetherCardItem;
import com.barelytethered.item.TetherUpgradeItem;
import com.barelytethered.network.TetherPayloads;
import com.barelytethered.platform.BarelyTetheredRegistries;
import com.barelytethered.platform.PlatformBridge;
import com.barelytethered.world.TetherServerHandlers;
import com.barelytethered.world.TetherTransferEngine;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(BarelyTetheredMod.MOD_ID)
public class BarelyTetheredNeoForge {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(BarelyTetheredMod.MOD_ID);
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, BarelyTetheredMod.MOD_ID);

    public static final DeferredItem<Item> TETHER_CARD = ITEMS.register("tether_card",
            () -> new TetherCardItem(new Item.Properties()));
    public static final DeferredItem<Item> DIMENSIONAL_UPGRADE = ITEMS.register("dimensional_upgrade",
            () -> new TetherUpgradeItem(new Item.Properties(), TetherUpgradeType.DIMENSIONAL));
    public static final DeferredItem<Item> SPEED_UPGRADE = ITEMS.register("speed_upgrade",
            () -> new TetherUpgradeItem(new Item.Properties(), TetherUpgradeType.SPEED));
    public static final DeferredItem<Item> FILTER_UPGRADE = ITEMS.register("filter_upgrade",
            () -> new TetherUpgradeItem(new Item.Properties(), TetherUpgradeType.FILTER));
    public static final DeferredItem<Item> CHUNK_LOADER_UPGRADE = ITEMS.register("chunk_loader_upgrade",
            () -> new TetherUpgradeItem(new Item.Properties(), TetherUpgradeType.CHUNK_LOADER));

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB = TABS.register("main",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.barelytethered"))
                    .icon(() -> new ItemStack(TETHER_CARD.get()))
                    .displayItems((params, output) -> {
                        output.accept(TETHER_CARD.get());
                        output.accept(DIMENSIONAL_UPGRADE.get());
                        output.accept(SPEED_UPGRADE.get());
                        output.accept(FILTER_UPGRADE.get());
                        output.accept(CHUNK_LOADER_UPGRADE.get());
                    })
                    .build());

    public BarelyTetheredNeoForge(IEventBus modEventBus, ModContainer modContainer) {
        NeoForgeVersionInit.init();
        PlatformBridge.Holder.init(new NeoForgePlatformBridge());

        BarelyTetheredRegistries.TETHER_CARD = TETHER_CARD;
        BarelyTetheredRegistries.DIMENSIONAL_UPGRADE = DIMENSIONAL_UPGRADE;
        BarelyTetheredRegistries.SPEED_UPGRADE = SPEED_UPGRADE;
        BarelyTetheredRegistries.FILTER_UPGRADE = FILTER_UPGRADE;
        BarelyTetheredRegistries.CHUNK_LOADER_UPGRADE = CHUNK_LOADER_UPGRADE;
        BarelyTetheredRegistries.CREATIVE_TAB = TAB;

        ITEMS.register(modEventBus);
        TABS.register(modEventBus);

        ModConfig.Type configType;
        try {
            configType = ModConfig.Type.valueOf("SYNCED");
        } catch (IllegalArgumentException ex) {
            configType = ModConfig.Type.valueOf("COMMON");
        }
        modContainer.registerConfig(configType, BarelyTetheredNeoForgeConfig.SPEC);
        modEventBus.addListener((ModConfigEvent.Loading e) -> {
            if (e.getConfig().getSpec() == BarelyTetheredNeoForgeConfig.SPEC) {
                BarelyTetheredNeoForgeConfig.bake();
            }
        });
        modEventBus.addListener((ModConfigEvent.Reloading e) -> {
            if (e.getConfig().getSpec() == BarelyTetheredNeoForgeConfig.SPEC) {
                BarelyTetheredNeoForgeConfig.bake();
            }
        });

        modEventBus.addListener(this::registerPayloads);

        NeoForge.EVENT_BUS.addListener((ServerTickEvent.Post e) ->
                TetherTransferEngine.onServerTick(e.getServer()));
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedInEvent e) -> {
            if (e.getEntity() instanceof ServerPlayer sp) {
                TetherServerHandlers.onPlayerJoin(sp);
            }
        });
        NeoForge.EVENT_BUS.addListener((PlayerInteractEvent.RightClickBlock e) -> {
            if (e.getLevel().isClientSide()) {
                InteractionResult res = com.barelytethered.client.TetherClientHandlers.onRightClickBlock(
                        e.getEntity(), e.getLevel(), e.getPos(), e.getItemStack());
                if (res != InteractionResult.PASS) {
                    e.setCanceled(true);
                    e.setCancellationResult(res);
                }
            } else if (e.getEntity() instanceof ServerPlayer sp && e.getLevel() instanceof ServerLevel sl) {
                InteractionResult res = TetherServerHandlers.onRightClickBlock(
                        sp, sl, e.getPos(), e.getHand(), e.getItemStack());
                if (res != InteractionResult.PASS) {
                    e.setCanceled(true);
                    e.setCancellationResult(res);
                }
            }
        });

        NeoForgeVersionInit.initCommonEvents();
        NeoForgeVersionInit.initClient(modEventBus);
    }

    private void registerPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToClient(
                TetherPayloads.SyncPacket.TYPE,
                TetherPayloads.SyncPacket.STREAM_CODEC,
                (pkt, ctx) -> ctx.enqueueWork(() -> com.barelytethered.client.ClientTetherCache.applySync(pkt.data()))
        );
        registrar.playToServer(
                TetherPayloads.NodeUpdatePacket.TYPE,
                TetherPayloads.NodeUpdatePacket.STREAM_CODEC,
                (pkt, ctx) -> ctx.enqueueWork(() -> {
                    if (ctx.player() instanceof ServerPlayer sp) {
                        TetherServerHandlers.handleNodeUpdate(sp, pkt.data());
                    }
                })
        );
        registrar.playToServer(
                TetherPayloads.NetworkActionPacket.TYPE,
                TetherPayloads.NetworkActionPacket.STREAM_CODEC,
                (pkt, ctx) -> ctx.enqueueWork(() -> {
                    if (ctx.player() instanceof ServerPlayer sp) {
                        TetherServerHandlers.handleNetworkAction(sp, pkt.data());
                    }
                })
        );
    }
}
