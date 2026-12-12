package com.barelytethered.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.BlockPos;

public class TetherSettingsScreen extends AbstractV26TetherSettingsScreen {
    public TetherSettingsScreen(BlockPos pos, String dimension) {
        super(pos, dimension);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        renderTether(graphics, -1, -1);
        super.extractRenderState(graphics);
        renderUpgradeIcons(graphics);
    }
}
