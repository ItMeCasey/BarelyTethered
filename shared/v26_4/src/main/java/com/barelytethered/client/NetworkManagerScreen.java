package com.barelytethered.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.ItemStack;

public class NetworkManagerScreen extends AbstractV26NetworkManagerScreen {
    public NetworkManagerScreen(ItemStack cardStack) {
        super(cardStack);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        renderNetworks(graphics, -1, -1);
        super.extractRenderState(graphics);
    }
}
