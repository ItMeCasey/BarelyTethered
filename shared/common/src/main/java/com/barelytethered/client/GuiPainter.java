package com.barelytethered.client;

import net.minecraft.client.gui.Font;
import net.minecraft.world.item.ItemStack;

/**
 * Version-independent 2D GUI painter (works identically on 1.21.1 GuiGraphics and 26.x GuiGraphicsExtractor).
 */
public interface GuiPainter {
    void fill(int x1, int y1, int x2, int y2, int color);

    void drawString(Font font, String text, int x, int y, int color);

    void drawCenteredString(Font font, String text, int centerX, int y, int color);

    void renderFakeItem(ItemStack stack, int x, int y);

    default void outline(int x1, int y1, int x2, int y2, int color) {
        fill(x1, y1, x2, y1 + 1, color);
        fill(x1, y2 - 1, x2, y2, color);
        fill(x1, y1, x1 + 1, y2, color);
        fill(x2 - 1, y1, x2, y2, color);
    }

    default void pill(Font font, int x, int y, int w, int h, int bg, int border, String label, int textColor) {
        fill(x, y, x + w, y + h, bg);
        outline(x, y, x + w, y + h, border);
        drawCenteredString(font, label, x + w / 2, y + (h - 8) / 2, textColor);
    }
}
