package com.barelytethered.world;

import com.barelytethered.core.*;
import com.barelytethered.platform.BarelyTetheredRegistries;
import com.barelytethered.platform.PlatformBridge;
import com.barelytethered.platform.VersionBridge;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;

import java.util.List;

/**
 * Dev-only showcase builder (-Dbarelytethered.buildShowcase=true) that places a ready-to-test
 * tethering playground right in front of the player on join.
 */
public final class ShowcaseWorldBuilder {
    private ShowcaseWorldBuilder() {}

    public static void maybeBuild(ServerPlayer player) {
        if (!"true".equalsIgnoreCase(System.getProperty("barelytethered.buildShowcase"))) {
            return;
        }
        MinecraftServer server = VersionBridge.get().getServer(player);
        if (server == null) return;
        if (!(VersionBridge.get().getPlayerLevel(player) instanceof ServerLevel level)) return;

        TetherWorldSavedData data = VersionBridge.get().getOrCreateSavedData(server);
        if (!data.nodes().isEmpty()) {
            return;
        }

        BlockPos origin = player.blockPosition();
        String dim = VersionBridge.get().getDimensionId(level);

        // Clean 11x11 stone/smooth_stone platform at player feet - 1
        for (int dx = -4; dx <= 6; dx++) {
            for (int dz = -4; dz <= 6; dz++) {
                BlockPos floor = new BlockPos(origin.getX() + dx, origin.getY() - 1, origin.getZ() + dz);
                level.setBlockAndUpdate(floor, ((dx + dz) & 1) == 0 ? Blocks.SMOOTH_STONE.defaultBlockState() : Blocks.STONE_BRICKS.defaultBlockState());
                for (int dy = 0; dy <= 3; dy++) {
                    BlockPos air = new BlockPos(origin.getX() + dx, origin.getY() + dy, origin.getZ() + dz);
                    if (!air.equals(origin)) {
                        level.setBlockAndUpdate(air, Blocks.AIR.defaultBlockState());
                    }
                }
            }
        }

        TetherNetwork net = data.createNetwork("Showcase Net", player.getStringUUID(), player.getName().getString(), NetworkVisibility.PRIVATE);
        String netId = net != null ? net.id() : "";

        // 1. Source Chest (exports items) -> z + 3, x - 2
        BlockPos srcChestPos = new BlockPos(origin.getX() - 2, origin.getY(), origin.getZ() + 3);
        level.setBlockAndUpdate(srcChestPos, Blocks.CHEST.defaultBlockState());
        if (level.getBlockEntity(srcChestPos) instanceof ChestBlockEntity chest) {
            chest.setItem(0, new ItemStack(Items.IRON_INGOT, 64));
            chest.setItem(1, new ItemStack(Items.DIAMOND, 32));
            chest.setItem(2, new ItemStack(Items.COBBLESTONE, 64));
            chest.setItem(3, new ItemStack(Items.GOLD_INGOT, 32));
            chest.setChanged();
        }
        TetherNode srcNode = new TetherNode(dim, srcChestPos.getX(), srcChestPos.getY(), srcChestPos.getZ(), netId, player.getStringUUID());
        srcNode.setItemMode(TetherMode.EXPORT);
        srcNode.addUpgrade(TetherUpgradeType.SPEED);
        data.putNode(srcNode);

        // 2. Destination Chest (imports filtered items: Iron & Diamond) -> z + 3, x + 2
        BlockPos dstChestPos = new BlockPos(origin.getX() + 2, origin.getY(), origin.getZ() + 3);
        level.setBlockAndUpdate(dstChestPos, Blocks.CHEST.defaultBlockState());
        TetherNode dstNode = new TetherNode(dim, dstChestPos.getX(), dstChestPos.getY(), dstChestPos.getZ(), netId, player.getStringUUID());
        dstNode.setItemMode(TetherMode.IMPORT);
        dstNode.addUpgrade(TetherUpgradeType.FILTER);
        dstNode.setFilter(new TetherFilterConfig(true, false, List.of("minecraft:iron_ingot", "minecraft:diamond")));
        data.putNode(dstNode);

        // 3. Furnace (test normal click opens Furnace GUI, Card click opens Tether Settings) -> z + 3, x
        BlockPos furnacePos = new BlockPos(origin.getX(), origin.getY(), origin.getZ() + 3);
        level.setBlockAndUpdate(furnacePos, Blocks.FURNACE.defaultBlockState());
        TetherNode furnaceNode = new TetherNode(dim, furnacePos.getX(), furnacePos.getY(), furnacePos.getZ(), netId, player.getStringUUID());
        furnaceNode.setItemMode(TetherMode.BOTH);
        furnaceNode.setFace(TetherFace.UP);
        data.putNode(furnaceNode);

        // 4. Redstone-gated Chest + Lever -> z + 3, x + 4
        BlockPos rsChestPos = new BlockPos(origin.getX() + 4, origin.getY(), origin.getZ() + 3);
        level.setBlockAndUpdate(rsChestPos, Blocks.BARREL.defaultBlockState());
        level.setBlockAndUpdate(rsChestPos.above(), Blocks.LEVER.defaultBlockState());
        TetherNode rsNode = new TetherNode(dim, rsChestPos.getX(), rsChestPos.getY(), rsChestPos.getZ(), netId, player.getStringUUID());
        rsNode.setItemMode(TetherMode.IMPORT);
        rsNode.setRedstoneCondition(RedstoneCondition.HIGH);
        rsNode.setRedstoneChannel(1);
        data.putNode(rsNode);

        // Give player full Barely Tethered kit on hotbar
        ItemStack card = new ItemStack(BarelyTetheredRegistries.TETHER_CARD.get());
        VersionBridge.get().setCustomString(card, "network_id", netId);
        player.getInventory().setItem(0, card);
        player.getInventory().setItem(1, new ItemStack(BarelyTetheredRegistries.DIMENSIONAL_UPGRADE.get(), 4));
        player.getInventory().setItem(2, new ItemStack(BarelyTetheredRegistries.SPEED_UPGRADE.get(), 4));
        player.getInventory().setItem(3, new ItemStack(BarelyTetheredRegistries.FILTER_UPGRADE.get(), 4));
        player.getInventory().setItem(4, new ItemStack(BarelyTetheredRegistries.CHUNK_LOADER_UPGRADE.get(), 4));
        player.getInventory().setItem(5, new ItemStack(Items.CHEST, 8));
        player.getInventory().setItem(6, new ItemStack(Items.FURNACE, 4));
        player.getInventory().setItem(7, new ItemStack(Items.LEVER, 4));

        PlatformBridge.get().broadcastSyncToAll(server, data.toSyncPayload());
        VersionBridge.get().sendActionBar(player, Component.literal("Barely Tethered Showcase ready! Right-click framed blocks with your Tethering Card."));
    }
}
