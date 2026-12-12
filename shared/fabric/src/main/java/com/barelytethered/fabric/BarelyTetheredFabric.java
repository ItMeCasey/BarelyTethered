package com.barelytethered.fabric;

import com.barelytethered.core.TetherUpgradeType;
import com.barelytethered.item.TetherCardItem;
import com.barelytethered.item.TetherFrameItem;
import com.barelytethered.item.TetherUpgradeItem;
import com.barelytethered.platform.BarelyTetheredRegistries;
import com.barelytethered.platform.PlatformBridge;
import com.barelytethered.world.TetherServerHandlers;
import com.barelytethered.world.TetherTransferEngine;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class BarelyTetheredFabric implements ModInitializer {

    @Override
    public void onInitialize() {
        FabricVersionInit.init();
        PlatformBridge.Holder.init(new FabricPlatformBridge());
        BarelyTetheredFabricConfig.load();

        Item frame = FabricVersionInit.registerItem("tether_frame", new TetherFrameItem(new Item.Properties()));
        Item card = FabricVersionInit.registerItem("tether_card", new TetherCardItem(new Item.Properties()));
        Item dimUpg = FabricVersionInit.registerItem("dimensional_upgrade",
                new TetherUpgradeItem(new Item.Properties(), TetherUpgradeType.DIMENSIONAL));
        Item spdUpg = FabricVersionInit.registerItem("speed_upgrade",
                new TetherUpgradeItem(new Item.Properties(), TetherUpgradeType.SPEED));
        Item fltUpg = FabricVersionInit.registerItem("filter_upgrade",
                new TetherUpgradeItem(new Item.Properties(), TetherUpgradeType.FILTER));
        Item chkUpg = FabricVersionInit.registerItem("chunk_loader_upgrade",
                new TetherUpgradeItem(new Item.Properties(), TetherUpgradeType.CHUNK_LOADER));

        BarelyTetheredRegistries.TETHER_FRAME = () -> frame;
        BarelyTetheredRegistries.TETHER_CARD = () -> card;
        BarelyTetheredRegistries.DIMENSIONAL_UPGRADE = () -> dimUpg;
        BarelyTetheredRegistries.SPEED_UPGRADE = () -> spdUpg;
        BarelyTetheredRegistries.FILTER_UPGRADE = () -> fltUpg;
        BarelyTetheredRegistries.CHUNK_LOADER_UPGRADE = () -> chkUpg;

        FabricVersionInit.registerCreativeTab("main", () -> new ItemStack(frame), output -> {
            output.accept(frame);
            output.accept(card);
            output.accept(dimUpg);
            output.accept(spdUpg);
            output.accept(fltUpg);
            output.accept(chkUpg);
        });

        FabricVersionInit.initNetworking();

        ServerTickEvents.END_SERVER_TICK.register(TetherTransferEngine::onServerTick);
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) ->
                TetherServerHandlers.onPlayerJoin(handler.player));
        PlayerBlockBreakEvents.AFTER.register((level, player, pos, state, blockEntity) -> {
            if (level instanceof ServerLevel sl) {
                TetherServerHandlers.onBlockBroken(sl, pos);
            }
        });
        UseBlockCallback.EVENT.register((player, level, hand, hitResult) -> {
            if (player instanceof ServerPlayer sp && level instanceof ServerLevel sl) {
                return TetherServerHandlers.onRightClickBlock(
                        sp, sl, hitResult.getBlockPos(), hand, player.getItemInHand(hand));
            }
            return InteractionResult.PASS;
        });
    }
}
