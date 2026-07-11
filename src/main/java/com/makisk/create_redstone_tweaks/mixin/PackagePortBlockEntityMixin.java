package com.makisk.create_redstone_tweaks.mixin;

import com.simibubi.create.content.logistics.packagePort.PackagePortBlockEntity;
import com.simibubi.create.content.logistics.packagePort.frogport.FrogportBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.makisk.create_redstone_tweaks.content.RedstoneMode;
import com.makisk.create_redstone_tweaks.content.IFrogportRedstoneExtension;

@Mixin(PackagePortBlockEntity.class)
public class PackagePortBlockEntityMixin {

    @Inject(method = "isBackedUp", at = @At("HEAD"), cancellable = true)
    private void onIsBackedUp(CallbackInfoReturnable<Boolean> cir) {
        Object self = this;
        if (self instanceof FrogportBlockEntity frogport) {
            if (frogport.getLevel() != null && frogport.getLevel().hasNeighborSignal(frogport.getBlockPos())) {
                RedstoneMode mode = ((IFrogportRedstoneExtension) frogport).getRedstoneMode();
                if (mode == RedstoneMode.DISABLED_ON_SIGNAL || mode == RedstoneMode.NO_RECEIVE_ON_SIGNAL) {
                    cir.setReturnValue(true);
                }
            }
        }
    }
}
