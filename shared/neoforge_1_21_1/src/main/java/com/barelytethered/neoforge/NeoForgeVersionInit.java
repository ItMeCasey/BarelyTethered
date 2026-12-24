package com.barelytethered.neoforge;

import com.barelytethered.client.ClientTetherCache;
import com.barelytethered.client.TetherFrameRenderer121;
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
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.function.Predicate;

public final class NeoForgeVersionInit {
    private NeoForgeVersionInit() {}

    public static void init() {
        VersionBridge.Holder.init(new VersionBridgeImpl());
    }

    public static void initCommonEvents() {
        NeoForge.EVENT_BUS.addListener((BlockEvent.BreakEvent e) -> {
            if (!e.isCanceled() && e.getLevel() instanceof ServerLevel sl) {
                TetherServerHandlers.onBlockBroken(sl, e.getPos());
            }
        });
    }

    public static void sendToServer(CustomPacketPayload payload) {
        PacketDistributor.sendToServer(payload);
    }

    public static void openTetherSettingsScreen(BlockPos pos, String dimensionId) {
        NeoForgeClientScreens.openTetherSettings(pos, dimensionId);
    }

    public static void openNetworkManagerScreen(ItemStack cardStack) {
        NeoForgeClientScreens.openNetworkManager(cardStack);
    }

    public static int transferItems(ServerLevel srcLevel, BlockPos srcPos, Direction srcFace,
                                    ServerLevel dstLevel, BlockPos dstPos, Direction dstFace,
                                    int maxItems, Predicate<ItemStack> filter) {
        IItemHandler src = srcLevel.getCapability(Capabilities.ItemHandler.BLOCK, srcPos, srcFace);
        IItemHandler dst = dstLevel.getCapability(Capabilities.ItemHandler.BLOCK, dstPos, dstFace);
        if (src == null || dst == null) return 0;

        int moved = 0;
        for (int slot = 0; slot < src.getSlots() && moved < maxItems; slot++) {
            ItemStack inSlot = src.getStackInSlot(slot);
            if (inSlot.isEmpty() || !filter.test(inSlot)) continue;
            int toPull = Math.min(maxItems - moved, inSlot.getCount());
            ItemStack simulated = src.extractItem(slot, toPull, true);
            if (simulated.isEmpty()) continue;
            ItemStack remainder = ItemHandlerHelper.insertItemStacked(dst, simulated.copy(), true);
            int accepted = simulated.getCount() - remainder.getCount();
            if (accepted > 0) {
                ItemStack pulled = src.extractItem(slot, accepted, false);
                int count = pulled.getCount();
                ItemStack refused = ItemHandlerHelper.insertItemStacked(dst, pulled, false);
                moved += count - refused.getCount();
                if (!refused.isEmpty()) {
                    // it took less than it said it would: put the rest back
                    ItemStack left = ItemHandlerHelper.insertItemStacked(src, refused, false);
                    if (!left.isEmpty()) net.minecraft.world.Containers.dropItemStack(srcLevel, srcPos.getX(), srcPos.getY() + 1, srcPos.getZ(), left);
                    break;
                }
            }
        }
        return moved;
    }

    public static int transferFluids(ServerLevel srcLevel, BlockPos srcPos, Direction srcFace,
                                     ServerLevel dstLevel, BlockPos dstPos, Direction dstFace,
                                     int maxMb, Predicate<String> fluidIdFilter) {
        IFluidHandler src = srcLevel.getCapability(Capabilities.FluidHandler.BLOCK, srcPos, srcFace);
        IFluidHandler dst = dstLevel.getCapability(Capabilities.FluidHandler.BLOCK, dstPos, dstFace);
        if (src == null || dst == null) return 0;

        FluidStack drainedSim = src.drain(maxMb, IFluidHandler.FluidAction.SIMULATE);
        if (drainedSim.isEmpty()) return 0;
        String fluidId = VersionBridge.get().getFluidId(drainedSim.getFluid());
        if (!fluidIdFilter.test(fluidId)) return 0;

        int filledSim = dst.fill(drainedSim, IFluidHandler.FluidAction.SIMULATE);
        if (filledSim <= 0) return 0;
        FluidStack drained = src.drain(filledSim, IFluidHandler.FluidAction.EXECUTE);
        int filled = dst.fill(drained.copy(), IFluidHandler.FluidAction.EXECUTE);
        if (filled < drained.getAmount()) {
            src.fill(drained.copyWithAmount(drained.getAmount() - filled), IFluidHandler.FluidAction.EXECUTE);
        }
        return filled;
    }

    public static int transferEnergy(ServerLevel srcLevel, BlockPos srcPos, Direction srcFace,
                                     ServerLevel dstLevel, BlockPos dstPos, Direction dstFace,
                                     int maxFe) {
        IEnergyStorage src = srcLevel.getCapability(Capabilities.EnergyStorage.BLOCK, srcPos, srcFace);
        IEnergyStorage dst = dstLevel.getCapability(Capabilities.EnergyStorage.BLOCK, dstPos, dstFace);
        if (src == null || dst == null || !src.canExtract() || !dst.canReceive()) return 0;

        int extractedSim = src.extractEnergy(maxFe, true);
        if (extractedSim <= 0) return 0;
        int receivedSim = dst.receiveEnergy(extractedSim, true);
        if (receivedSim <= 0) return 0;
        int extracted = src.extractEnergy(receivedSim, false);
        int received = dst.receiveEnergy(extracted, false);
        if (received < extracted) {
            src.receiveEnergy(extracted - received, false);
        }
        return received;
    }

    public static void initClient(IEventBus modEventBus) {
        if (FMLEnvironment.dist.isClient()) {
            NeoForge.EVENT_BUS.addListener((RenderLevelStageEvent e) -> {
                if (e.getStage() == RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) {
                    TetherFrameRenderer121.render(e.getPoseStack(), e.getCamera());
                }
            });
            NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut e) ->
                    ClientTetherCache.clear());
        }
    }
}
