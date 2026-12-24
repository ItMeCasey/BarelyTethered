package com.barelytethered.world;

import com.barelytethered.core.*;
import com.barelytethered.network.NetworkActionPayload;
import com.barelytethered.network.TetherNodeUpdatePayload;
import com.barelytethered.platform.BarelyTetheredRegistries;
import com.barelytethered.platform.PlatformBridge;
import com.barelytethered.platform.VersionBridge;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Shared server-side handlers for block interactions, block breaking, node updates, and network actions.
 */
public final class TetherServerHandlers {
    private TetherServerHandlers() {}

    public static void onPlayerJoin(ServerPlayer player) {
        MinecraftServer server = VersionBridge.get().getServer(player);
        if (server == null) {
            return;
        }
        TetherWorldSavedData data = VersionBridge.get().getOrCreateSavedData(server);
        PlatformBridge.get().sendSyncToPlayer(player, data.toSyncPayload());
        ShowcaseWorldBuilder.maybeBuild(player);
    }

    private static final int MAX_TEAM_MEMBERS = 100;

    /** The screens keep names short; a modified client does not have to. */
    private static String limited(String text, int max) {
        return text.length() <= max ? text : text.substring(0, max);
    }

    /** Removes the tethers whose block is gone without a player breaking it: explosions, commands, other machines. */
    static void removeOrphans(MinecraftServer server, TetherWorldSavedData data) {
        boolean removed = false;
        for (TetherNode node : java.util.List.copyOf(data.nodes().values())) {
            ServerLevel level = VersionBridge.get().getServerLevel(server, node.dimension());
            BlockPos pos = new BlockPos(node.x(), node.y(), node.z());
            if (level != null && level.isLoaded(pos)) {
                var state = level.getBlockState(pos);
                if (state.isAir() || state.getBlock() instanceof net.minecraft.world.level.block.LiquidBlock) {
                    data.removeNode(node.dimension(), pos);
                    dropUpgrades(level, pos, node);
                    removed = true;
                }
            }
        }
        if (removed) {
            PlatformBridge.get().broadcastSyncToAll(server, data.toSyncPayload());
        }
    }

    public static void onBlockBroken(ServerLevel level, BlockPos pos) {
        MinecraftServer server = level.getServer();
        if (server == null) {
            return;
        }
        String dim = VersionBridge.get().getDimensionId(level);
        TetherWorldSavedData data = VersionBridge.get().getOrCreateSavedData(server);
        TetherNode removed = data.removeNode(dim, pos);
        if (removed != null) {
            dropUpgrades(level, pos, removed);
            PlatformBridge.get().broadcastSyncToAll(server, data.toSyncPayload());
        }
    }

    public static InteractionResult onRightClickBlock(ServerPlayer player, ServerLevel level, BlockPos pos,
                                                      InteractionHand hand, ItemStack held) {
        if (held.isEmpty()) {
            return InteractionResult.PASS;
        }
        MinecraftServer server = VersionBridge.get().getServer(player);
        if (server == null) {
            return InteractionResult.PASS;
        }
        String dim = VersionBridge.get().getDimensionId(level);
        TetherWorldSavedData data = VersionBridge.get().getOrCreateSavedData(server);
        TetherNode existing = data.getNode(dim, pos);

        // 1. Holding an Upgrade item + Shift+Right-Click -> install onto an existing tethered block
        TetherUpgradeType upgradeType = upgradeForItem(held);
        if (upgradeType != null) {
            if (existing != null && player.isShiftKeyDown()) {
                TetherNetwork net = data.networks().get(existing.networkId());
                if (net != null && !TetherLogic.canAccess(net, player.getStringUUID())) {
                    VersionBridge.get().sendActionBar(player, Component.translatable("message.barelytethered.no_access"));
                    return InteractionResult.FAIL;
                }
                if (existing.hasUpgrade(upgradeType)) {
                    VersionBridge.get().sendActionBar(player, Component.translatable("message.barelytethered.upgrade_already_installed"));
                    return InteractionResult.SUCCESS;
                }
                existing.addUpgrade(upgradeType);
                data.markDirty();
                if (!player.isCreative()) {
                    held.shrink(1);
                }
                VersionBridge.get().playSound(level, pos, SoundEvents.EXPERIENCE_ORB_PICKUP);
                PlatformBridge.get().broadcastSyncToAll(server, data.toSyncPayload());
                VersionBridge.get().sendActionBar(player, Component.translatable("message.barelytethered.upgrade_installed",
                        Component.translatable("item.barelytethered." + upgradeType.itemId())));
                return InteractionResult.SUCCESS;
            }
            return InteractionResult.PASS;
        }

        // 2. Holding Tethering Card:
        //    - Shift+Right-Click untethered block -> attach visual tether frame
        //    - Right-Click (or Shift+Right-Click) tethered block -> sync & let client open Tether Settings GUI
        //    (Detaching is only done via the GUI Detach button or breaking the host block.)
        if (held.is(BarelyTetheredRegistries.TETHER_CARD.get())) {
            if (existing == null && player.isShiftKeyDown()) {
                TetherNetwork net = resolveSelectedOrDefaultNetwork(player, held, data);
                TetherNode node = new TetherNode(dim, pos.getX(), pos.getY(), pos.getZ(),
                        net != null ? net.id() : "", player.getStringUUID());
                data.putNode(node);
                VersionBridge.get().playSound(level, pos, SoundEvents.EXPERIENCE_ORB_PICKUP);
                PlatformBridge.get().broadcastSyncToAll(server, data.toSyncPayload());
                VersionBridge.get().sendActionBar(player, Component.translatable("message.barelytethered.tether_attached",
                        net != null ? net.name() : "None"));
                return InteractionResult.SUCCESS;
            }
            if (existing != null) {
                PlatformBridge.get().sendSyncToPlayer(player, data.toSyncPayload());
                return InteractionResult.SUCCESS;
            }
            return InteractionResult.PASS;
        }

        // Any other item or empty hand -> pass through to machine's native GUI/action!
        return InteractionResult.PASS;
    }

    public static void handleNodeUpdate(ServerPlayer player, TetherNodeUpdatePayload payload) {
        MinecraftServer server = VersionBridge.get().getServer(player);
        if (server == null) {
            return;
        }
        TetherWorldSavedData data = VersionBridge.get().getOrCreateSavedData(server);
        TetherNode node = data.getNode(payload.dimension(), payload.pos());
        if (node == null) {
            return;
        }
        TetherNetwork currentNet = data.networks().get(node.networkId());
        if (currentNet != null && !TetherLogic.canAccess(currentNet, player.getStringUUID())) {
            return;
        }

        ServerLevel level = VersionBridge.get().getServerLevel(server, payload.dimension());
        double reach = player.blockInteractionRange() + 4.0;
        if (player.level() != level || player.getEyePosition().distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(payload.pos())) > reach * reach) {
            return;
        }
        if (payload.removeTether()) {
            data.removeNode(payload.dimension(), payload.pos());
            if (level != null) {
                dropUpgrades(level, payload.pos(), node);
            }
            PlatformBridge.get().broadcastSyncToAll(server, data.toSyncPayload());
            return;
        }

        if (payload.removeUpgradeId() != null && !payload.removeUpgradeId().isEmpty()) {
            TetherUpgradeType upg = TetherUpgradeType.fromId(payload.removeUpgradeId());
            if (upg != null && node.removeUpgrade(upg)) {
                giveOrDropItem(player, level, payload.pos(), new ItemStack(itemForUpgrade(upg)));
            }
        }

        if (!payload.networkId().isEmpty()) {
            TetherNetwork targetNet = data.networks().get(payload.networkId());
            if (targetNet != null && TetherLogic.canAccess(targetNet, player.getStringUUID())) {
                node.setNetworkId(payload.networkId());
            }
        }
        node.setFace(payload.face());
        node.setItemMode(payload.itemMode());
        node.setFluidMode(payload.fluidMode());
        node.setEnergyMode(payload.energyMode());
        node.setRedstoneMode(payload.redstoneMode());
        if (payload.sideModes() != null) {
            node.setSideModes(payload.sideModes());
        }
        node.setRedstoneCondition(payload.redstoneCondition());
        node.setRedstoneChannel(payload.redstoneChannel());
        node.setPriority(payload.priority());
        node.setActive(payload.active());
        node.setFilter(new TetherFilterConfig(payload.filterWhitelist(), payload.filterMatchNbt(), payload.filterEntries()));
        data.markDirty();
        PlatformBridge.get().broadcastSyncToAll(server, data.toSyncPayload());
    }

    public static void handleNetworkAction(ServerPlayer player, NetworkActionPayload payload) {
        MinecraftServer server = VersionBridge.get().getServer(player);
        if (server == null) {
            return;
        }
        TetherWorldSavedData data = VersionBridge.get().getOrCreateSavedData(server);
        String playerUuid = player.getStringUUID();
        String playerName = player.getName().getString();

        switch (payload.action()) {
            case CREATE -> {
                TetherNetwork created = data.createNetwork(limited(payload.textArg(), 32), playerUuid, playerName, NetworkVisibility.PRIVATE);
                if (created != null) {
                    setCardNetwork(player, payload.mainHand(), created.id());
                }
            }
            case RENAME -> {
                TetherNetwork net = data.networks().get(payload.networkId());
                if (net != null && net.ownerUuid().equals(playerUuid)) {
                    net.setName(limited(payload.textArg(), 32));
                    data.markDirty();
                }
            }
            case SET_VISIBILITY -> {
                TetherNetwork net = data.networks().get(payload.networkId());
                if (net != null && net.ownerUuid().equals(playerUuid)) {
                    NetworkVisibility[] vals = NetworkVisibility.values();
                    net.setVisibility(vals[Math.max(0, Math.min(vals.length - 1, payload.intArg()))]);
                    data.markDirty();
                }
            }
            case SET_COLOR -> {
                TetherNetwork net = data.networks().get(payload.networkId());
                if (net != null && net.ownerUuid().equals(playerUuid)) {
                    net.setColorRgb(payload.intArg());
                    data.markDirty();
                }
            }
            case DELETE -> {
                TetherNetwork net = data.networks().get(payload.networkId());
                if (net != null && net.ownerUuid().equals(playerUuid)) {
                    data.networks().remove(payload.networkId());
                    for (TetherNode node : data.nodes().values()) {
                        if (node.networkId().equals(payload.networkId())) {
                            node.setNetworkId("");
                        }
                    }
                    data.markDirty();
                }
            }
            case SELECT_ON_CARD -> {
                TetherNetwork net = data.networks().get(payload.networkId());
                if (net != null && TetherLogic.canAccess(net, playerUuid)) {
                    setCardNetwork(player, payload.mainHand(), net.id());
                }
            }
            case ADD_TEAM_MEMBER -> {
                TetherNetwork net = data.networks().get(payload.networkId());
                if (net != null && net.ownerUuid().equals(playerUuid)) {
                    ServerPlayer target = server.getPlayerList().getPlayerByName(payload.textArg());
                    String memberId = target != null ? target.getStringUUID() : limited(payload.textArg().trim(), 36);
                    if (!memberId.isEmpty() && net.teamMembers().size() < MAX_TEAM_MEMBERS) {
                        net.addTeamMember(memberId);
                        data.markDirty();
                    }
                }
            }
            case REMOVE_TEAM_MEMBER -> {
                TetherNetwork net = data.networks().get(payload.networkId());
                if (net != null && net.ownerUuid().equals(playerUuid)) {
                    net.removeTeamMember(payload.textArg());
                    data.markDirty();
                }
            }
        }
        PlatformBridge.get().broadcastSyncToAll(server, data.toSyncPayload());
    }

    private static void setCardNetwork(ServerPlayer player, boolean mainHand, String netId) {
        ItemStack stack = player.getItemInHand(mainHand ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND);
        if (stack.is(BarelyTetheredRegistries.TETHER_CARD.get())) {
            VersionBridge.get().setCustomString(stack, "network_id", netId);
        }
    }

    private static TetherNetwork resolveSelectedOrDefaultNetwork(ServerPlayer player, ItemStack stack, TetherWorldSavedData data) {
        String savedId = VersionBridge.get().getCustomString(stack, "network_id");
        if (savedId != null && !savedId.isEmpty()) {
            TetherNetwork net = data.networks().get(savedId);
            if (net != null && TetherLogic.canAccess(net, player.getStringUUID())) {
                return net;
            }
        }
        return data.getOrCreateDefaultNetwork(player.getStringUUID(), player.getName().getString());
    }

    private static void dropUpgrades(ServerLevel level, BlockPos pos, TetherNode node) {
        for (TetherUpgradeType upg : node.upgrades()) {
            spawnDrop(level, pos, new ItemStack(itemForUpgrade(upg)));
        }
    }

    private static void giveOrDropItem(ServerPlayer player, ServerLevel level, BlockPos pos, ItemStack stack) {
        if (!player.getInventory().add(stack) && level != null) {
            spawnDrop(level, pos, stack);
        }
    }

    private static void spawnDrop(ServerLevel level, BlockPos pos, ItemStack stack) {
        ItemEntity entity = new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, stack);
        level.addFreshEntity(entity);
    }

    public static TetherUpgradeType upgradeForItem(ItemStack stack) {
        if (stack.is(BarelyTetheredRegistries.DIMENSIONAL_UPGRADE.get())) return TetherUpgradeType.DIMENSIONAL;
        if (stack.is(BarelyTetheredRegistries.SPEED_UPGRADE.get())) return TetherUpgradeType.SPEED;
        if (stack.is(BarelyTetheredRegistries.FILTER_UPGRADE.get())) return TetherUpgradeType.FILTER;
        if (stack.is(BarelyTetheredRegistries.CHUNK_LOADER_UPGRADE.get())) return TetherUpgradeType.CHUNK_LOADER;
        return null;
    }

    public static Item itemForUpgrade(TetherUpgradeType type) {
        return switch (type) {
            case DIMENSIONAL -> BarelyTetheredRegistries.DIMENSIONAL_UPGRADE.get();
            case SPEED -> BarelyTetheredRegistries.SPEED_UPGRADE.get();
            case FILTER -> BarelyTetheredRegistries.FILTER_UPGRADE.get();
            case CHUNK_LOADER -> BarelyTetheredRegistries.CHUNK_LOADER_UPGRADE.get();
        };
    }
}
