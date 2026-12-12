package com.barelytethered.neoforge;

import com.barelytethered.client.ClientGuiHelper;
import com.barelytethered.client.ClientTetherCache;
import com.barelytethered.client.TetherFrameRenderer26;
import com.barelytethered.platform.VersionBridge;
import com.barelytethered.platform.VersionBridgeImpl;
import com.barelytethered.world.TetherServerHandlers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandlerUtil;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.energy.EnergyHandlerUtil;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;

import java.util.function.Predicate;

public final class NeoForgeVersionInit {
    private NeoForgeVersionInit() {}

    public static void init() {
        VersionBridge.Holder.init(new VersionBridgeImpl());
    }

    public static void initCommonEvents() {
        NeoForge.EVENT_BUS.addListener((BlockDropsEvent e) -> {
            if (!e.isCanceled()) {
                TetherServerHandlers.onBlockBroken(e.getLevel(), e.getPos());
            }
        });
    }

    public static void sendToServer(CustomPacketPayload payload) {
        ClientPacketDistributor.sendToServer(payload);
    }

    public static void openTetherSettingsScreen(BlockPos pos, String dimensionId) {
        ClientGuiHelper.openTetherSettingsScreen(pos, dimensionId);
    }

    public static void openNetworkManagerScreen(ItemStack cardStack) {
        ClientGuiHelper.openNetworkManagerScreen(cardStack);
    }

    public static int transferItems(ServerLevel srcLevel, BlockPos srcPos, Direction srcFace,
                                    ServerLevel dstLevel, BlockPos dstPos, Direction dstFace,
                                    int maxItems, Predicate<ItemStack> filter) {
        ResourceHandler<ItemResource> src = srcLevel.getCapability(Capabilities.Item.BLOCK, srcPos, srcFace);
        ResourceHandler<ItemResource> dst = dstLevel.getCapability(Capabilities.Item.BLOCK, dstPos, dstFace);
        if (src == null || dst == null) return 0;
        return ResourceHandlerUtil.move(src, dst, res -> filter.test(res.toStack()), maxItems, null);
    }

    public static int transferFluids(ServerLevel srcLevel, BlockPos srcPos, Direction srcFace,
                                     ServerLevel dstLevel, BlockPos dstPos, Direction dstFace,
                                     int maxMb, Predicate<String> fluidIdFilter) {
        ResourceHandler<FluidResource> src = srcLevel.getCapability(Capabilities.Fluid.BLOCK, srcPos, srcFace);
        ResourceHandler<FluidResource> dst = dstLevel.getCapability(Capabilities.Fluid.BLOCK, dstPos, dstFace);
        if (src == null || dst == null) return 0;
        return ResourceHandlerUtil.move(src, dst,
                res -> fluidIdFilter.test(VersionBridge.get().getFluidId(res.getFluid())),
                maxMb, null);
    }

    public static int transferEnergy(ServerLevel srcLevel, BlockPos srcPos, Direction srcFace,
                                     ServerLevel dstLevel, BlockPos dstPos, Direction dstFace,
                                     int maxFe) {
        EnergyHandler src = srcLevel.getCapability(Capabilities.Energy.BLOCK, srcPos, srcFace);
        EnergyHandler dst = dstLevel.getCapability(Capabilities.Energy.BLOCK, dstPos, dstFace);
        if (src == null || dst == null) return 0;
        return EnergyHandlerUtil.move(src, dst, maxFe, null);
    }

    public static void initClient(IEventBus modEventBus) {
        if (FMLEnvironment.getDist().isClient()) {
            NeoForge.EVENT_BUS.addListener((RenderLevelStageEvent.AfterTranslucentBlocks e) ->
                    TetherFrameRenderer26.render(e.getPoseStack()));
            NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut e) ->
                    ClientTetherCache.clear());
            if ("true".equalsIgnoreCase(System.getProperty("barelytethered.smokeExit"))) {
                NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.client.event.ClientTickEvent.Post e) -> {
                    com.barelytethered.BarelyTetheredMod.LOGGER.info("Smoke test passed: Barely Tethered loaded cleanly.");
                    net.minecraft.client.Minecraft.getInstance().stop();
                });
            }
        }
    }
}
