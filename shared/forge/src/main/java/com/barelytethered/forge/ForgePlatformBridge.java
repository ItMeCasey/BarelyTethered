package com.barelytethered.forge;

import com.barelytethered.network.NetworkActionPayload;
import com.barelytethered.network.TetherNodeUpdatePayload;
import com.barelytethered.network.TetherPayloads;
import com.barelytethered.network.TetherSyncPayload;
import com.barelytethered.platform.PlatformBridge;
import com.barelytethered.platform.VersionBridge;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;

import java.util.function.Predicate;

public class ForgePlatformBridge implements PlatformBridge {

    @Override
    public void sendSyncToPlayer(ServerPlayer player, TetherSyncPayload payload) {
        ForgeVersionInit.sendToPlayer(player, new TetherPayloads.SyncPacket(payload));
    }

    @Override
    public void broadcastSyncToAll(MinecraftServer server, TetherSyncPayload payload) {
        ForgeVersionInit.sendToAll(new TetherPayloads.SyncPacket(payload));
    }

    @Override
    public void sendNodeUpdateToServer(TetherNodeUpdatePayload payload) {
        ForgeVersionInit.sendToServer(new TetherPayloads.NodeUpdatePacket(payload));
    }

    @Override
    public void sendNetworkActionToServer(NetworkActionPayload payload) {
        ForgeVersionInit.sendToServer(new TetherPayloads.NetworkActionPacket(payload));
    }

    @Override
    public void openTetherSettingsScreen(BlockPos pos, String dimensionId) {
        ForgeVersionInit.openTetherSettingsScreen(pos, dimensionId);
    }

    @Override
    public void openNetworkManagerScreen(ItemStack cardStack) {
        ForgeVersionInit.openNetworkManagerScreen(cardStack);
    }

    @Override
    public int transferItems(ServerLevel srcLevel, BlockPos srcPos, Direction srcFace,
                             ServerLevel dstLevel, BlockPos dstPos, Direction dstFace,
                             int maxItems, Predicate<ItemStack> filter) {
        BlockEntity srcBe = srcLevel.getBlockEntity(srcPos);
        BlockEntity dstBe = dstLevel.getBlockEntity(dstPos);
        if (srcBe == null || dstBe == null) return 0;

        IItemHandler src = srcBe.getCapability(ForgeCapabilities.ITEM_HANDLER, srcFace).orElse(null);
        IItemHandler dst = dstBe.getCapability(ForgeCapabilities.ITEM_HANDLER, dstFace).orElse(null);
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

    @Override
    public int transferFluids(ServerLevel srcLevel, BlockPos srcPos, Direction srcFace,
                              ServerLevel dstLevel, BlockPos dstPos, Direction dstFace,
                              int maxMb, Predicate<String> fluidIdFilter) {
        BlockEntity srcBe = srcLevel.getBlockEntity(srcPos);
        BlockEntity dstBe = dstLevel.getBlockEntity(dstPos);
        if (srcBe == null || dstBe == null) return 0;

        IFluidHandler src = srcBe.getCapability(ForgeCapabilities.FLUID_HANDLER, srcFace).orElse(null);
        IFluidHandler dst = dstBe.getCapability(ForgeCapabilities.FLUID_HANDLER, dstFace).orElse(null);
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
            src.fill(new FluidStack(drained, drained.getAmount() - filled), IFluidHandler.FluidAction.EXECUTE);
        }
        return filled;
    }

    @Override
    public int transferEnergy(ServerLevel srcLevel, BlockPos srcPos, Direction srcFace,
                              ServerLevel dstLevel, BlockPos dstPos, Direction dstFace,
                              int maxFe) {
        BlockEntity srcBe = srcLevel.getBlockEntity(srcPos);
        BlockEntity dstBe = dstLevel.getBlockEntity(dstPos);
        if (srcBe == null || dstBe == null) return 0;

        IEnergyStorage src = srcBe.getCapability(ForgeCapabilities.ENERGY, srcFace).orElse(null);
        IEnergyStorage dst = dstBe.getCapability(ForgeCapabilities.ENERGY, dstFace).orElse(null);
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
}
