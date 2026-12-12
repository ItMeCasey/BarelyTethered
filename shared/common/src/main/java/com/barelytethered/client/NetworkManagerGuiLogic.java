package com.barelytethered.client;

import com.barelytethered.core.NetworkVisibility;
import com.barelytethered.core.TetherLogic;
import com.barelytethered.core.TetherNetwork;
import com.barelytethered.network.NetworkActionPayload;
import com.barelytethered.platform.PlatformBridge;
import com.barelytethered.platform.VersionBridge;
import net.minecraft.client.gui.Font;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * Shared layout, rendering, and input logic for the Tethering Card Network Manager GUI.
 */
public final class NetworkManagerGuiLogic {
    public static final int PANEL_W = 300;
    public static final int PANEL_H = 210;

    private static final int BG = 0xEE0D111A;
    private static final int CARD_BG = 0xFF161D2B;
    private static final int PILL_BG = 0xFF1F293B;
    private static final int BORDER_ACCENT = 0xFF38BDF8;
    private static final int BORDER_MUTED = 0xFF334155;
    private static final int TEXT_MAIN = 0xFFF8FAFC;
    private static final int TEXT_MUTED = 0xFF94A3B8;

    private static final int[] PALETTE = {
            0x38BDF8, 0x34D399, 0xFBBF24, 0xF472B6, 0xA78BFA, 0xFB7185, 0x2DD4BF, 0x60A5FA
    };

    private final String playerUuid;
    private final boolean mainHand;
    private String selectedNetworkId;
    private String inputName = "";
    private boolean editingInput = false;

    public NetworkManagerGuiLogic(ItemStack cardStack, String playerUuid, boolean mainHand) {
        this.playerUuid = playerUuid;
        this.mainHand = mainHand;
        this.selectedNetworkId = VersionBridge.get().getCustomString(cardStack, "network_id");
    }

    private List<TetherNetwork> accessibleNetworks() {
        List<TetherNetwork> list = new ArrayList<>();
        for (TetherNetwork net : ClientTetherCache.getAllNetworks()) {
            if (TetherLogic.canAccess(net, playerUuid)) {
                list.add(net);
            }
        }
        return list;
    }

    public void render(GuiPainter p, Font font, int screenW, int screenH) {
        int left = (screenW - PANEL_W) / 2;
        int top = (screenH - PANEL_H) / 2;

        p.fill(left, top, left + PANEL_W, top + PANEL_H, BG);
        p.outline(left, top, left + PANEL_W, top + PANEL_H, BORDER_ACCENT);
        p.drawString(font, "Tether Networks", left + 12, top + 10, TEXT_MAIN);

        // Input box + Create button
        p.fill(left + 12, top + 26, left + 206, top + 44, CARD_BG);
        p.outline(left + 12, top + 26, left + 206, top + 44, editingInput ? BORDER_ACCENT : BORDER_MUTED);
        String prompt = inputName.isEmpty() ? "Click to type name..." : inputName;
        p.drawString(font, prompt, left + 16, top + 31, inputName.isEmpty() ? TEXT_MUTED : TEXT_MAIN);
        p.pill(font, left + 212, top + 26, 76, 18, 0xFF0C4A6E, BORDER_ACCENT, "+ Create", TEXT_MAIN);

        List<TetherNetwork> list = accessibleNetworks();
        int y = top + 52;
        int maxShown = Math.min(5, list.size());
        for (int i = 0; i < maxShown; i++) {
            TetherNetwork net = list.get(i);
            boolean selected = net.id().equals(selectedNetworkId);
            int netColor = 0xFF000000 | net.colorRgb();
            p.fill(left + 12, y, left + 288, y + 22, CARD_BG);
            p.outline(left + 12, y, left + 288, y + 22, selected ? BORDER_ACCENT : BORDER_MUTED);
            p.fill(left + 16, y + 5, left + 26, y + 17, netColor);
            int nodes = ClientTetherCache.getNodeCountForNetwork(net.id());
            p.drawString(font, net.name() + " (" + nodes + ")", left + 32, y + 7, TEXT_MAIN);
            p.drawString(font, net.visibility().id().toUpperCase(), left + 236, y + 7, TEXT_MUTED);
            y += 25;
        }
        if (list.isEmpty()) {
            p.drawCenteredString(font, "No networks yet. Type a name & click + Create!", left + PANEL_W / 2, top + 90, TEXT_MUTED);
        }

        // Actions for selected network
        p.pill(font, left + 12, top + 182, 66, 18, PILL_BG, BORDER_MUTED, "Rename", TEXT_MAIN);
        p.pill(font, left + 82, top + 182, 74, 18, PILL_BG, BORDER_MUTED, "Visibility", TEXT_MAIN);
        p.pill(font, left + 160, top + 182, 60, 18, PILL_BG, BORDER_MUTED, "Color", TEXT_MAIN);
        p.pill(font, left + 224, top + 182, 64, 18, 0xFF450A0A, 0xFFF87171, "Delete", TEXT_MAIN);
    }

    public boolean mouseClicked(double mx, double my, int screenW, int screenH) {
        int left = (screenW - PANEL_W) / 2;
        int top = (screenH - PANEL_H) / 2;
        editingInput = false;

        if (hit(mx, my, left + 12, top + 26, 194, 18)) {
            editingInput = true;
            return true;
        }
        if (hit(mx, my, left + 212, top + 26, 76, 18)) {
            String name = inputName.isBlank() ? "Network " + (accessibleNetworks().size() + 1) : inputName.trim();
            PlatformBridge.get().sendNetworkActionToServer(
                    new NetworkActionPayload(NetworkActionPayload.Action.CREATE, "", name, 0, mainHand));
            inputName = "";
            return true;
        }

        List<TetherNetwork> list = accessibleNetworks();
        int y = top + 52;
        int maxShown = Math.min(5, list.size());
        for (int i = 0; i < maxShown; i++) {
            if (hit(mx, my, left + 12, y, 276, 22)) {
                selectedNetworkId = list.get(i).id();
                PlatformBridge.get().sendNetworkActionToServer(
                        new NetworkActionPayload(NetworkActionPayload.Action.SELECT_ON_CARD, selectedNetworkId, "", 0, mainHand));
                return true;
            }
            y += 25;
        }

        TetherNetwork selected = ClientTetherCache.getNetwork(selectedNetworkId);
        if (selected == null) {
            return false;
        }
        if (hit(mx, my, left + 12, top + 182, 66, 18) && !inputName.isBlank()) {
            PlatformBridge.get().sendNetworkActionToServer(
                    new NetworkActionPayload(NetworkActionPayload.Action.RENAME, selected.id(), inputName.trim(), 0, mainHand));
            inputName = "";
            return true;
        }
        if (hit(mx, my, left + 82, top + 182, 74, 18)) {
            NetworkVisibility next = selected.visibility().next();
            PlatformBridge.get().sendNetworkActionToServer(
                    new NetworkActionPayload(NetworkActionPayload.Action.SET_VISIBILITY, selected.id(), "", next.ordinal(), mainHand));
            return true;
        }
        if (hit(mx, my, left + 160, top + 182, 60, 18)) {
            int nextColor = PALETTE[(int) ((System.currentTimeMillis() / 100) % PALETTE.length)];
            for (int i = 0; i < PALETTE.length; i++) {
                if (PALETTE[i] == selected.colorRgb()) {
                    nextColor = PALETTE[(i + 1) % PALETTE.length];
                    break;
                }
            }
            PlatformBridge.get().sendNetworkActionToServer(
                    new NetworkActionPayload(NetworkActionPayload.Action.SET_COLOR, selected.id(), "", nextColor, mainHand));
            return true;
        }
        if (hit(mx, my, left + 224, top + 182, 64, 18)) {
            PlatformBridge.get().sendNetworkActionToServer(
                    new NetworkActionPayload(NetworkActionPayload.Action.DELETE, selected.id(), "", 0, mainHand));
            selectedNetworkId = "";
            return true;
        }
        return false;
    }

    public boolean charTyped(char chr) {
        if (!editingInput) {
            return false;
        }
        if (chr >= 32 && chr != 127 && inputName.length() < 32) {
            inputName += chr;
            return true;
        }
        return false;
    }

    public boolean keyPressed(int keyCode) {
        if (!editingInput) {
            return false;
        }
        if (keyCode == 259 && !inputName.isEmpty()) {
            inputName = inputName.substring(0, inputName.length() - 1);
            return true;
        }
        if (keyCode == 257) {
            editingInput = false;
            return true;
        }
        return false;
    }

    private static boolean hit(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }
}
