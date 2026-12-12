package com.barelytethered.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

/**
 * Dark-slate stylized button for 26.1.2-26.3 with cyan hover/accent and danger tones.
 */
public class StylizedButton extends Button {
    public enum Tone { DEFAULT, ACCENT, DANGER, MUTED }

    private final Tone tone;
    private Integer customBorderRgb;

    public StylizedButton(int x, int y, int w, int h, String label, Tone tone, OnPress onPress) {
        super(x, y, w, h, Component.literal(label), onPress, DEFAULT_NARRATION);
        this.tone = tone;
    }

    public StylizedButton withBorderColor(int rgb) {
        this.customBorderRgb = rgb & 0xFFFFFF;
        return this;
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        boolean hov = this.isHoveredOrFocused();
        int bg = switch (tone) {
            case ACCENT -> hov ? 0xFF0E5A8A : 0xFF0C4A6E;
            case DANGER -> hov ? 0xFF5F1111 : 0xFF450A0A;
            case MUTED -> hov ? 0xFF232C3D : 0xFF161D2B;
            case DEFAULT -> hov ? 0xFF283548 : 0xFF1E293B;
        };
        int border = customBorderRgb != null
                ? (0xFF000000 | customBorderRgb)
                : switch (tone) {
                    case ACCENT -> hov ? 0xFF7DD3FC : 0xFF38BDF8;
                    case DANGER -> hov ? 0xFFFCA5A5 : 0xFFF87171;
                    case MUTED -> hov ? 0xFF64748B : 0xFF334155;
                    case DEFAULT -> hov ? 0xFF38BDF8 : 0xFF475569;
                };
        int textCol = this.active ? (tone == Tone.MUTED ? 0xFFCBD5E1 : 0xFFF8FAFC) : 0xFF64748B;

        int x = getX(), y = getY(), w = getWidth(), h = getHeight();
        g.fill(x, y, x + w, y + h, bg);
        g.fill(x, y, x + w, y + 1, border);
        g.fill(x, y + h - 1, x + w, y + h, border);
        g.fill(x, y, x + 1, y + h, border);
        g.fill(x + w - 1, y, x + w, y + h, border);

        Font font = Minecraft.getInstance().font;
        g.centeredText(font, getMessage().getString(), x + w / 2, y + (h - 8) / 2, textCol);
    }
}
