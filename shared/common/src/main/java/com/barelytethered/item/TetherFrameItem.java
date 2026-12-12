package com.barelytethered.item;

import com.barelytethered.platform.VersionBridge;
import com.barelytethered.world.TetherServerHandlers;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;

/**
 * Craftable Tether Frame overlay item. Right-clicking any block attaches a glowing tether frame overlay.
 */
public class TetherFrameItem extends Item {
    public TetherFrameItem(Properties properties) {
        super(VersionBridge.get().withItemId(properties, "tether_frame"));
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (context.getLevel().isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        if (context.getPlayer() instanceof ServerPlayer player && context.getLevel() instanceof ServerLevel serverLevel) {
            return TetherServerHandlers.onRightClickBlock(
                    player, serverLevel, context.getClickedPos(), context.getHand(), context.getItemInHand());
        }
        return InteractionResult.PASS;
    }
}
