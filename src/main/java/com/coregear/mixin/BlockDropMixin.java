package com.coregear.mixin;

import com.coregear.effect.CoreGearEffects;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;

/**
 * Auto-smelts mined block drops (e.g., raw ores) when broken with Flame Sword or a tool socketed with Smelting Core.
 */
@Mixin(Block.class)
public abstract class BlockDropMixin {
    @Inject(
            method = "getDroppedStacks(Lnet/minecraft/block/BlockState;Lnet/minecraft/server/world/ServerWorld;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/entity/BlockEntity;Lnet/minecraft/entity/Entity;Lnet/minecraft/item/ItemStack;)Ljava/util/List;",
            at = @At("RETURN"),
            cancellable = true
    )
    private static void coregear$autoSmeltBlockDrops(
            BlockState state,
            ServerWorld world,
            BlockPos pos,
            BlockEntity blockEntity,
            Entity entity,
            ItemStack stack,
            CallbackInfoReturnable<List<ItemStack>> cir) {
        if (!CoreGearEffects.hasAutoSmelt(stack)) {
            return;
        }
        List<ItemStack> original = cir.getReturnValue();
        if (original == null || original.isEmpty()) {
            return;
        }

        boolean smeltedAny = false;
        List<ItemStack> updated = new ArrayList<>(original.size());
        for (ItemStack drop : original) {
            ItemStack smelted = CoreGearEffects.trySmelt(world, drop);
            if (!ItemStack.areItemsAndComponentsEqual(drop, smelted)) {
                smeltedAny = true;
            }
            updated.add(smelted);
        }

        if (smeltedAny) {
            world.spawnParticles(
                    ParticleTypes.FLAME,
                    pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                    6, 0.25, 0.25, 0.25, 0.02
            );
            cir.setReturnValue(updated);
        }
    }
}
