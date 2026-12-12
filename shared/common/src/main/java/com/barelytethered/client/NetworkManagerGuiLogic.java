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
 * State & compact layout (210x140) for the Network Manager GUI using real vanilla widgets.
 */
public final class NetworkManagerGuiLogic {
    public static final int PANEL_W = 210;
    public static final int PANEL_H = 140;

    private static final int BG = 0xF00D111A;
    private static final int BORDER_ACCENT = 0xFF38BDF8;
    private static final int TEXT_MAIN = 0xFFF8FAFC;
    private static final int TEXT_MUTED = 0xFF94A3B8;

    private static final int[] PALETTE = {
            0x38BDF8, 0x34D399, 0xFBBF24, 0xF472B6, 0xA78BFA, 0xFB7185, 0x2DD4BF, 0x60A5FA
    };

    public final String playerUuid;
    public final boolean mainHand;
    public String selectedNetworkId;
    public String inputName = "";

    public NetworkManagerGuiLogic(ItemStack cardStack, String playerUuid, boolean mainHand) {
        this.playerUuid = playerUuid;
        this.mainHand = mainHand;
        this.selectedNetworkId = VersionBridge.get().getCustomString(cardStack, "network_id");
    }

    public List<TetherNetwork> accessibleNetworks() {
        List<TetherNetwork> list = new ArrayList<>();
        for (TetherNetwork net : ClientTetherCache.getAllNetworks()) {
            if (TetherLogic.canAccess(net, playerUuid)) {
                list.add(net);
            }
        }
        return list;
    }

    public TetherNetwork selectedNetwork() {
        TetherNetwork sel = ClientTetherCache.getNetwork(selectedNetworkId);
        if (sel != null) return sel;
        List<TetherNetwork> list = accessibleNetworks();
        if (!list.isEmpty()) {
            selectedNetworkId = list.get(0).id();
            return list.get(0);
        }
        return null;
    }

    public void renderChrome(GuiPainter p, Font font, int screenW, int screenH) {
        int left = (screenW - PANEL_W) / 2;
        int top = (screenH - PANEL_H) / 2;
        p.fill(left, top, left + PANEL_W, top + PANEL_H, BG);
        p.outline(left, top, left + PANEL_W, top + PANEL_H, BORDER_ACCENT);
        p.drawString(font, "Tether Networks", left + 8, top + 6, TEXT_MAIN);
        if (accessibleNetworks().isEmpty()) {
            p.drawCenteredString(font, "Enter a name and click + Create", left + PANEL_W / 2, top + 68, TEXT_MUTED);
        }
    }

    public void createNetwork() {
        String name = inputName.isBlank() ? "Net " + (accessibleNetworks().size() + 1) : inputName.trim();
        PlatformBridge.get().sendNetworkActionToServer(
                new NetworkActionPayload(NetworkActionPayload.Action.CREATE, "", name, 0, mainHand));
        inputName = "";
    }

    public void selectNetwork(String id) {
        selectedNetworkId = id;
        PlatformBridge.get().sendNetworkActionToServer(
                new NetworkActionPayload(NetworkActionPayload.Action.SELECT_ON_CARD, id, "", 0, mainHand));
    }

    public void renameSelected() {
        TetherNetwork sel = selectedNetwork();
        if (sel != null && !inputName.isBlank()) {
            PlatformBridge.get().sendNetworkActionToServer(
                    new NetworkActionPayload(NetworkActionPayload.Action.RENAME, sel.id(), inputName.trim(), 0, mainHand));
            inputName = "";
        }
    }

    public void cycleVisibility() {
        TetherNetwork sel = selectedNetwork();
        if (sel != null) {
            NetworkVisibility next = sel.visibility().next();
            PlatformBridge.get().sendNetworkActionToServer(
                    new NetworkActionPayload(NetworkActionPayload.Action.SET_VISIBILITY, sel.id(), "", next.ordinal(), mainHand));
        }
    }

    public void cycleColor() {
        TetherNetwork sel = selectedNetwork();
        if (sel != null) {
            int nextColor = PALETTE[0];
            for (int i = 0; i < PALETTE.length; i++) {
                if (PALETTE[i] == sel.colorRgb()) {
                    nextColor = PALETTE[(i + 1) % PALETTE.length];
                    break;
                }
            }
            PlatformBridge.get().sendNetworkActionToServer(
                    new NetworkActionPayload(NetworkActionPayload.Action.SET_COLOR, sel.id(), "", nextColor, mainHand));
        }
    }

    public void deleteSelected() {
        TetherNetwork sel = selectedNetwork();
        if (sel != null) {
            PlatformBridge.get().sendNetworkActionToServer(
                    new NetworkActionPayload(NetworkActionPayload.Action.DELETE, sel.id(), "", 0, mainHand));
            selectedNetworkId = "";
        }
    }
}
