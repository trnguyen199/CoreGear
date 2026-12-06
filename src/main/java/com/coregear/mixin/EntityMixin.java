package com.coregear.mixin;

import com.coregear.effect.AutoSmeltContext;
import com.coregear.effect.CoreGearEffects;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Smelts dropped stacks when AutoSmeltContext is active during mob loot generation.
 */
@Mixin(Entity.class)
public abstract class EntityMixin {
    @ModifyVariable(
            method = "dropStack(Lnet/minecraft/item/ItemStack;F)Lnet/minecraft/entity/ItemEntity;",
            at = @At("HEAD"),
            argsOnly = true
    )
    private ItemStack coregear$smeltMobDrop(ItemStack stack) {
        ServerWorld world = AutoSmeltContext.ACTIVE_WORLD.get();
        if (world != null && !stack.isEmpty()) {
            return CoreGearEffects.trySmelt(world, stack);
        }
        return stack;
    }
}
