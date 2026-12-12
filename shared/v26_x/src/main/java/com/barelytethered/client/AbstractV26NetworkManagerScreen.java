package com.barelytethered.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

public abstract class AbstractV26NetworkManagerScreen extends Screen {
    protected final NetworkManagerGuiLogic logic;

    protected AbstractV26NetworkManagerScreen(ItemStack cardStack) {
        super(Component.literal("Tether Networks"));
        Minecraft mc = Minecraft.getInstance();
        String uuid = mc.player != null ? mc.player.getStringUUID() : "";
        boolean mainHand = mc.player == null || mc.player.getItemInHand(InteractionHand.MAIN_HAND) == cardStack;
        this.logic = new NetworkManagerGuiLogic(cardStack, uuid, mainHand);
    }

    protected void renderNetworks(GuiGraphicsExtractor graphics) {
        logic.render(new GuiPainter() {
            @Override
            public void fill(int x1, int y1, int x2, int y2, int color) {
                graphics.fill(x1, y1, x2, y2, color);
            }

            @Override
            public void drawString(Font font, String text, int x, int y, int color) {
                graphics.text(font, text, x, y, color, false);
            }

            @Override
            public void drawCenteredString(Font font, String text, int centerX, int y, int color) {
                graphics.centeredText(font, text, centerX, y, color);
            }

            @Override
            public void renderFakeItem(net.minecraft.world.item.ItemStack stack, int x, int y) {
                graphics.fakeItem(stack, x, y);
            }
        }, this.font, this.width, this.height);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean isDoubleClick) {
        if (event.button() == 0 && logic.mouseClicked(event.x(), event.y(), this.width, this.height)) {
            return true;
        }
        return super.mouseClicked(event, isDoubleClick);
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        if (logic.charTyped((char) event.codepoint())) {
            return true;
        }
        return super.charTyped(event);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (logic.keyPressed(event.key())) {
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
