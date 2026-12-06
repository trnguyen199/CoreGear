package com.coregear.mixin.client;

import com.coregear.effect.CoreGearEffects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MultiPlayerGameMode.class)
public abstract class ClientPlayerInteractionManagerMixin {
    @Shadow
    @Final
    private Minecraft minecraft;

    @Inject(method = "getPickRange", at = @At("RETURN"), cancellable = true)
    private void coregear$applyReachBonus(CallbackInfoReturnable<Float> cir) {
        if (this.minecraft.player != null) {
            double bonus = CoreGearEffects.getReachBonus(this.minecraft.player);
            if (bonus > 0.0) {
                cir.setReturnValue((float) Math.min(6.0, cir.getReturnValueF() + bonus));
            }
        }
    }
}
