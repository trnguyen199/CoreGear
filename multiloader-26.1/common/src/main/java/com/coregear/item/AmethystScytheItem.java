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
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.phys.AABB;

import java.util.List;
import java.util.function.Consumer;

public class AmethystScytheItem extends Item {
    private final ToolMaterial material;

    public AmethystScytheItem(ToolMaterial tier, Properties properties) {
        super(properties);
        this.material = tier;
    }

    @Override
    public void postHurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        super.postHurtEnemy(stack, target, attacker);
        if (!(attacker.level() instanceof ServerLevel sw)) {
            return;
        }
        CoreGearConfig cfg = CoreGearConfig.get();
        double radius = cfg.amethystScytheSweepRadius;
        float sweepDamage = Math.max(2.0f, (this.material.attackDamageBonus() + 4.0f) * cfg.amethystScytheSweepDamageRatio);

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
            enemy.hurtServer(sw, sw.damageSources().mobAttack(attacker), sweepDamage);
        }

        sw.sendParticles(ParticleTypes.SWEEP_ATTACK, target.getX(), target.getY(0.5), target.getZ(),
                2, 0.3, 0.1, 0.3, 0.0);
        sw.sendParticles(ParticleTypes.END_ROD, target.getX(), target.getY(0.5), target.getZ(),
                10, 0.6, 0.4, 0.6, 0.04);
        float pitch = 0.95f + sw.getRandom().nextFloat() * 0.25f;
        sw.playSound(null, target.getX(), target.getY(), target.getZ(),
                SoundEvents.AMETHYST_CLUSTER_HIT, SoundSource.PLAYERS, 0.85f, pitch);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, display, tooltip, flag);
        tooltip.accept(Component.translatable("tooltip.coregear.amethyst_scythe.1").withStyle(ChatFormatting.LIGHT_PURPLE));
        tooltip.accept(Component.translatable("tooltip.coregear.amethyst_scythe.2").withStyle(ChatFormatting.GRAY));
    }
}

