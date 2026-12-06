package com.coregear.mixin.client;

import com.coregear.effect.CoreGearEffects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
    @Shadow
    @Final
    Minecraft minecraft;

    @ModifyConstant(method = "pick", constant = @Constant(doubleValue = 3.0), require = 0)
    private double coregear$extendAttackReach(double original) {
        if (this.minecraft.player != null) {
            return original + CoreGearEffects.getReachBonus(this.minecraft.player);
        }
        return original;
    }

    @ModifyConstant(method = "pick", constant = @Constant(doubleValue = 9.0), require = 0)
    private double coregear$extendAttackReachSquared(double original) {
        if (this.minecraft.player != null) {
            double reach = 3.0 + CoreGearEffects.getReachBonus(this.minecraft.player);
            return reach * reach;
        }
        return original;
    }
}
