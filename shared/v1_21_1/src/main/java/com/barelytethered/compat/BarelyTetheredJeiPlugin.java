package com.barelytethered.compat;

import com.barelytethered.BarelyTetheredMod;
import com.barelytethered.client.TetherSettingsGuiLogic;
import com.barelytethered.client.TetherSettingsScreen;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.gui.handlers.IGhostIngredientHandler;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * JEI & BEI Ghost Ingredient integration for Tether Settings filter slots (MC 1.21.1).
 */
@JeiPlugin
public class BarelyTetheredJeiPlugin implements IModPlugin {

    @Override
    public ResourceLocation getPluginUid() {
        return ResourceLocation.fromNamespaceAndPath(BarelyTetheredMod.MOD_ID, "jei_plugin");
    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        registration.addGhostIngredientHandler(TetherSettingsScreen.class, new IGhostIngredientHandler<>() {
            @Override
            public <I> List<Target<I>> getTargetsTyped(TetherSettingsScreen gui, ITypedIngredient<I> ingredient, boolean doStart) {
                TetherSettingsGuiLogic logic = gui.logic();
                if (!logic.hasFilterUpgrade()) {
                    return List.of();
                }
                Object stackObj = ingredient.getItemStack().orElse(null);
                if (!(stackObj instanceof ItemStack stack) || stack.isEmpty()) {
                    return List.of();
                }
                List<int[]> rects = logic.getGhostSlotBounds(gui.width, gui.height);
                List<Target<I>> targets = new ArrayList<>(rects.size());
                for (int i = 0; i < rects.size(); i++) {
                    final int slotIdx = i;
                    final int[] r = rects.get(i);
                    final Rect2i area = new Rect2i(r[0], r[1], r[2], r[3]);
                    targets.add(new Target<>() {
                        @Override
                        public Rect2i getArea() {
                            return area;
                        }

                        @Override
                        public void accept(I accepted) {
                            logic.setGhostSlot(slotIdx, stack);
                        }
                    });
                }
                return targets;
            }

            @Override
            public void onComplete() {}
        });
    }
}
