package com.barelytethered.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.BlockPos;

public class TetherSettingsScreen extends AbstractV26TetherSettingsScreen {
    public TetherSettingsScreen(BlockPos pos, String dimension) {
        super(pos, dimension);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        renderTether(graphics);
    }
}
