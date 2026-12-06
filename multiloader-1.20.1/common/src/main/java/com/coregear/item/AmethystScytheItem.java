package com.coregear.item;

import com.coregear.config.CoreGearConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class AmethystScytheItem extends SwordItem {
    public AmethystScytheItem(Tier tier, int attackDamage, float attackSpeed, Properties properties) {
        super(tier, attackDamage, attackSpeed, properties);
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        boolean result = super.hurtEnemy(stack, target, attacker);
        if (!(attacker.level() instanceof ServerLevel sw)) {
            return result;
        }
        CoreGearConfig cfg = CoreGearConfig.get();
        double radius = cfg.amethystScytheSweepRadius;
        float sweepDamage = Math.max(2.0f, (getTier().getAttackDamageBonus() + 4.0f) * cfg.amethystScytheSweepDamageRatio);

        AABB box = target.getBoundingBox().inflate(radius, 0.75, radius);
        List<LivingEntity> nearby = sw.getEntitiesOfClass(
                LivingEntity.class,
                box,
                entity -> entity.isAlive()
                        && entity != attacker
                        && entity != target
                        && !(entity instanceof TamableAnimal tame && tame.isTame() && tame.getOwner() == attacker)
                        && !(entity instanceof Player p && attacker instanceof Player ap && !ap.canHarmPlayer(p))
        );

        for (LivingEntity enemy : nearby) {
            enemy.hurt(sw.damageSources().mobAttack(attacker), sweepDamage);
        }

        sw.sendParticles(ParticleTypes.SWEEP_ATTACK, target.getX(), target.getY(0.5), target.getZ(),
                2, 0.3, 0.1, 0.3, 0.0);
        sw.sendParticles(ParticleTypes.END_ROD, target.getX(), target.getY(0.5), target.getZ(),
                10, 0.6, 0.4, 0.6, 0.04);
        float pitch = 0.95f + sw.random.nextFloat() * 0.25f;
        sw.playSound(null, target.getX(), target.getY(), target.getZ(),
                SoundEvents.AMETHYST_CLUSTER_HIT, SoundSource.PLAYERS, 0.85f, pitch);
        return result;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        tooltip.add(Component.translatable("tooltip.coregear.amethyst_scythe.1").withStyle(ChatFormatting.LIGHT_PURPLE));
        tooltip.add(Component.translatable("tooltip.coregear.amethyst_scythe.2").withStyle(ChatFormatting.GRAY));
    }
}
