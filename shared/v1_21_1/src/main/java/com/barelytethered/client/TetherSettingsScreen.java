package com.barelytethered.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

public class TetherSettingsScreen extends Screen {
    private final TetherSettingsGuiLogic logic;

    public TetherSettingsScreen(BlockPos pos, String dimension) {
        super(Component.literal("Tether Settings"));
        Minecraft mc = Minecraft.getInstance();
        String uuid = mc.player != null ? mc.player.getStringUUID() : "";
        this.logic = new TetherSettingsGuiLogic(pos, dimension, uuid);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        logic.render(new GuiPainter() {
            @Override
            public void fill(int x1, int y1, int x2, int y2, int color) {
                graphics.fill(x1, y1, x2, y2, color);
            }

            @Override
            public void drawString(Font font, String text, int x, int y, int color) {
                graphics.drawString(font, text, x, y, color, false);
            }

            @Override
            public void drawCenteredString(Font font, String text, int centerX, int y, int color) {
                graphics.drawCenteredString(font, text, centerX, y, color);
            }

            @Override
            public void renderFakeItem(net.minecraft.world.item.ItemStack stack, int x, int y) {
                graphics.renderFakeItem(stack, x, y);
            }
        }, this.font, this.width, this.height, mouseX, mouseY);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if ((button == 0 || button == 1) && logic.mouseClicked(mouseX, mouseY, button, this.width, this.height, this::onClose)) {
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    public TetherSettingsGuiLogic logic() {
        return logic;
    }

    @Override
    public boolean charTyped(char codePoint, int modifiers) {
        if (logic.charTyped(codePoint)) {
            return true;
        }
        return super.charTyped(codePoint, modifiers);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (logic.keyPressed(keyCode)) {
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
}
