package com.barelytethered.client;

import com.barelytethered.core.*;
import com.barelytethered.network.TetherNodeUpdatePayload;
import com.barelytethered.platform.BarelyTetheredRegistries;
import com.barelytethered.platform.PlatformBridge;
import com.barelytethered.platform.VersionBridge;
import net.minecraft.client.gui.Font;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * State & compact 3-tab layout (210x140) for Tether Settings with 8 Ghost Filter Slots.
 */
public final class TetherSettingsGuiLogic {
    public static final int PANEL_W = 210;
    public static final int PANEL_H = 148;
    public static final int GHOST_SLOTS = 8;

    private static final int BG = 0xF00D111A;
    private static final int CARD_BG = 0xFF161D2B;
    private static final int BORDER_ACCENT = 0xFF38BDF8;
    private static final int BORDER_MUTED = 0xFF334155;
    private static final int TEXT_MAIN = 0xFFF8FAFC;
    private static final int TEXT_MUTED = 0xFF94A3B8;

    public final BlockPos pos;
    public final String dimension;
    public final List<TetherNetwork> networks;
    public int networkIndex;
    public int activeTab = 0; // 0=Config, 1=Sides, 2=Filter
    public int selectedChannel = TetherNode.CH_ITEM;

    public TetherFace face;
    public TetherMode itemMode;
    public TetherMode fluidMode;
    public TetherMode energyMode;
    public TetherMode redstoneMode;
    public final TetherMode[][] sideModes = new TetherMode[6][4];
    public RedstoneCondition redstoneCondition;
    public int redstoneChannel;
    public int priority;
    public boolean active;
    public final List<TetherUpgradeType> installedUpgrades = new ArrayList<>();
    public boolean filterWhitelist;
    public final String[] ghostSlots = new String[GHOST_SLOTS];
    public String filterText;

    public TetherSettingsGuiLogic(BlockPos pos, String dimension, String playerUuid) {
        this.pos = pos;
        this.dimension = dimension;
        Arrays.fill(this.ghostSlots, "");
        this.networks = new ArrayList<>();
        for (TetherNetwork net : ClientTetherCache.getAllNetworks()) {
            if (TetherLogic.canAccess(net, playerUuid)) {
                this.networks.add(net);
            }
        }
        TetherNode node = ClientTetherCache.getNode(dimension, pos);
        if (node != null) {
            this.face = node.face();
            this.itemMode = node.itemMode();
            this.fluidMode = node.fluidMode();
            this.energyMode = node.energyMode();
            this.redstoneMode = node.redstoneMode();
            TetherMode[][] copied = node.copySideModes();
            for (int s = 0; s < 6; s++) {
                System.arraycopy(copied[s], 0, this.sideModes[s], 0, 4);
            }
            this.redstoneCondition = node.redstoneCondition();
            this.redstoneChannel = node.redstoneChannel();
            this.priority = node.priority();
            this.active = node.isActive();
            this.installedUpgrades.addAll(node.upgrades());
            this.filterWhitelist = node.filter().isWhitelist();
            List<String> entries = node.filter().entries();
            for (int i = 0; i < Math.min(GHOST_SLOTS, entries.size()); i++) {
                this.ghostSlots[i] = entries.get(i);
            }
            this.filterText = String.join(", ", entries);
            this.networkIndex = 0;
            for (int i = 0; i < networks.size(); i++) {
                if (networks.get(i).id().equals(node.networkId())) {
                    this.networkIndex = i;
                    break;
                }
            }
        } else {
            this.face = TetherFace.ALL;
            this.itemMode = TetherMode.DISABLED;
            this.fluidMode = TetherMode.DISABLED;
            this.energyMode = TetherMode.DISABLED;
            this.redstoneMode = TetherMode.DISABLED;
            for (int s = 0; s < 6; s++) {
                Arrays.fill(this.sideModes[s], TetherMode.DISABLED);
            }
            this.redstoneCondition = RedstoneCondition.ALWAYS;
            this.redstoneChannel = 0;
            this.priority = 0;
            this.active = true;
            this.filterWhitelist = true;
            this.filterText = "";
        }
    }

    public boolean hasFilterUpgrade() {
        return installedUpgrades.contains(TetherUpgradeType.FILTER);
    }

    public TetherMode getSideMode(TetherFace side) {
        int idx = TetherNode.sideIndex(side);
        if (idx < 0 || idx >= 6) return TetherMode.DISABLED;
        return sideModes[idx][selectedChannel];
    }

    public void cycleSideMode(TetherFace side) {
        int idx = TetherNode.sideIndex(side);
        if (idx < 0 || idx >= 6) return;
        sideModes[idx][selectedChannel] = sideModes[idx][selectedChannel].next();
    }

    public static ItemStack upgradeIconStack(TetherUpgradeType type) {
        return switch (type) {
            case DIMENSIONAL -> new ItemStack(BarelyTetheredRegistries.DIMENSIONAL_UPGRADE.get());
            case SPEED -> new ItemStack(BarelyTetheredRegistries.SPEED_UPGRADE.get());
            case FILTER -> new ItemStack(BarelyTetheredRegistries.FILTER_UPGRADE.get());
            case CHUNK_LOADER -> new ItemStack(BarelyTetheredRegistries.CHUNK_LOADER_UPGRADE.get());
        };
    }

    public List<int[]> getGhostSlotBounds(int screenW, int screenH) {
        if (activeTab != 2) return List.of();
        int left = (screenW - PANEL_W) / 2;
        int top = (screenH - PANEL_H) / 2;
        List<int[]> rects = new ArrayList<>(GHOST_SLOTS);
        int startX = left + 16;
        int y = top + 60;
        for (int i = 0; i < GHOST_SLOTS; i++) {
            rects.add(new int[]{startX + i * 22, y, 18, 18});
        }
        return rects;
    }

    public void setGhostSlot(int slotIndex, ItemStack stack) {
        if (slotIndex < 0 || slotIndex >= GHOST_SLOTS) return;
        ghostSlots[slotIndex] = (stack == null || stack.isEmpty()) ? "" : VersionBridge.get().getItemId(stack);
        syncTextFromGhostSlots();
    }

    public void clearAllFilters() {
        Arrays.fill(ghostSlots, "");
        filterText = "";
    }

    public void setFilterTextAndSync(String text) {
        this.filterText = text == null ? "" : text;
        Arrays.fill(ghostSlots, "");
        if (!this.filterText.isBlank()) {
            String[] parts = this.filterText.split(",");
            int idx = 0;
            for (String p : parts) {
                String t = p.trim();
                if (!t.isEmpty() && idx < GHOST_SLOTS) {
                    ghostSlots[idx++] = t;
                }
            }
        }
    }

    private void syncTextFromGhostSlots() {
        List<String> list = new ArrayList<>();
        for (String s : ghostSlots) {
            if (s != null && !s.isBlank()) list.add(s.trim());
        }
        this.filterText = String.join(", ", list);
    }

    public void renderChrome(GuiPainter p, Font font, int screenW, int screenH, int mouseX, int mouseY) {
        int left = (screenW - PANEL_W) / 2;
        int top = (screenH - PANEL_H) / 2;

        p.fill(left, top, left + PANEL_W, top + PANEL_H, BG);
        p.outline(left, top, left + PANEL_W, top + PANEL_H, BORDER_ACCENT);

        p.drawString(font, "Tether", left + 8, top + 6, TEXT_MAIN);
        p.drawString(font, pos.getX() + "," + pos.getY() + "," + pos.getZ(), left + 48, top + 6, TEXT_MUTED);

        if (activeTab == 0) {
            p.fill(left + 134, top + 39, left + 184, top + 55, CARD_BG);
            p.outline(left + 134, top + 39, left + 184, top + 55, BORDER_MUTED);
            p.drawCenteredString(font, "Pri: " + priority, left + 159, top + 43, TEXT_MAIN);
            p.drawString(font, "Upgrades (click to eject)", left + 8, top + 80, TEXT_MUTED);
        } else if (activeTab == 1) {
            p.drawString(font, "In/Out", left + 8, top + 63, TEXT_MUTED);
            p.drawString(font, "per side", left + 8, top + 73, TEXT_MUTED);
            p.drawString(font, "Back=S", left + 168, top + 101, TEXT_MUTED);
        } else if (activeTab == 2) {
            boolean hasFilter = hasFilterUpgrade();
            if (!hasFilter) {
                p.drawCenteredString(font, "Install Filter Upgrade to activate", left + PANEL_W / 2, top + 108, TEXT_MUTED);
            }
            List<int[]> rects = getGhostSlotBounds(screenW, screenH);
            for (int i = 0; i < rects.size(); i++) {
                int[] r = rects.get(i);
                boolean hov = mouseX >= r[0] && mouseX <= r[0] + r[2] && mouseY >= r[1] && mouseY <= r[1] + r[3];
                p.fill(r[0], r[1], r[0] + r[2], r[1] + r[3], CARD_BG);
                p.outline(r[0], r[1], r[0] + r[2], r[1] + r[3],
                        hasFilter ? (hov ? 0xFF7DD3FC : BORDER_ACCENT) : BORDER_MUTED);
                String entry = ghostSlots[i];
                if (entry != null && !entry.isBlank()) {
                    if (entry.startsWith("#")) {
                        p.drawCenteredString(font, "#", r[0] + 9, r[1] + 5, BORDER_ACCENT);
                    } else {
                        ItemStack stack = VersionBridge.get().resolveItemStack(entry);
                        if (!stack.isEmpty()) {
                            p.renderFakeItem(stack, r[0] + 1, r[1] + 1);
                        } else {
                            p.drawCenteredString(font, "?", r[0] + 9, r[1] + 5, TEXT_MUTED);
                        }
                    }
                }
            }
        }
    }

    public void renderUpgradeIcons(GuiPainter p, int screenW, int screenH) {
        if (activeTab != 0) return;
        int left = (screenW - PANEL_W) / 2;
        int top = (screenH - PANEL_H) / 2;
        TetherUpgradeType[] types = TetherUpgradeType.values();
        for (int i = 0; i < types.length; i++) {
            TetherUpgradeType type = types[i];
            if (installedUpgrades.contains(type)) {
                int x = left + 8 + i * 49;
                int y = top + 92;
                p.renderFakeItem(upgradeIconStack(type), x + 15, y + 3);
            }
        }
    }

    public boolean handleGhostSlotClick(double mx, double my, int button, int screenW, int screenH, ItemStack carriedOrOffhand) {
        if (activeTab != 2 || !hasFilterUpgrade()) return false;
        List<int[]> rects = getGhostSlotBounds(screenW, screenH);
        for (int i = 0; i < rects.size(); i++) {
            int[] r = rects.get(i);
            if (mx >= r[0] && mx <= r[0] + r[2] && my >= r[1] && my <= r[1] + r[3]) {
                if (button == 1) {
                    setGhostSlot(i, ItemStack.EMPTY);
                } else if (button == 0 && !carriedOrOffhand.isEmpty()) {
                    setGhostSlot(i, carriedOrOffhand);
                }
                return true;
            }
        }
        return false;
    }

    public void sendUpdate(boolean removeTether, String removeUpgradeId) {
        String netId = networks.isEmpty() ? "" : networks.get(networkIndex).id();
        List<String> entries = new ArrayList<>();
        if (filterText != null && !filterText.isBlank()) {
            Arrays.stream(filterText.split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .forEach(entries::add);
        }
        PlatformBridge.get().sendNodeUpdateToServer(new TetherNodeUpdatePayload(
                dimension, pos, netId, face, itemMode, fluidMode, energyMode, redstoneMode, sideModes,
                redstoneCondition, redstoneChannel, priority, active, removeTether,
                filterWhitelist, false, entries, removeUpgradeId
        ));
    }

    public String currentNetworkLabel() {
        if (networks.isEmpty()) return "Net: None";
        String n = networks.get(networkIndex).name();
        return "Net: " + (n.length() <= 11 ? n : n.substring(0, 9) + "..");
    }

    public static String shortMode(TetherMode m) {
        return switch (m) {
            case DISABLED -> "Off";
            case IMPORT -> "In";
            case EXPORT -> "Out";
            case BOTH -> "In/Out";
        };
    }

    public static String shortFace(TetherFace f) {
        return switch (f) {
            case ALL -> "All";
            case UP -> "Up";
            case DOWN -> "Down";
            case NORTH -> "N";
            case SOUTH -> "S";
            case WEST -> "W";
            case EAST -> "E";
        };
    }
}
