package com.barelytethered.compat;

import com.barelytethered.client.TetherSettingsGuiLogic;
import com.barelytethered.client.TetherSettingsScreen;
import dev.emi.emi.api.EmiDragDropHandler;
import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * EMI Ghost Drag-Drop integration for Tether Settings filter slots.
 */
@EmiEntrypoint
public class BarelyTetheredEmiPlugin implements EmiPlugin {

    @Override
    public void register(EmiRegistry registry) {
        registry.addDragDropHandler(TetherSettingsScreen.class, new EmiDragDropHandler<>() {
            @Override
            public boolean dropStack(TetherSettingsScreen screen, EmiIngredient stack, int x, int y) {
                TetherSettingsGuiLogic logic = screen.logic();
                if (!logic.hasFilterUpgrade()) {
                    return false;
                }
                List<EmiStack> emiStacks = stack.getEmiStacks();
                if (emiStacks.isEmpty()) {
                    return false;
                }
                Object itemObj = emiStacks.get(0).getItemStack();
                if (!(itemObj instanceof ItemStack itemStack) || itemStack.isEmpty()) {
                    return false;
                }
                List<int[]> rects = logic.getGhostSlotBounds(screen.width, screen.height);
                for (int i = 0; i < rects.size(); i++) {
                    int[] r = rects.get(i);
                    if (x >= r[0] && x <= r[0] + r[2] && y >= r[1] && y <= r[1] + r[3]) {
                        logic.setGhostSlot(i, itemStack);
                        return true;
                    }
                }
                return false;
            }
        });
    }
}
