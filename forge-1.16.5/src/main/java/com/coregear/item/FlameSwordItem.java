package com.coregear.item;

import com.coregear.config.CoreGearConfig;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.IItemTier;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

import javax.annotation.Nullable;
import java.util.List;

public class FlameSwordItem extends SwordItem {
    public FlameSwordItem(IItemTier tier, int attackDamage, float attackSpeed, Properties properties) {
        super(tier, attackDamage, attackSpeed, properties);
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        boolean result = super.hurtEnemy(stack, target, attacker);
        CoreGearConfig cfg = CoreGearConfig.get();
        target.setSecondsOnFire(cfg.flameSwordBurnSeconds);
        if (attacker.level instanceof ServerWorld) {
            ServerWorld sw = (ServerWorld) attacker.level;
            if (cfg.flameSwordBonusFireDamage > 0.0f && !target.fireImmune()) {
                target.hurt(DamageSource.IN_FIRE, cfg.flameSwordBonusFireDamage);
            }
            sw.sendParticles(ParticleTypes.FLAME, target.getX(), target.getY(0.5), target.getZ(),
                    14, 0.35, 0.4, 0.35, 0.04);
            float pitch = 0.9f + sw.random.nextFloat() * 0.25f;
            sw.playSound(null, target.getX(), target.getY(), target.getZ(),
                    SoundEvents.FIRECHARGE_USE, SoundCategory.PLAYERS, 0.7f, pitch);
        }
        return result;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable World world, List<ITextComponent> tooltip, ITooltipFlag flag) {
        super.appendHoverText(stack, world, tooltip, flag);
        tooltip.add(new TranslationTextComponent("tooltip.coregear.flame_sword.1").withStyle(TextFormatting.RED));
        tooltip.add(new TranslationTextComponent("tooltip.coregear.flame_sword.2").withStyle(TextFormatting.GOLD));
    }
}
