package com.coregear.item;

import com.coregear.config.CoreGearConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.function.Consumer;

public class FlameSwordItem extends Item {
    public FlameSwordItem(Properties properties) {
        super(properties);
    }

    @Override
    public void postHurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        super.postHurtEnemy(stack, target, attacker);
        CoreGearConfig cfg = CoreGearConfig.get();
        target.igniteForSeconds(cfg.flameSwordBurnSeconds);
        if (attacker.level() instanceof ServerLevel sw) {
            if (cfg.flameSwordBonusFireDamage > 0.0f && !target.fireImmune()) {
                target.hurtServer(sw, sw.damageSources().inFire(), cfg.flameSwordBonusFireDamage);
            }
            sw.sendParticles(ParticleTypes.FLAME, target.getX(), target.getY(0.5), target.getZ(),
                    14, 0.35, 0.4, 0.35, 0.04);
            float pitch = 0.9f + sw.getRandom().nextFloat() * 0.25f;
            sw.playSound(null, target.getX(), target.getY(), target.getZ(),
                    SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 0.7f, pitch);
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, display, tooltip, flag);
        tooltip.accept(Component.translatable("tooltip.coregear.flame_sword.1").withStyle(ChatFormatting.RED));
        tooltip.accept(Component.translatable("tooltip.coregear.flame_sword.2").withStyle(ChatFormatting.GOLD));
    }
}

