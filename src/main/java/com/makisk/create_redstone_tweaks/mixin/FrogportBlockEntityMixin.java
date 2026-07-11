package com.makisk.create_redstone_tweaks.mixin;

import com.simibubi.create.content.logistics.packagePort.frogport.FrogportBlockEntity;
import com.simibubi.create.content.logistics.packagePort.PackagePortBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.core.HolderLookup;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.makisk.create_redstone_tweaks.content.RedstoneMode;
import com.makisk.create_redstone_tweaks.content.IFrogportRedstoneExtension;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import java.util.List;
import net.minecraft.network.chat.Component;

@Mixin(FrogportBlockEntity.class)
public abstract class FrogportBlockEntityMixin extends PackagePortBlockEntity implements IFrogportRedstoneExtension, IHaveGoggleInformation {

    @Unique
    private RedstoneMode create_redstone_tweaks$mode = RedstoneMode.DEFAULT;

    @Unique
    private boolean create_redstone_tweaks$powered = false;

    public FrogportBlockEntityMixin(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public RedstoneMode getRedstoneMode() {
        return this.create_redstone_tweaks$mode;
    }

    @Override
    public void setRedstoneMode(RedstoneMode mode) {
        this.create_redstone_tweaks$mode = mode;
    }

    @Override
    public boolean isPowered() {
        return this.create_redstone_tweaks$powered;
    }

    @Override
    public void setPowered(boolean powered) {
        this.create_redstone_tweaks$powered = powered;
    }

    @Inject(method = "write", at = @At("TAIL"))
    private void onWrite(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket, CallbackInfo ci) {
        tag.putInt("FrogportRedstoneMode", this.create_redstone_tweaks$mode.ordinal());
        tag.putBoolean("FrogportRedstonePowered", this.create_redstone_tweaks$powered);
    }

    @Override
    public void writeSafe(CompoundTag tag, HolderLookup.Provider registries) {
        super.writeSafe(tag, registries);
        tag.putInt("FrogportRedstoneMode", this.create_redstone_tweaks$mode.ordinal());
    }

    @Inject(method = "read", at = @At("TAIL"))
    private void onRead(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket, CallbackInfo ci) {
        if (tag.contains("FrogportRedstoneMode")) {
            int ordinal = tag.getInt("FrogportRedstoneMode");
            if (ordinal >= 0 && ordinal < RedstoneMode.values().length) {
                this.create_redstone_tweaks$mode = RedstoneMode.values()[ordinal];
            }
        }
        if (tag.contains("FrogportRedstonePowered")) {
            this.create_redstone_tweaks$powered = tag.getBoolean("FrogportRedstonePowered");
        }
    }

    @Inject(method = "tryPullingFromOwnAndAdjacentInventories", at = @At("HEAD"), cancellable = true)
    private void onTryPulling(CallbackInfo ci) {
        if (this.level != null && this.level.hasNeighborSignal(this.worldPosition)) {
            if (this.create_redstone_tweaks$mode == RedstoneMode.DISABLED_ON_SIGNAL || 
                this.create_redstone_tweaks$mode == RedstoneMode.NO_SEND_ON_SIGNAL) {
                ci.cancel();
            }
        }
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        com.simibubi.create.foundation.utility.CreateLang.builder()
            .add(net.minecraft.network.chat.Component.translatable("gui.create_redstone_tweaks.title"))
            .forGoggles(tooltip);
        com.simibubi.create.foundation.utility.CreateLang.text("")
            .add(this.create_redstone_tweaks$mode.getTranslatedName().copy().withStyle(net.minecraft.ChatFormatting.YELLOW))
            .style(net.minecraft.ChatFormatting.GRAY)
            .forGoggles(tooltip, 1);
        return true;
    }
}
