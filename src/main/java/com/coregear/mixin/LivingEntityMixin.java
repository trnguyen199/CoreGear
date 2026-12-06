package com.coregear.mixin;

import com.coregear.effect.AutoSmeltContext;
import com.coregear.effect.CoreGearEffects;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Marks mob loot generation for auto-smelting when killed with Flame Sword or Smelting Core.
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    @Inject(method = "dropLoot", at = @At("HEAD"))
    private void coregear$beginAutoSmelt(DamageSource damageSource, boolean causedByPlayer, CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (self.getWorld() instanceof ServerWorld serverWorld
                && damageSource.getAttacker() instanceof PlayerEntity player
                && CoreGearEffects.hasAutoSmelt(player.getMainHandStack())) {
            AutoSmeltContext.ACTIVE_WORLD.set(serverWorld);
        }
    }

    @Inject(method = "dropLoot", at = @At("RETURN"))
    private void coregear$endAutoSmelt(DamageSource damageSource, boolean causedByPlayer, CallbackInfo ci) {
        AutoSmeltContext.ACTIVE_WORLD.remove();
    }
}
