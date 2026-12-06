package com.coregear.item;

import com.coregear.config.CoreGearConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class GravityHammerItem extends SwordItem {
    public GravityHammerItem(Tier tier, int attackDamage, float attackSpeed, Properties properties) {
        super(tier, attackDamage, attackSpeed, properties);
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        boolean result = super.hurtEnemy(stack, target, attacker);
        if (!(attacker.level() instanceof ServerLevel sw) || !isCriticalHit(attacker)) {
            return result;
        }
        CoreGearConfig cfg = CoreGearConfig.get();
        double radius = cfg.gravityHammerShockwaveRadius;
        AABB box = target.getBoundingBox().inflate(radius);

        List<LivingEntity> nearby = sw.getEntitiesOfClass(
                LivingEntity.class,
                box,
                entity -> entity.isAlive()
                        && entity != attacker
                        && !(entity instanceof TamableAnimal tame && tame.isTame() && tame.getOwner() == attacker)
                        && !(entity instanceof Player p && attacker instanceof Player ap && !ap.canHarmPlayer(p))
        );

        Vec3 center = target.position();
        for (LivingEntity entity : nearby) {
            Vec3 push = entity.position().subtract(center);
            double horizLen = Math.hypot(push.x, push.z);
            double dx = horizLen > 0.05 ? (push.x / horizLen) * 0.45 : 0.0;
            double dz = horizLen > 0.05 ? (push.z / horizLen) * 0.45 : 0.0;
            entity.push(dx, cfg.gravityHammerLaunchVelocity, dz);
            entity.hurtMarked = true;
            if (entity != target && cfg.gravityHammerShockwaveDamage > 0.0f) {
                entity.hurt(sw.damageSources().mobAttack(attacker), cfg.gravityHammerShockwaveDamage);
            }
        }

        sw.sendParticles(ParticleTypes.CLOUD, target.getX(), target.getY() + 0.3, target.getZ(),
                24, radius * 0.45, 0.25, radius * 0.45, 0.08);
        sw.sendParticles(ParticleTypes.CRIT, target.getX(), target.getY(0.5), target.getZ(),
                18, radius * 0.4, 0.5, radius * 0.4, 0.12);
        float pitch = 0.85f + sw.random.nextFloat() * 0.25f;
        sw.playSound(null, target.getX(), target.getY(), target.getZ(),
                SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 0.8f, pitch);
        return result;
    }

    private static boolean isCriticalHit(LivingEntity attacker) {
        return attacker.fallDistance > 0.0f
                && !attacker.onGround()
                && !attacker.onClimbable()
                && !attacker.isInWater()
                && !attacker.hasEffect(MobEffects.BLINDNESS)
                && !attacker.isPassenger()
                && !attacker.isSprinting();
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        tooltip.add(Component.translatable("tooltip.coregear.gravity_hammer.1").withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("tooltip.coregear.gravity_hammer.2").withStyle(ChatFormatting.GRAY));
    }
}
