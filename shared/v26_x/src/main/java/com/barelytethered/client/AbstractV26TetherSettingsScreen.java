package com.barelytethered.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

public abstract class AbstractV26TetherSettingsScreen extends Screen {
    protected final TetherSettingsGuiLogic logic;

    protected AbstractV26TetherSettingsScreen(BlockPos pos, String dimension) {
        super(Component.literal("Tether Settings"));
        Minecraft mc = Minecraft.getInstance();
        String uuid = mc.player != null ? mc.player.getStringUUID() : "";
        this.logic = new TetherSettingsGuiLogic(pos, dimension, uuid);
    }

    protected void renderTether(GuiGraphicsExtractor graphics) {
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
        }, this.font, this.width, this.height, -1, -1);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean isDoubleClick) {
        if ((event.button() == 0 || event.button() == 1)
                && logic.mouseClicked(event.x(), event.y(), event.button(), this.width, this.height, this::onClose)) {
            return true;
        }
        return super.mouseClicked(event, isDoubleClick);
    }

    public TetherSettingsGuiLogic logic() {
        return logic;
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
