package com.barelytethered.item;

import com.barelytethered.client.ClientTetherCache;
import com.barelytethered.platform.PlatformBridge;
import com.barelytethered.platform.VersionBridge;
import com.barelytethered.world.TetherServerHandlers;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/**
 * Shared base for the Tethering Card.
 * - Right-click tethered block: opens Tether Settings GUI.
 * - Shift+Right-click untethered block (carrying Tether Frame): attaches frame & syncs.
 * - Right-click in air: opens Network Manager GUI.
 */
public abstract class AbstractTetherCardItem extends Item {
    protected AbstractTetherCardItem(Properties properties) {
        super(VersionBridge.get().withItemId(properties.stacksTo(1), "tether_card"));
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        String dim = VersionBridge.get().getDimensionId(level);
        if (level.isClientSide()) {
            if (context.getPlayer() != null && context.getPlayer().isShiftKeyDown()) {
                return InteractionResult.SUCCESS;
            }
            if (ClientTetherCache.getNode(dim, pos) != null) {
                PlatformBridge.get().openTetherSettingsScreen(pos, dim);
                return InteractionResult.SUCCESS;
            }
            return InteractionResult.PASS;
        }
        if (context.getPlayer() instanceof ServerPlayer player && level instanceof ServerLevel serverLevel) {
            return TetherServerHandlers.onRightClickBlock(player, serverLevel, pos, context.getHand(), context.getItemInHand());
        }
        return InteractionResult.PASS;
    }

    protected void handleAirUse(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide()) {
            PlatformBridge.get().openNetworkManagerScreen(player.getItemInHand(hand));
        }
    }
}
