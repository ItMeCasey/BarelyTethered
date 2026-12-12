package com.barelytethered.platform;

import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;

import java.util.function.Supplier;

public final class BarelyTetheredRegistries {
    public static Supplier<Item> TETHER_FRAME;
    public static Supplier<Item> TETHER_CARD;
    public static Supplier<Item> DIMENSIONAL_UPGRADE;
    public static Supplier<Item> SPEED_UPGRADE;
    public static Supplier<Item> FILTER_UPGRADE;
    public static Supplier<Item> CHUNK_LOADER_UPGRADE;
    public static Supplier<CreativeModeTab> CREATIVE_TAB;

    private BarelyTetheredRegistries() {}
}
