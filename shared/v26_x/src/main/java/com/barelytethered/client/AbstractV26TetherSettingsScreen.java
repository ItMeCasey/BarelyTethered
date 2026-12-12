package com.barelytethered.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.barelytethered.core.TetherFace;
import com.barelytethered.core.TetherMode;
import com.barelytethered.core.TetherNode;
import com.barelytethered.core.TetherUpgradeType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

public abstract class AbstractV26TetherSettingsScreen extends AbstractContainerScreen<AbstractV26TetherSettingsScreen.DummyMenu> {
    protected final TetherSettingsGuiLogic logic;
    private EditBox filterBox;

    protected AbstractV26TetherSettingsScreen(BlockPos pos, String dimension) {
        super(new DummyMenu(), Minecraft.getInstance().player.getInventory(), Component.literal("Tether"),
                TetherSettingsGuiLogic.PANEL_W, TetherSettingsGuiLogic.PANEL_H);
        Minecraft mc = Minecraft.getInstance();
        String uuid = mc.player != null ? mc.player.getStringUUID() : "";
        this.logic = new TetherSettingsGuiLogic(pos, dimension, uuid);
    }

    @Override
    protected void init() {
        super.init();
        rebuild();
    }

    private void rebuild() {
        clearWidgets();
        int left = (this.width - TetherSettingsGuiLogic.PANEL_W) / 2;
        int top = (this.height - TetherSettingsGuiLogic.PANEL_H) / 2;

        addRenderableWidget(new StylizedButton(left + 166, top + 4, 36, 13,
                logic.active ? "Active" : "Paused",
                logic.active ? StylizedButton.Tone.ACCENT : StylizedButton.Tone.DANGER, b -> {
            logic.active = !logic.active;
            rebuild();
        }));

        addRenderableWidget(new StylizedButton(left + 8, top + 20, 62, 15, "Config",
                logic.activeTab == 0 ? StylizedButton.Tone.ACCENT : StylizedButton.Tone.MUTED, b -> {
            logic.activeTab = 0;
            rebuild();
        }));
        addRenderableWidget(new StylizedButton(left + 74, top + 20, 62, 15, "Sides",
                logic.activeTab == 1 ? StylizedButton.Tone.ACCENT : StylizedButton.Tone.MUTED, b -> {
            logic.activeTab = 1;
            rebuild();
        }));
        addRenderableWidget(new StylizedButton(left + 140, top + 20, 62, 15, "Filter",
                logic.activeTab == 2 ? StylizedButton.Tone.ACCENT : StylizedButton.Tone.MUTED, b -> {
            logic.activeTab = 2;
            rebuild();
        }));

        if (logic.activeTab == 0) {
            addRenderableWidget(new StylizedButton(left + 8, top + 39, 104, 16, logic.currentNetworkLabel(),
                    StylizedButton.Tone.DEFAULT, b -> {
                if (!logic.networks.isEmpty()) {
                    logic.networkIndex = (logic.networkIndex + 1) % logic.networks.size();
                    rebuild();
                }
            }));

            addRenderableWidget(new StylizedButton(left + 116, top + 39, 16, 16, "-", StylizedButton.Tone.DEFAULT, b -> {
                logic.priority--;
                rebuild();
            }));

            addRenderableWidget(new StylizedButton(left + 186, top + 39, 16, 16, "+", StylizedButton.Tone.DEFAULT, b -> {
                logic.priority++;
                rebuild();
            }));

            addRenderableWidget(new StylizedButton(left + 8, top + 58, 116, 16,
                    "Trigger: " + logic.redstoneCondition.id(), StylizedButton.Tone.DEFAULT, b -> {
                logic.redstoneCondition = logic.redstoneCondition.next();
                rebuild();
            }));

            addRenderableWidget(new StylizedButton(left + 128, top + 58, 74, 16,
                    "Ch: " + logic.redstoneChannel, StylizedButton.Tone.DEFAULT, b -> {
                logic.redstoneChannel = (logic.redstoneChannel + 1) % 16;
                rebuild();
            }));

            addUpgradeBtn(left + 8, top + 92, "Dim", TetherUpgradeType.DIMENSIONAL);
            addUpgradeBtn(left + 57, top + 92, "Spd", TetherUpgradeType.SPEED);
            addUpgradeBtn(left + 106, top + 92, "Flt", TetherUpgradeType.FILTER);
            addUpgradeBtn(left + 155, top + 92, "Chk", TetherUpgradeType.CHUNK_LOADER);
        } else if (logic.activeTab == 1) {
            String[] chLabels = {"Items", "Fluids", "Power", "Redst"};
            for (int c = 0; c < 4; c++) {
                final int ch = c;
                addRenderableWidget(new StylizedButton(left + 8 + c * 49, top + 39, 47, 15, chLabels[c],
                        logic.selectedChannel == ch ? StylizedButton.Tone.ACCENT : StylizedButton.Tone.MUTED, b -> {
                    logic.selectedChannel = ch;
                    rebuild();
                }));
            }

            addSideBtn(left + 84, top + 58, "U", TetherFace.UP);
            addSideBtn(left + 40, top + 77, "W", TetherFace.WEST);
            addSideBtn(left + 84, top + 77, "N", TetherFace.NORTH);
            addSideBtn(left + 128, top + 77, "E", TetherFace.EAST);
            addSideBtn(left + 84, top + 96, "D", TetherFace.DOWN);
            addSideBtn(left + 128, top + 96, "S", TetherFace.SOUTH);
        } else {
            addRenderableWidget(new StylizedButton(left + 8, top + 39, 114, 16,
                    logic.filterWhitelist ? "Mode: Whitelist" : "Mode: Blacklist",
                    StylizedButton.Tone.ACCENT, b -> {
                logic.filterWhitelist = !logic.filterWhitelist;
                rebuild();
            }));

            addRenderableWidget(new StylizedButton(left + 126, top + 39, 76, 16, "Clear",
                    StylizedButton.Tone.MUTED, b -> {
                logic.clearAllFilters();
                if (filterBox != null) filterBox.setValue("");
            }));

            filterBox = new EditBox(this.font, left + 8, top + 84, 194, 16, Component.literal("Filter"));
            filterBox.setMaxLength(160);
            filterBox.setValue(logic.filterText);
            filterBox.setResponder(logic::setFilterTextAndSync);
            filterBox.setEditable(logic.hasFilterUpgrade());
            addRenderableWidget(filterBox);
        }

        addRenderableWidget(new StylizedButton(left + 8, top + 125, 74, 16, "Detach",
                StylizedButton.Tone.DANGER, b -> {
            logic.sendUpdate(true, "");
            this.onClose();
        }));

        addRenderableWidget(new StylizedButton(left + 88, top + 125, 114, 16, "Save & Close",
                StylizedButton.Tone.ACCENT, b -> {
            logic.sendUpdate(false, "");
            this.onClose();
        }));
    }

    private static StylizedButton.Tone toneForMode(TetherMode m) {
        return switch (m) {
            case DISABLED -> StylizedButton.Tone.MUTED;
            case IMPORT, EXPORT, BOTH -> StylizedButton.Tone.ACCENT;
        };
    }

    private void addSideBtn(int x, int y, String faceLabel, TetherFace side) {
        TetherMode m = logic.getSideMode(side);
        String shortM = m == TetherMode.DISABLED ? "-" : (m == TetherMode.BOTH ? "IO" : TetherSettingsGuiLogic.shortMode(m));
        addRenderableWidget(new StylizedButton(x, y, 42, 17, faceLabel + ":" + shortM, toneForMode(m), b -> {
            logic.cycleSideMode(side);
            rebuild();
        }));
    }

    private void addUpgradeBtn(int x, int y, String label, TetherUpgradeType type) {
        boolean has = logic.installedUpgrades.contains(type);
        addRenderableWidget(new StylizedButton(x, y, 46, 24,
                has ? "" : label,
                has ? StylizedButton.Tone.ACCENT : StylizedButton.Tone.MUTED, b -> {
            if (logic.installedUpgrades.remove(type)) {
                logic.sendUpdate(false, type.itemId());
                rebuild();
            }
        }));
    }

    protected void renderUpgradeIcons(GuiGraphicsExtractor graphics) {
        logic.renderUpgradeIcons(new GuiPainter() {
            @Override public void fill(int x1, int y1, int x2, int y2, int color) { graphics.fill(x1, y1, x2, y2, color); }
            @Override public void drawString(Font font, String text, int x, int y, int color) { graphics.text(font, text, x, y, color, false); }
            @Override public void drawCenteredString(Font font, String text, int centerX, int y, int color) { graphics.centeredText(font, text, centerX, y, color); }
            @Override public void renderFakeItem(ItemStack stack, int x, int y) { graphics.fakeItem(stack, x, y); }
        }, this.width, this.height);
    }

    protected void renderTether(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        logic.renderChrome(new GuiPainter() {
            @Override public void fill(int x1, int y1, int x2, int y2, int color) { graphics.fill(x1, y1, x2, y2, color); }
            @Override public void drawString(Font font, String text, int x, int y, int color) { graphics.text(font, text, x, y, color, false); }
            @Override public void drawCenteredString(Font font, String text, int centerX, int y, int color) { graphics.centeredText(font, text, centerX, y, color); }
            @Override public void renderFakeItem(ItemStack stack, int x, int y) { graphics.fakeItem(stack, x, y); }
        }, this.font, this.width, this.height, mouseX, mouseY);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean isDoubleClick) {
        Minecraft mc = Minecraft.getInstance();
        ItemStack carried = mc.player != null && mc.player.containerMenu != null
                ? mc.player.containerMenu.getCarried() : ItemStack.EMPTY;
        if (carried.isEmpty() && mc.player != null) carried = mc.player.getOffhandItem();
        if (logic.handleGhostSlotClick(event.x(), event.y(), uiButton(event.button()), this.width, this.height, carried)) {
            if (filterBox != null) filterBox.setValue(logic.filterText);
            return true;
        }
        return super.mouseClicked(event, isDoubleClick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    public TetherSettingsGuiLogic logic() {
        return logic;
    }

    public static final class DummyMenu extends AbstractContainerMenu {
        public DummyMenu() { super(null, 0); }
        @Override public ItemStack quickMoveStack(Player player, int index) { return ItemStack.EMPTY; }
        @Override public boolean stillValid(Player player) { return true; }
    }

    /**
     * The game's mouse button as the shared screens number it (0 left, 1 right, 2 middle). 26.3 numbers them 1, 3, 2.
     * Looked up by name at run time: InputConstants.MOUSE_BUTTON_* would be copied into the class at compile time,
     * and the combined jar runs this class on versions other than the one it was compiled for.
     */
    private static int uiButton(int button) {
        if (button == InputConstants.getKey("key.mouse.left").getValue()) {
            return 0;
        }
        if (button == InputConstants.getKey("key.mouse.right").getValue()) {
            return 1;
        }
        return button == InputConstants.getKey("key.mouse.middle").getValue() ? 2 : button;
    }
}
