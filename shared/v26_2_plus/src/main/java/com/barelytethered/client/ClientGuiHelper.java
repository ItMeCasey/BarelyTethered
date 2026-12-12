package com.barelytethered.client;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;

public final class ClientGuiHelper {
    private ClientGuiHelper() {}

    public static void openTetherSettingsScreen(BlockPos pos, String dimension) {
        Minecraft.getInstance().setScreenAndShow(new TetherSettingsScreen(pos, dimension));
    }

    public static void openNetworkManagerScreen(ItemStack cardStack) {
        Minecraft.getInstance().setScreenAndShow(new NetworkManagerScreen(cardStack));
    }
}
