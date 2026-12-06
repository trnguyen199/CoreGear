package com.coregear.item;

import com.coregear.config.CoreGearConfig;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolMaterial;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.Box;

import java.util.List;

/**
 * Amethyst Scythe: delivers a wide crystalline sweep hitting nearby enemies around the target.
 */
public class AmethystScytheItem extends SwordItem {
    public AmethystScytheItem(ToolMaterial toolMaterial, Settings settings) {
        super(toolMaterial, settings);
    }

    @Override
    public void postDamageEntity(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        super.postDamageEntity(stack, target, attacker);
        if (!(attacker.getWorld() instanceof ServerWorld serverWorld)) {
            return;
        }

        CoreGearConfig cfg = CoreGearConfig.get();
        double radius = cfg.amethystScytheSweepRadius;
        float sweepDamage = Math.max(2.0f, (getMaterial().getAttackDamage() + 4.0f) * cfg.amethystScytheSweepDamageRatio);

        Box box = target.getBoundingBox().expand(radius, 0.75, radius);
        List<LivingEntity> nearby = serverWorld.getEntitiesByClass(
                LivingEntity.class,
                box,
                entity -> entity.isAlive()
                        && entity != attacker
                        && entity != target
                        && !(entity instanceof TameableEntity tame && tame.isTamed() && tame.getOwner() == attacker)
                        && !(entity instanceof PlayerEntity p && attacker instanceof PlayerEntity ap && !ap.shouldDamagePlayer(p))
        );

        for (LivingEntity enemy : nearby) {
            enemy.damage(serverWorld.getDamageSources().mobAttack(attacker), sweepDamage);
        }

        serverWorld.spawnParticles(
                ParticleTypes.SWEEP_ATTACK,
                target.getX(), target.getBodyY(0.5), target.getZ(),
                2, 0.3, 0.1, 0.3, 0.0
        );
        serverWorld.spawnParticles(
                ParticleTypes.END_ROD,
                target.getX(), target.getBodyY(0.5), target.getZ(),
                10, 0.6, 0.4, 0.6, 0.04
        );
        float pitch = 0.95f + serverWorld.random.nextFloat() * 0.25f;
        serverWorld.playSound(
                null, target.getX(), target.getY(), target.getZ(),
                SoundEvents.BLOCK_AMETHYST_CLUSTER_HIT, SoundCategory.PLAYERS,
                0.85f, pitch
        );
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        super.appendTooltip(stack, context, tooltip, type);
        tooltip.add(Text.translatable("tooltip.coregear.amethyst_scythe.1").formatted(Formatting.LIGHT_PURPLE));
        tooltip.add(Text.translatable("tooltip.coregear.amethyst_scythe.2").formatted(Formatting.GRAY));
    }
}
