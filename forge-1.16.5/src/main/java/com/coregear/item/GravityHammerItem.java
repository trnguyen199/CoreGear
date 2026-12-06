package com.coregear.item;

import com.coregear.config.CoreGearConfig;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.IItemTier;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.potion.Effects;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

import javax.annotation.Nullable;
import java.util.List;

public class GravityHammerItem extends SwordItem {
    public GravityHammerItem(IItemTier tier, int attackDamage, float attackSpeed, Properties properties) {
        super(tier, attackDamage, attackSpeed, properties);
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        boolean result = super.hurtEnemy(stack, target, attacker);
        if (!(attacker.level instanceof ServerWorld) || !isCriticalHit(attacker)) {
            return result;
        }
        ServerWorld sw = (ServerWorld) attacker.level;
        CoreGearConfig cfg = CoreGearConfig.get();
        double radius = cfg.gravityHammerShockwaveRadius;
        AxisAlignedBB box = target.getBoundingBox().inflate(radius);

        List<LivingEntity> nearby = sw.getLoadedEntitiesOfClass(LivingEntity.class, box, entity -> {
            if (!entity.isAlive() || entity == attacker) return false;
            if (entity instanceof TameableEntity && ((TameableEntity) entity).isTame()
                    && ((TameableEntity) entity).getOwner() == attacker) return false;
            if (entity instanceof PlayerEntity && attacker instanceof PlayerEntity
                    && !((PlayerEntity) attacker).canHarmPlayer((PlayerEntity) entity)) return false;
            return true;
        });

        Vector3d center = target.position();
        for (LivingEntity entity : nearby) {
            Vector3d push = entity.position().subtract(center);
            double horizLen = Math.hypot(push.x, push.z);
            double dx = horizLen > 0.05 ? (push.x / horizLen) * 0.45 : 0.0;
            double dz = horizLen > 0.05 ? (push.z / horizLen) * 0.45 : 0.0;
            entity.push(dx, cfg.gravityHammerLaunchVelocity, dz);
            entity.hurtMarked = true;
            if (entity != target && cfg.gravityHammerShockwaveDamage > 0.0f) {
                DamageSource src = attacker instanceof PlayerEntity
                        ? DamageSource.playerAttack((PlayerEntity) attacker)
                        : DamageSource.mobAttack(attacker);
                entity.hurt(src, cfg.gravityHammerShockwaveDamage);
            }
        }

        sw.sendParticles(ParticleTypes.CLOUD, target.getX(), target.getY() + 0.3, target.getZ(),
                24, radius * 0.45, 0.25, radius * 0.45, 0.08);
        sw.sendParticles(ParticleTypes.CRIT, target.getX(), target.getY(0.5), target.getZ(),
                18, radius * 0.4, 0.5, radius * 0.4, 0.12);
        float pitch = 0.85f + sw.random.nextFloat() * 0.25f;
        sw.playSound(null, target.getX(), target.getY(), target.getZ(),
                SoundEvents.ANVIL_LAND, SoundCategory.PLAYERS, 0.7f, pitch);
        return result;
    }

    private static boolean isCriticalHit(LivingEntity attacker) {
        return attacker.fallDistance > 0.0f
                && !attacker.isOnGround()
                && !attacker.onClimbable()
                && !attacker.isInWater()
                && !attacker.hasEffect(Effects.BLINDNESS)
                && !attacker.isPassenger()
                && !attacker.isSprinting();
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable World world, List<ITextComponent> tooltip, ITooltipFlag flag) {
        super.appendHoverText(stack, world, tooltip, flag);
        tooltip.add(new TranslationTextComponent("tooltip.coregear.gravity_hammer.1").withStyle(TextFormatting.AQUA));
        tooltip.add(new TranslationTextComponent("tooltip.coregear.gravity_hammer.2").withStyle(TextFormatting.GRAY));
    }
}
