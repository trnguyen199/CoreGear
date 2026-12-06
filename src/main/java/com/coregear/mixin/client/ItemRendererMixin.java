package com.coregear.mixin.client;

import com.coregear.item.FlameSwordItem;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Renders FlameSwordItem at fullbright emissive light so the blade glows vividly in dark caves and at night.
 */
@Mixin(ItemRenderer.class)
public abstract class ItemRendererMixin {
    @ModifyVariable(
            method = "renderItem(Lnet/minecraft/item/ItemStack;Lnet/minecraft/client/render/model/json/ModelTransformationMode;ZLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;IILnet/minecraft/client/render/model/BakedModel;)V",
            at = @At("HEAD"),
            argsOnly = true,
            ordinal = 0
    )
    private int coregear$fullbrightFlameSword(int light, @Local(argsOnly = true) ItemStack stack) {
        if (stack != null && stack.getItem() instanceof FlameSwordItem) {
            return LightmapTextureManager.MAX_LIGHT_COORDINATE;
        }
        return light;
    }
}
