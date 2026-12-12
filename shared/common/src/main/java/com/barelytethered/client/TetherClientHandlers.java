package com.barelytethered.client;

import com.barelytethered.platform.BarelyTetheredRegistries;
import com.barelytethered.platform.PlatformBridge;
import com.barelytethered.platform.VersionBridge;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Client-side block interaction handler so Tethering Card clicks bypass machine GUIs (chests, furnaces, etc.).
 */
public final class TetherClientHandlers {
    private TetherClientHandlers() {}

    public static InteractionResult onRightClickBlock(Player player, Level level, BlockPos pos, ItemStack held) {
        if (!level.isClientSide() || held.isEmpty()) {
            return InteractionResult.PASS;
        }
        if (held.is(BarelyTetheredRegistries.TETHER_CARD.get())) {
            String dim = VersionBridge.get().getDimensionId(level);
            if (ClientTetherCache.getNode(dim, pos) != null) {
                PlatformBridge.get().openTetherSettingsScreen(pos, dim);
                return InteractionResult.SUCCESS;
            }
            if (player.isShiftKeyDown()) {
                return InteractionResult.SUCCESS;
            }
        }
        return InteractionResult.PASS;
    }
}
