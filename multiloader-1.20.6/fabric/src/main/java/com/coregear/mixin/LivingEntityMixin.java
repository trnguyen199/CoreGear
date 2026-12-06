package com.coregear.mixin;

import com.coregear.effect.AutoSmeltContext;
import com.coregear.effect.CoreGearEffects;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    @Inject(method = "dropAllDeathLoot(Lnet/minecraft/world/damagesource/DamageSource;)V", at = @At("HEAD"))
    private void coregear$beginAutoSmelt(DamageSource damageSource, CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (self.level() instanceof ServerLevel sw
                && damageSource.getEntity() instanceof Player player
                && CoreGearEffects.hasAutoSmelt(player.getMainHandItem())) {
            AutoSmeltContext.ACTIVE_LEVEL.set(sw);
        }
    }

    @Inject(method = "dropAllDeathLoot(Lnet/minecraft/world/damagesource/DamageSource;)V", at = @At("RETURN"))
    private void coregear$endAutoSmelt(DamageSource damageSource, CallbackInfo ci) {
        AutoSmeltContext.ACTIVE_LEVEL.remove();
    }
}
