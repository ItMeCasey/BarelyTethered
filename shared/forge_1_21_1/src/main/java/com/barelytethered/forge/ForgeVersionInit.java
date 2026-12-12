package com.barelytethered.forge;

import com.barelytethered.BarelyTetheredMod;
import com.barelytethered.client.ClientTetherCache;
import com.barelytethered.client.NetworkManagerScreen;
import com.barelytethered.client.TetherFrameRenderer121;
import com.barelytethered.client.TetherSettingsScreen;
import com.barelytethered.network.TetherPayloads;
import com.barelytethered.platform.VersionBridge;
import com.barelytethered.platform.VersionBridgeImpl;
import com.barelytethered.world.TetherServerHandlers;
import com.barelytethered.world.TetherTransferEngine;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.SimpleChannel;
import net.minecraftforge.registries.DeferredRegister;

import java.util.function.Consumer;
import java.util.function.Supplier;

public final class ForgeVersionInit {
    private static SimpleChannel channel;

    private ForgeVersionInit() {}

    public static void init() {
        VersionBridge.Holder.init(new VersionBridgeImpl());
    }

    public static void registerAll(FMLJavaModLoadingContext context, DeferredRegister<?>... registers) {
        var bus = context.getModEventBus();
        for (DeferredRegister<?> register : registers) {
            register.register(bus);
        }
    }

    public static void registerCreativeTab(FMLJavaModLoadingContext context, String path, Supplier<ItemStack> icon, Consumer<Consumer<ItemLike>> items) {
        DeferredRegister<CreativeModeTab> tabs = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, BarelyTetheredMod.MOD_ID);
        tabs.register(path, () -> CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.barelytethered"))
                .icon(icon)
                .displayItems((params, output) -> items.accept(output::accept))
                .build());
        tabs.register(context.getModEventBus());
    }

    public static void initNetworking() {
        channel = ChannelBuilder.named(ResourceLocation.fromNamespaceAndPath(BarelyTetheredMod.MOD_ID, "main"))
                .networkProtocolVersion(1)
                .simpleChannel();
        channel.messageBuilder(TetherPayloads.SyncPacket.class, 0)
                .encoder((p, buf) -> p.data().write(buf))
                .decoder(buf -> new TetherPayloads.SyncPacket(com.barelytethered.network.TetherSyncPayload.read(buf)))
                .consumerMainThread((p, ctx) -> ClientTetherCache.applySync(p.data()))
                .add();
        channel.messageBuilder(TetherPayloads.NodeUpdatePacket.class, 1)
                .encoder((p, buf) -> p.data().write(buf))
                .decoder(buf -> new TetherPayloads.NodeUpdatePacket(com.barelytethered.network.TetherNodeUpdatePayload.read(buf)))
                .consumerMainThread((p, ctx) -> {
                    ServerPlayer sp = ctx.getSender();
                    if (sp != null) TetherServerHandlers.handleNodeUpdate(sp, p.data());
                })
                .add();
        channel.messageBuilder(TetherPayloads.NetworkActionPacket.class, 2)
                .encoder((p, buf) -> p.data().write(buf))
                .decoder(buf -> new TetherPayloads.NetworkActionPacket(com.barelytethered.network.NetworkActionPayload.read(buf)))
                .consumerMainThread((p, ctx) -> {
                    ServerPlayer sp = ctx.getSender();
                    if (sp != null) TetherServerHandlers.handleNetworkAction(sp, p.data());
                })
                .add();
    }

    public static void initEvents(FMLJavaModLoadingContext context) {
        context.getModEventBus().addListener((ModConfigEvent.Loading e) -> {
            if (e.getConfig().getSpec() == BarelyTetheredForgeConfig.SPEC) BarelyTetheredForgeConfig.bake();
        });
        context.getModEventBus().addListener((ModConfigEvent.Reloading e) -> {
            if (e.getConfig().getSpec() == BarelyTetheredForgeConfig.SPEC) BarelyTetheredForgeConfig.bake();
        });
        MinecraftForge.EVENT_BUS.addListener((TickEvent.ServerTickEvent.Post e) ->
                TetherTransferEngine.onServerTick(e.getServer()));
        MinecraftForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedInEvent e) -> {
            if (e.getEntity() instanceof ServerPlayer sp) TetherServerHandlers.onPlayerJoin(sp);
        });
        MinecraftForge.EVENT_BUS.addListener((BlockEvent.BreakEvent e) -> {
            if (!e.isCanceled() && e.getLevel() instanceof ServerLevel sl) {
                TetherServerHandlers.onBlockBroken(sl, e.getPos());
            }
        });
        MinecraftForge.EVENT_BUS.addListener((PlayerInteractEvent.RightClickBlock e) -> {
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
    }

    public static void initClient() {
        if (FMLEnvironment.dist == Dist.CLIENT) {
            MinecraftForge.EVENT_BUS.addListener((RenderLevelStageEvent e) -> {
                if (e.getStage() == RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) {
                    TetherFrameRenderer121.render(new PoseStack(), e.getCamera());
                }
            });
            MinecraftForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut e) ->
                    ClientTetherCache.clear());
        }
    }

    public static void sendToPlayer(ServerPlayer player, Object pkt) {
        if (channel != null) channel.send(pkt, PacketDistributor.PLAYER.with(player));
    }

    public static void sendToAll(Object pkt) {
        if (channel != null) channel.send(pkt, PacketDistributor.ALL.noArg());
    }

    public static void sendToServer(Object pkt) {
        if (channel != null) channel.send(pkt, PacketDistributor.SERVER.noArg());
    }

    public static void openTetherSettingsScreen(BlockPos pos, String dimensionId) {
        Minecraft.getInstance().setScreen(new TetherSettingsScreen(pos, dimensionId));
    }

    public static void openNetworkManagerScreen(ItemStack cardStack) {
        Minecraft.getInstance().setScreen(new NetworkManagerScreen(cardStack));
    }
}
