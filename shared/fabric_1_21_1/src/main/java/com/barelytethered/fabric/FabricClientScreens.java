package com.barelytethered.fabric;

import com.barelytethered.client.NetworkManagerScreen;
import com.barelytethered.client.TetherSettingsScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;

/**
 * Screen opening, kept out of FabricVersionInit: a dedicated server loads that class, and Java's verifier then
 * loads Screen for any subclass it passes as one.
 */
final class FabricClientScreens {
    private FabricClientScreens() {}

    static void openTetherSettings(BlockPos pos, String dimensionId) {
        Minecraft.getInstance().setScreen(new TetherSettingsScreen(pos, dimensionId));
    }

    static void openNetworkManager(ItemStack cardStack) {
        Minecraft.getInstance().setScreen(new NetworkManagerScreen(cardStack));
    }
}
