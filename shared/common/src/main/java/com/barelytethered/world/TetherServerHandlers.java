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
            dropTetherAndUpgrades(level, pos, removed);
            PlatformBridge.get().broadcastSyncToAll(server, data.toSyncPayload());
        }
    }

    public static InteractionResult onRightClickBlock(ServerPlayer player, ServerLevel level, BlockPos pos,
                                                      InteractionHand hand, ItemStack held) {
        if (held.isEmpty()) {
            return InteractionResult.PASS;
        }
        MinecraftServer server = level.getServer();
        if (server == null) {
            return InteractionResult.PASS;
        }
        String dim = VersionBridge.get().getDimensionId(level);
        TetherWorldSavedData data = VersionBridge.get().getOrCreateSavedData(server);
        TetherNode existing = data.getNode(dim, pos);

        // 1. Holding Tether Frame
        if (held.is(BarelyTetheredRegistries.TETHER_FRAME.get())) {
            if (existing == null) {
                TetherNetwork net = resolveSelectedOrDefaultNetwork(player, held, data);
                TetherNode node = new TetherNode(dim, pos.getX(), pos.getY(), pos.getZ(),
                        net != null ? net.id() : "", player.getStringUUID());
                data.putNode(node);
                if (!player.isCreative()) {
                    held.shrink(1);
                }
                VersionBridge.get().playSound(level, pos, SoundEvents.EXPERIENCE_ORB_PICKUP);
                PlatformBridge.get().broadcastSyncToAll(server, data.toSyncPayload());
                VersionBridge.get().sendActionBar(player, Component.translatable("message.barelytethered.tether_attached",
                        net != null ? net.name() : "None"));
                return InteractionResult.SUCCESS;
            } else if (player.isShiftKeyDown()) {
                TetherNode removed = data.removeNode(dim, pos);
                if (removed != null) {
                    dropTetherAndUpgrades(level, pos, removed);
                    VersionBridge.get().playSound(level, pos, SoundEvents.EXPERIENCE_ORB_PICKUP);
                    PlatformBridge.get().broadcastSyncToAll(server, data.toSyncPayload());
                    VersionBridge.get().sendActionBar(player, Component.translatable("message.barelytethered.tether_removed"));
                    return InteractionResult.SUCCESS;
                }
            } else {
                VersionBridge.get().sendActionBar(player, Component.translatable("message.barelytethered.already_tethered"));
                return InteractionResult.SUCCESS;
            }
        }

        // 2. Holding an Upgrade item -> install directly into an existing tether frame
        TetherUpgradeType upgradeType = upgradeForItem(held);
        if (upgradeType != null) {
            if (existing != null) {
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

        // 3. Holding Tethering Card
        if (held.is(BarelyTetheredRegistries.TETHER_CARD.get())) {
            if (existing == null && player.isShiftKeyDown()) {
                // Shift+Right-Click with Tethering Card consumes a Tether Frame from inventory to attach!
                int frameSlot = findTetherFrameSlot(player);
                if (frameSlot >= 0 || player.isCreative()) {
                    if (!player.isCreative() && frameSlot >= 0) {
                        player.getInventory().getItem(frameSlot).shrink(1);
                    }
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
                VersionBridge.get().sendActionBar(player, Component.translatable("message.barelytethered.need_tether_frame"));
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
        if (payload.removeTether()) {
            data.removeNode(payload.dimension(), payload.pos());
            if (level != null) {
                dropTetherAndUpgrades(level, payload.pos(), node);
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
                TetherNetwork created = data.createNetwork(payload.textArg(), playerUuid, playerName, NetworkVisibility.PRIVATE);
                if (created != null) {
                    setCardNetwork(player, payload.mainHand(), created.id());
                }
            }
            case RENAME -> {
                TetherNetwork net = data.networks().get(payload.networkId());
                if (net != null && net.ownerUuid().equals(playerUuid)) {
                    net.setName(payload.textArg());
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
                    String memberId = target != null ? target.getStringUUID() : payload.textArg().trim();
                    net.addTeamMember(memberId);
                    data.markDirty();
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
        // Check offhand/mainhand Tethering Card if holding Frame
        ItemStack other = player.getOffhandItem();
        if (other.is(BarelyTetheredRegistries.TETHER_CARD.get())) {
            String cardNetId = VersionBridge.get().getCustomString(other, "network_id");
            if (cardNetId != null && !cardNetId.isEmpty()) {
                TetherNetwork net = data.networks().get(cardNetId);
                if (net != null && TetherLogic.canAccess(net, player.getStringUUID())) {
                    return net;
                }
            }
        }
        return data.getOrCreateDefaultNetwork(player.getStringUUID(), player.getName().getString());
    }

    private static int findTetherFrameSlot(ServerPlayer player) {
        Item frame = BarelyTetheredRegistries.TETHER_FRAME.get();
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            if (player.getInventory().getItem(i).is(frame)) {
                return i;
            }
        }
        return -1;
    }

    private static void dropTetherAndUpgrades(ServerLevel level, BlockPos pos, TetherNode node) {
        spawnDrop(level, pos, new ItemStack(BarelyTetheredRegistries.TETHER_FRAME.get()));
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
