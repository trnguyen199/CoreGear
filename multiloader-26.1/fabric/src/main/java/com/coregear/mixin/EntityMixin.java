package com.coregear.mixin;

import com.coregear.effect.AutoSmeltContext;
import com.coregear.effect.CoreGearEffects;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Entity.class)
public abstract class EntityMixin {
    @ModifyVariable(
            method = "spawnAtLocation(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/item/ItemStack;F)Lnet/minecraft/world/entity/item/ItemEntity;",
            at = @At("HEAD"),
            argsOnly = true
    )
    private ItemStack coregear$smeltMobDrop(ItemStack stack) {
        ServerLevel level = AutoSmeltContext.ACTIVE_LEVEL.get();
        if (level != null && !stack.isEmpty()) {
            return CoreGearEffects.trySmelt(level, stack);
        }
        return stack;
    }
}

