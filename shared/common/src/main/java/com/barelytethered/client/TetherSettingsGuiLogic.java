package com.barelytethered.client;

import com.barelytethered.core.*;
import com.barelytethered.network.TetherNodeUpdatePayload;
import com.barelytethered.platform.PlatformBridge;
import com.barelytethered.platform.VersionBridge;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Shared layout, rendering, and input logic for the Tether Settings GUI,
 * including 8 visual Ghost Filter Slots supporting cursor clicks and JEI/BEI/EMI/REI drag-and-drop.
 */
public final class TetherSettingsGuiLogic {
    public static final int PANEL_W = 316;
    public static final int PANEL_H = 254;
    public static final int GHOST_SLOTS = 8;

    private static final int BG = 0xEE0D111A;
    private static final int CARD_BG = 0xFF161D2B;
    private static final int PILL_BG = 0xFF1F293B;
    private static final int BORDER_ACCENT = 0xFF38BDF8;
    private static final int BORDER_MUTED = 0xFF334155;
    private static final int TEXT_MAIN = 0xFFF8FAFC;
    private static final int TEXT_MUTED = 0xFF94A3B8;

    private final BlockPos pos;
    private final String dimension;
    private final List<TetherNetwork> networks;
    private int networkIndex;

    private TetherFace face;
    private TetherMode itemMode;
    private TetherMode fluidMode;
    private TetherMode energyMode;
    private TetherMode redstoneMode;
    private RedstoneCondition redstoneCondition;
    private int redstoneChannel;
    private int priority;
    private boolean active;
    private final List<TetherUpgradeType> installedUpgrades = new ArrayList<>();
    private boolean filterWhitelist;
    private final String[] ghostSlots = new String[GHOST_SLOTS];
    private String filterText;
    private boolean editingFilter = false;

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

    /**
     * Returns [x, y, w, h] screen coordinates for each of the 8 ghost filter slots.
     */
    public List<int[]> getGhostSlotBounds(int screenW, int screenH) {
        int left = (screenW - PANEL_W) / 2;
        int top = (screenH - PANEL_H) / 2;
        List<int[]> rects = new ArrayList<>(GHOST_SLOTS);
        int startX = left + 84;
        int y = top + 181;
        for (int i = 0; i < GHOST_SLOTS; i++) {
            rects.add(new int[]{startX + i * 28, y, 18, 18});
        }
        return rects;
    }

    public void setGhostSlot(int slotIndex, ItemStack stack) {
        if (slotIndex < 0 || slotIndex >= GHOST_SLOTS) return;
        if (stack == null || stack.isEmpty()) {
            ghostSlots[slotIndex] = "";
        } else {
            ghostSlots[slotIndex] = VersionBridge.get().getItemId(stack);
        }
        syncTextFromGhostSlots();
    }

    private void syncTextFromGhostSlots() {
        List<String> list = new ArrayList<>();
        for (String s : ghostSlots) {
            if (s != null && !s.isBlank()) {
                list.add(s.trim());
            }
        }
        this.filterText = String.join(", ", list);
    }

    private void syncGhostSlotsFromText() {
        Arrays.fill(ghostSlots, "");
        if (filterText == null || filterText.isBlank()) return;
        String[] parts = filterText.split(",");
        int idx = 0;
        for (String p : parts) {
            String trimmed = p.trim();
            if (!trimmed.isEmpty() && idx < GHOST_SLOTS) {
                ghostSlots[idx++] = trimmed;
            }
        }
    }

    public void render(GuiPainter p, Font font, int screenW, int screenH, int mouseX, int mouseY) {
        int left = (screenW - PANEL_W) / 2;
        int top = (screenH - PANEL_H) / 2;

        p.fill(left, top, left + PANEL_W, top + PANEL_H, BG);
        p.outline(left, top, left + PANEL_W, top + PANEL_H, BORDER_ACCENT);

        p.drawString(font, "Tether Settings", left + 12, top + 10, TEXT_MAIN);
        p.drawString(font, pos.getX() + ", " + pos.getY() + ", " + pos.getZ(), left + PANEL_W - 110, top + 10, TEXT_MUTED);

        String netName = networks.isEmpty() ? "No Network" : networks.get(networkIndex).name();
        int netColor = networks.isEmpty() ? BORDER_MUTED : (0xFF000000 | networks.get(networkIndex).colorRgb());
        p.pill(font, left + 12, top + 26, 200, 18, CARD_BG, netColor, "Net: " + netName, TEXT_MAIN);
        p.pill(font, left + 220, top + 26, 84, 18, active ? 0xFF064E3B : 0xFF450A0A,
                active ? 0xFF34D399 : 0xFFF87171, active ? "Active: ON" : "Active: OFF", TEXT_MAIN);

        p.pill(font, left + 12, top + 49, 142, 18, PILL_BG, BORDER_MUTED, "Face: " + face.id().toUpperCase(), TEXT_MAIN);
        p.pill(font, left + 162, top + 49, 24, 18, PILL_BG, BORDER_MUTED, "-", TEXT_MAIN);
        p.pill(font, left + 190, top + 49, 86, 18, CARD_BG, BORDER_MUTED, "Priority: " + priority, TEXT_MAIN);
        p.pill(font, left + 280, top + 49, 24, 18, PILL_BG, BORDER_MUTED, "+", TEXT_MAIN);

        drawModePill(p, font, left + 12, top + 74, 142, 20, "Items", itemMode);
        drawModePill(p, font, left + 162, top + 74, 142, 20, "Fluids", fluidMode);
        drawModePill(p, font, left + 12, top + 98, 142, 20, "Power (FE)", energyMode);
        drawModePill(font, p, left + 162, top + 98, 142, 20, "Redstone", redstoneMode);

        p.pill(font, left + 12, top + 124, 142, 18, PILL_BG, BORDER_MUTED, "RS Cond: " + redstoneCondition.id().toUpperCase(), TEXT_MAIN);
        p.pill(font, left + 162, top + 124, 142, 18, PILL_BG, BORDER_MUTED, "RS Channel: " + redstoneChannel, TEXT_MAIN);

        p.drawString(font, "Upgrades (click to eject):", left + 12, top + 148, TEXT_MUTED);
        int ux = left + 12;
        TetherUpgradeType[] allUpgs = TetherUpgradeType.values();
        for (int i = 0; i < allUpgs.length; i++) {
            TetherUpgradeType upg = allUpgs[i];
            boolean has = installedUpgrades.contains(upg);
            String shortName = switch (upg) {
                case DIMENSIONAL -> "Dim";
                case SPEED -> "Speed";
                case FILTER -> "Filter";
                case CHUNK_LOADER -> "Chunk";
            };
            p.pill(font, ux + i * 74, top + 160, 70, 16,
                    has ? 0xFF0C4A6E : CARD_BG, has ? BORDER_ACCENT : BORDER_MUTED,
                    has ? "✓ " + shortName : shortName, has ? TEXT_MAIN : TEXT_MUTED);
        }

        // Filter section: Whitelist/Blacklist toggle + 8 Ghost Filter Slots (drag from BEI/JEI/EMI/REI!)
        boolean hasFilter = hasFilterUpgrade();
        p.pill(font, left + 12, top + 181, 66, 18, PILL_BG, hasFilter ? BORDER_ACCENT : BORDER_MUTED,
                filterWhitelist ? "Whitelist" : "Blacklist", hasFilter ? TEXT_MAIN : TEXT_MUTED);

        List<int[]> rects = getGhostSlotBounds(screenW, screenH);
        for (int i = 0; i < rects.size(); i++) {
            int[] r = rects.get(i);
            boolean hovered = hit(mouseX, mouseY, r[0], r[1], r[2], r[3]);
            p.fill(r[0], r[1], r[0] + r[2], r[1] + r[3], CARD_BG);
            p.outline(r[0], r[1], r[0] + r[2], r[1] + r[3],
                    hasFilter ? (hovered ? 0xFF7DD3FC : BORDER_ACCENT) : BORDER_MUTED);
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

        // Manual text ID / #tag input box
        String displayFilter = filterText.isEmpty()
                ? (hasFilter ? "Drag from JEI/BEI above or type IDs / #tags..." : "Needs Filter Upgrade")
                : filterText;
        p.fill(left + 12, top + 205, left + 304, top + 221, CARD_BG);
        p.outline(left + 12, top + 205, left + 304, top + 221, editingFilter ? BORDER_ACCENT : BORDER_MUTED);
        p.drawString(font, truncate(displayFilter, 46), left + 16, top + 209, hasFilter ? TEXT_MAIN : TEXT_MUTED);

        // Bottom actions
        p.pill(font, left + 12, top + 228, 94, 18, 0xFF450A0A, 0xFFF87171, "Detach Frame", TEXT_MAIN);
        p.pill(font, left + 210, top + 228, 94, 18, 0xFF0C4A6E, BORDER_ACCENT, "Save & Close", TEXT_MAIN);
    }

    private void drawModePill(Font font, GuiPainter p, int x, int y, int w, int h, String label, TetherMode mode) {
        drawModePill(p, font, x, y, w, h, label, mode);
    }

    private void drawModePill(GuiPainter p, Font font, int x, int y, int w, int h, String label, TetherMode mode) {
        int border = switch (mode) {
            case DISABLED -> BORDER_MUTED;
            case IMPORT -> 0xFF34D399;
            case EXPORT -> 0xFFFBBF24;
            case BOTH -> BORDER_ACCENT;
        };
        p.pill(font, x, y, w, h, PILL_BG, border, label + ": " + mode.id().toUpperCase(), TEXT_MAIN);
    }

    public boolean mouseClicked(double mx, double my, int button, int screenW, int screenH, Runnable closeScreen) {
        int left = (screenW - PANEL_W) / 2;
        int top = (screenH - PANEL_H) / 2;
        editingFilter = false;

        if (button == 0 && hit(mx, my, left + 12, top + 26, 200, 18) && !networks.isEmpty()) {
            networkIndex = (networkIndex + 1) % networks.size();
            return true;
        }
        if (button == 0 && hit(mx, my, left + 220, top + 26, 84, 18)) {
            active = !active;
            return true;
        }
        if (button == 0 && hit(mx, my, left + 12, top + 49, 142, 18)) {
            face = face.next();
            return true;
        }
        if (button == 0 && hit(mx, my, left + 162, top + 49, 24, 18)) {
            priority--;
            return true;
        }
        if (button == 0 && hit(mx, my, left + 280, top + 49, 24, 18)) {
            priority++;
            return true;
        }
        if (button == 0 && hit(mx, my, left + 12, top + 74, 142, 20)) {
            itemMode = itemMode.next();
            return true;
        }
        if (button == 0 && hit(mx, my, left + 162, top + 74, 142, 20)) {
            fluidMode = fluidMode.next();
            return true;
        }
        if (button == 0 && hit(mx, my, left + 12, top + 98, 142, 20)) {
            energyMode = energyMode.next();
            return true;
        }
        if (button == 0 && hit(mx, my, left + 162, top + 98, 142, 20)) {
            redstoneMode = redstoneMode.next();
            return true;
        }
        if (button == 0 && hit(mx, my, left + 12, top + 124, 142, 18)) {
            redstoneCondition = redstoneCondition.next();
            return true;
        }
        if (button == 0 && hit(mx, my, left + 162, top + 124, 142, 18)) {
            redstoneChannel = (redstoneChannel + 1) % 16;
            return true;
        }

        TetherUpgradeType[] allUpgs = TetherUpgradeType.values();
        for (int i = 0; i < allUpgs.length; i++) {
            if (button == 0 && hit(mx, my, left + 12 + i * 74, top + 160, 70, 16) && installedUpgrades.contains(allUpgs[i])) {
                installedUpgrades.remove(allUpgs[i]);
                sendUpdate(false, allUpgs[i].itemId());
                return true;
            }
        }

        if (button == 0 && hit(mx, my, left + 12, top + 181, 66, 18)) {
            filterWhitelist = !filterWhitelist;
            return true;
        }

        // Ghost filter slots: right-click clears, left-click sets from carried cursor or mainhand item
        if (hasFilterUpgrade()) {
            List<int[]> rects = getGhostSlotBounds(screenW, screenH);
            for (int i = 0; i < rects.size(); i++) {
                int[] r = rects.get(i);
                if (hit(mx, my, r[0], r[1], r[2], r[3])) {
                    if (button == 1) {
                        setGhostSlot(i, ItemStack.EMPTY);
                    } else if (button == 0) {
                        Minecraft mc = Minecraft.getInstance();
                        if (mc.player != null) {
                            ItemStack carried = mc.player.containerMenu != null ? mc.player.containerMenu.getCarried() : ItemStack.EMPTY;
                            if (!carried.isEmpty()) {
                                setGhostSlot(i, carried);
                            } else if (!mc.player.getOffhandItem().isEmpty()) {
                                setGhostSlot(i, mc.player.getOffhandItem());
                            }
                        }
                    }
                    return true;
                }
            }
        }

        if (button == 0 && hit(mx, my, left + 12, top + 205, 292, 16) && hasFilterUpgrade()) {
            editingFilter = true;
            return true;
        }
        if (button == 0 && hit(mx, my, left + 12, top + 228, 94, 18)) {
            sendUpdate(true, "");
            closeScreen.run();
            return true;
        }
        if (button == 0 && hit(mx, my, left + 210, top + 228, 94, 18)) {
            sendUpdate(false, "");
            closeScreen.run();
            return true;
        }
        return false;
    }

    public boolean charTyped(char chr) {
        if (!editingFilter) {
            return false;
        }
        if (chr >= 32 && chr != 127 && filterText.length() < 160) {
            filterText += chr;
            syncGhostSlotsFromText();
            return true;
        }
        return false;
    }

    public boolean keyPressed(int keyCode) {
        if (!editingFilter) {
            return false;
        }
        if (keyCode == 259 && !filterText.isEmpty()) {
            filterText = filterText.substring(0, filterText.length() - 1);
            syncGhostSlotsFromText();
            return true;
        }
        if (keyCode == 257) {
            editingFilter = false;
            return true;
        }
        return false;
    }

    private void sendUpdate(boolean removeTether, String removeUpgradeId) {
        String netId = networks.isEmpty() ? "" : networks.get(networkIndex).id();
        List<String> entries = new ArrayList<>();
        if (!filterText.isBlank()) {
            Arrays.stream(filterText.split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .forEach(entries::add);
        }
        PlatformBridge.get().sendNodeUpdateToServer(new TetherNodeUpdatePayload(
                dimension, pos, netId, face, itemMode, fluidMode, energyMode, redstoneMode,
                redstoneCondition, redstoneChannel, priority, active, removeTether,
                filterWhitelist, false, entries, removeUpgradeId
        ));
    }

    private static boolean hit(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }

    private static String truncate(String s, int max) {
        return s.length() <= max ? s : s.substring(0, max - 2) + "..";
    }
}
