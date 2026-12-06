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
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

import javax.annotation.Nullable;
import java.util.List;

public class AmethystScytheItem extends SwordItem {
    public AmethystScytheItem(IItemTier tier, int attackDamage, float attackSpeed, Properties properties) {
        super(tier, attackDamage, attackSpeed, properties);
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        boolean result = super.hurtEnemy(stack, target, attacker);
        if (!(attacker.level instanceof ServerWorld)) {
            return result;
        }
        ServerWorld sw = (ServerWorld) attacker.level;
        CoreGearConfig cfg = CoreGearConfig.get();
        double radius = cfg.amethystScytheSweepRadius;
        float sweepDamage = Math.max(2.0f, (getTier().getAttackDamageBonus() + 4.0f) * cfg.amethystScytheSweepDamageRatio);

        AxisAlignedBB box = target.getBoundingBox().inflate(radius, 0.75, radius);
        List<LivingEntity> nearby = sw.getLoadedEntitiesOfClass(LivingEntity.class, box, entity -> {
            if (!entity.isAlive() || entity == attacker || entity == target) return false;
            if (entity instanceof TameableEntity && ((TameableEntity) entity).isTame()
                    && ((TameableEntity) entity).getOwner() == attacker) return false;
            if (entity instanceof PlayerEntity && attacker instanceof PlayerEntity
                    && !((PlayerEntity) attacker).canHarmPlayer((PlayerEntity) entity)) return false;
            return true;
        });

        DamageSource src = attacker instanceof PlayerEntity
                ? DamageSource.playerAttack((PlayerEntity) attacker)
                : DamageSource.mobAttack(attacker);
        for (LivingEntity enemy : nearby) {
            enemy.hurt(src, sweepDamage);
        }

        sw.sendParticles(ParticleTypes.SWEEP_ATTACK, target.getX(), target.getY(0.5), target.getZ(),
                2, 0.3, 0.1, 0.3, 0.0);
        sw.sendParticles(ParticleTypes.END_ROD, target.getX(), target.getY(0.5), target.getZ(),
                10, 0.6, 0.4, 0.6, 0.04);
        float pitch = 0.95f + sw.random.nextFloat() * 0.25f;
        sw.playSound(null, target.getX(), target.getY(), target.getZ(),
                SoundEvents.NOTE_BLOCK_CHIME, SoundCategory.PLAYERS, 0.85f, pitch);
        return result;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable World world, List<ITextComponent> tooltip, ITooltipFlag flag) {
        super.appendHoverText(stack, world, tooltip, flag);
        tooltip.add(new TranslationTextComponent("tooltip.coregear.amethyst_scythe.1").withStyle(TextFormatting.LIGHT_PURPLE));
        tooltip.add(new TranslationTextComponent("tooltip.coregear.amethyst_scythe.2").withStyle(TextFormatting.GRAY));
    }
}
