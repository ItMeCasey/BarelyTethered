package com.barelytethered.client;

import com.barelytethered.core.TetherNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class NetworkManagerScreen extends Screen {
    private final NetworkManagerGuiLogic logic;
    private EditBox nameBox;

    public NetworkManagerScreen(ItemStack cardStack) {
        super(Component.literal("Tether Networks"));
        Minecraft mc = Minecraft.getInstance();
        String uuid = mc.player != null ? mc.player.getStringUUID() : "";
        boolean mainHand = mc.player == null || mc.player.getItemInHand(InteractionHand.MAIN_HAND) == cardStack;
        this.logic = new NetworkManagerGuiLogic(cardStack, uuid, mainHand);
    }

    @Override
    protected void init() {
        super.init();
        ClientTetherCache.setOnSyncListener(this::rebuild);
        rebuild();
    }

    @Override
    public void removed() {
        ClientTetherCache.setOnSyncListener(null);
        super.removed();
    }

    private void rebuild() {
        clearWidgets();
        int left = (this.width - NetworkManagerGuiLogic.PANEL_W) / 2;
        int top = (this.height - NetworkManagerGuiLogic.PANEL_H) / 2;

        nameBox = new EditBox(this.font, left + 8, top + 20, 136, 16, Component.literal("Name"));
        nameBox.setMaxLength(32);
        nameBox.setValue(logic.inputName);
        nameBox.setResponder(s -> logic.inputName = s);
        addRenderableWidget(nameBox);

        addRenderableWidget(new StylizedButton(left + 148, top + 20, 54, 16, "+ Create",
                StylizedButton.Tone.ACCENT, b -> {
            logic.createNetwork();
            nameBox.setValue("");
            rebuild();
        }));

        List<TetherNetwork> list = logic.accessibleNetworks();
        int y = top + 40;
        for (int i = 0; i < Math.min(3, list.size()); i++) {
            TetherNetwork net = list.get(i);
            boolean sel = net.id().equals(logic.selectedNetworkId);
            int nodes = ClientTetherCache.getNodeCountForNetwork(net.id());
            String label = (sel ? "> " : "") + net.name() + " (" + nodes + ") [" + net.visibility().id() + "]";
            addRenderableWidget(new StylizedButton(left + 8, y, 194, 18, label,
                    sel ? StylizedButton.Tone.ACCENT : StylizedButton.Tone.DEFAULT, b -> {
                logic.selectNetwork(net.id());
                rebuild();
            }).withBorderColor(net.colorRgb()));
            y += 20;
        }

        addRenderableWidget(new StylizedButton(left + 8, top + 117, 46, 16, "Rename",
                StylizedButton.Tone.DEFAULT, b -> {
            logic.renameSelected();
            nameBox.setValue("");
            rebuild();
        }));

        addRenderableWidget(new StylizedButton(left + 57, top + 117, 46, 16, "Access",
                StylizedButton.Tone.DEFAULT, b -> {
            logic.cycleVisibility();
            rebuild();
        }));

        addRenderableWidget(new StylizedButton(left + 106, top + 117, 46, 16, "Color",
                StylizedButton.Tone.DEFAULT, b -> {
            logic.cycleColor();
            rebuild();
        }));

        addRenderableWidget(new StylizedButton(left + 155, top + 117, 47, 16, "Delete",
                StylizedButton.Tone.DANGER, b -> {
            logic.deleteSelected();
            rebuild();
        }));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        logic.renderChrome(new GuiPainter() {
            @Override public void fill(int x1, int y1, int x2, int y2, int color) { graphics.fill(x1, y1, x2, y2, color); }
            @Override public void drawString(Font font, String text, int x, int y, int color) { graphics.drawString(font, text, x, y, color, false); }
            @Override public void drawCenteredString(Font font, String text, int centerX, int y, int color) { graphics.drawCenteredString(font, text, centerX, y, color); }
            @Override public void renderFakeItem(ItemStack stack, int x, int y) { graphics.renderFakeItem(stack, x, y); }
        }, this.font, this.width, this.height);
        super.render(graphics, mouseX, mouseY, partialTick);
    }
}
