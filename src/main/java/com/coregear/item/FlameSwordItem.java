package com.coregear.item;

import com.coregear.config.CoreGearConfig;
import net.minecraft.entity.LivingEntity;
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

import java.util.List;

/**
 * Flame Greatsword: ignites targets on hit, bursts with flame particles, and auto-smelts meat/ore drops.
 */
public class FlameSwordItem extends SwordItem {
    public FlameSwordItem(ToolMaterial toolMaterial, Settings settings) {
        super(toolMaterial, settings);
    }

    @Override
    public void postDamageEntity(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        super.postDamageEntity(stack, target, attacker);
        CoreGearConfig cfg = CoreGearConfig.get();
        target.setOnFireFor(cfg.flameSwordBurnSeconds);

        if (attacker.getWorld() instanceof ServerWorld serverWorld) {
            if (cfg.flameSwordBonusFireDamage > 0.0f && !target.isFireImmune()) {
                target.damage(serverWorld.getDamageSources().inFire(), cfg.flameSwordBonusFireDamage);
            }
            serverWorld.spawnParticles(
                    ParticleTypes.FLAME,
                    target.getX(), target.getBodyY(0.5), target.getZ(),
                    14, 0.35, 0.4, 0.35, 0.04
            );
            float pitch = 0.9f + serverWorld.random.nextFloat() * 0.25f;
            serverWorld.playSound(
                    null, target.getX(), target.getY(), target.getZ(),
                    SoundEvents.ITEM_FIRECHARGE_USE, SoundCategory.PLAYERS,
                    0.7f, pitch
            );
        }
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        super.appendTooltip(stack, context, tooltip, type);
        tooltip.add(Text.translatable("tooltip.coregear.flame_sword.1").formatted(Formatting.RED));
        tooltip.add(Text.translatable("tooltip.coregear.flame_sword.2").formatted(Formatting.GOLD));
    }
}
