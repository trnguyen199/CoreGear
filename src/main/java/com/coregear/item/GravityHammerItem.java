package com.coregear.item;

import com.coregear.config.CoreGearConfig;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffects;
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
import net.minecraft.util.math.Vec3d;

import java.util.List;

/**
 * Gravity Warhammer: landing a Critical Hit triggers a gravity shockwave that launches nearby enemies upward.
 */
public class GravityHammerItem extends SwordItem {
    public GravityHammerItem(ToolMaterial toolMaterial, Settings settings) {
        super(toolMaterial, settings);
    }

    @Override
    public void postDamageEntity(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        super.postDamageEntity(stack, target, attacker);
        if (!(attacker.getWorld() instanceof ServerWorld serverWorld)) {
            return;
        }
        if (!isCriticalHit(attacker)) {
            return;
        }

        CoreGearConfig cfg = CoreGearConfig.get();
        double radius = cfg.gravityHammerShockwaveRadius;
        Box box = target.getBoundingBox().expand(radius);

        List<LivingEntity> nearby = serverWorld.getEntitiesByClass(
                LivingEntity.class,
                box,
                entity -> entity.isAlive()
                        && entity != attacker
                        && !(entity instanceof TameableEntity tame && tame.isTamed() && tame.getOwner() == attacker)
                        && !(entity instanceof PlayerEntity p && attacker instanceof PlayerEntity ap && !ap.shouldDamagePlayer(p))
        );

        Vec3d center = target.getPos();
        for (LivingEntity entity : nearby) {
            Vec3d push = entity.getPos().subtract(center);
            double horizLen = Math.hypot(push.x, push.z);
            double dx = horizLen > 0.05 ? (push.x / horizLen) * 0.45 : 0.0;
            double dz = horizLen > 0.05 ? (push.z / horizLen) * 0.45 : 0.0;

            entity.addVelocity(dx, cfg.gravityHammerLaunchVelocity, dz);
            entity.velocityModified = true;

            if (entity != target && cfg.gravityHammerShockwaveDamage > 0.0f) {
                entity.damage(serverWorld.getDamageSources().mobAttack(attacker), cfg.gravityHammerShockwaveDamage);
            }
        }

        serverWorld.spawnParticles(
                ParticleTypes.CLOUD,
                target.getX(), target.getY() + 0.3, target.getZ(),
                24, radius * 0.45, 0.25, radius * 0.45, 0.08
        );
        serverWorld.spawnParticles(
                ParticleTypes.CRIT,
                target.getX(), target.getBodyY(0.5), target.getZ(),
                18, radius * 0.4, 0.5, radius * 0.4, 0.12
        );
        float pitch = 0.85f + serverWorld.random.nextFloat() * 0.25f;
        serverWorld.playSound(
                null, target.getX(), target.getY(), target.getZ(),
                SoundEvents.ITEM_MACE_SMASH_GROUND, SoundCategory.PLAYERS,
                0.9f, pitch
        );
    }

    private static boolean isCriticalHit(LivingEntity attacker) {
        return attacker.fallDistance > 0.0f
                && !attacker.isOnGround()
                && !attacker.isClimbing()
                && !attacker.isTouchingWater()
                && !attacker.hasStatusEffect(StatusEffects.BLINDNESS)
                && !attacker.hasVehicle()
                && !attacker.isSprinting();
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        super.appendTooltip(stack, context, tooltip, type);
        tooltip.add(Text.translatable("tooltip.coregear.gravity_hammer.1").formatted(Formatting.AQUA));
        tooltip.add(Text.translatable("tooltip.coregear.gravity_hammer.2").formatted(Formatting.GRAY));
    }
}
