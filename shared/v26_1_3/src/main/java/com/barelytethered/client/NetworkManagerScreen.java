package com.barelytethered.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.ItemStack;

public class NetworkManagerScreen extends AbstractV26NetworkManagerScreen {
    public NetworkManagerScreen(ItemStack cardStack) {
        super(cardStack);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        renderNetworks(graphics);
    }
}
