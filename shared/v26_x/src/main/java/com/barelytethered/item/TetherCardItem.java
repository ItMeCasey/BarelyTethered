package com.barelytethered.item;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class TetherCardItem extends AbstractTetherCardItem {
    public TetherCardItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        handleAirUse(level, player, hand);
        return InteractionResult.SUCCESS;
    }
}
