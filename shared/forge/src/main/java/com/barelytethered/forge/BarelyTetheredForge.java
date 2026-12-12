package com.barelytethered.forge;

import com.barelytethered.BarelyTetheredMod;
import com.barelytethered.core.TetherUpgradeType;
import com.barelytethered.item.TetherCardItem;
import com.barelytethered.item.TetherFrameItem;
import com.barelytethered.item.TetherUpgradeItem;
import com.barelytethered.platform.BarelyTetheredRegistries;
import com.barelytethered.platform.PlatformBridge;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(BarelyTetheredMod.MOD_ID)
public class BarelyTetheredForge {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, BarelyTetheredMod.MOD_ID);

    public static final RegistryObject<Item> TETHER_FRAME = ITEMS.register("tether_frame",
            () -> new TetherFrameItem(new Item.Properties()));
    public static final RegistryObject<Item> TETHER_CARD = ITEMS.register("tether_card",
            () -> new TetherCardItem(new Item.Properties()));
    public static final RegistryObject<Item> DIMENSIONAL_UPGRADE = ITEMS.register("dimensional_upgrade",
            () -> new TetherUpgradeItem(new Item.Properties(), TetherUpgradeType.DIMENSIONAL));
    public static final RegistryObject<Item> SPEED_UPGRADE = ITEMS.register("speed_upgrade",
            () -> new TetherUpgradeItem(new Item.Properties(), TetherUpgradeType.SPEED));
    public static final RegistryObject<Item> FILTER_UPGRADE = ITEMS.register("filter_upgrade",
            () -> new TetherUpgradeItem(new Item.Properties(), TetherUpgradeType.FILTER));
    public static final RegistryObject<Item> CHUNK_LOADER_UPGRADE = ITEMS.register("chunk_loader_upgrade",
            () -> new TetherUpgradeItem(new Item.Properties(), TetherUpgradeType.CHUNK_LOADER));

    public BarelyTetheredForge(FMLJavaModLoadingContext context) {
        ForgeVersionInit.init();
        PlatformBridge.Holder.init(new ForgePlatformBridge());

        BarelyTetheredRegistries.TETHER_FRAME = TETHER_FRAME;
        BarelyTetheredRegistries.TETHER_CARD = TETHER_CARD;
        BarelyTetheredRegistries.DIMENSIONAL_UPGRADE = DIMENSIONAL_UPGRADE;
        BarelyTetheredRegistries.SPEED_UPGRADE = SPEED_UPGRADE;
        BarelyTetheredRegistries.FILTER_UPGRADE = FILTER_UPGRADE;
        BarelyTetheredRegistries.CHUNK_LOADER_UPGRADE = CHUNK_LOADER_UPGRADE;

        ForgeVersionInit.registerAll(context, ITEMS);
        ForgeVersionInit.registerCreativeTab(context, "main", () -> new ItemStack(TETHER_FRAME.get()), output -> {
            output.accept(TETHER_FRAME.get());
            output.accept(TETHER_CARD.get());
            output.accept(DIMENSIONAL_UPGRADE.get());
            output.accept(SPEED_UPGRADE.get());
            output.accept(FILTER_UPGRADE.get());
            output.accept(CHUNK_LOADER_UPGRADE.get());
        });

        context.registerConfig(ModConfig.Type.COMMON, BarelyTetheredForgeConfig.SPEC);
        ForgeVersionInit.initNetworking();
        ForgeVersionInit.initEvents(context);
        ForgeVersionInit.initClient();
    }
}
