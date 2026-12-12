package com.barelytethered.item;

import com.barelytethered.core.TetherUpgradeType;
import com.barelytethered.platform.VersionBridge;
import com.barelytethered.world.TetherServerHandlers;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;

/**
 * Upgrade module item (Dimensional, Speed, Filter, Chunk Loader) that can be applied to any tethered block.
 */
public class TetherUpgradeItem extends Item {
    private final TetherUpgradeType upgradeType;

    public TetherUpgradeItem(Properties properties, TetherUpgradeType upgradeType) {
        super(VersionBridge.get().withItemId(properties.stacksTo(16), upgradeType.itemId()));
        this.upgradeType = upgradeType;
    }

    public TetherUpgradeType upgradeType() {
        return upgradeType;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (context.getLevel().isClientSide()) {
            return (context.getPlayer() != null && context.getPlayer().isShiftKeyDown())
                    ? InteractionResult.SUCCESS
                    : InteractionResult.PASS;
        }
        if (context.getPlayer() instanceof ServerPlayer player && context.getLevel() instanceof ServerLevel serverLevel) {
            return TetherServerHandlers.onRightClickBlock(
                    player, serverLevel, context.getClickedPos(), context.getHand(), context.getItemInHand());
        }
        return InteractionResult.PASS;
    }
}
