package com.coregear.registry;

import net.minecraft.world.item.Items;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.function.Supplier;

public enum ModToolMaterials implements Tier {
    COPPER(1, 190, 5.5f, 1.5f, 14, () -> Ingredient.of(Items.COPPER_INGOT)),
    EMERALD(3, 1250, 8.5f, 3.5f, 18, () -> Ingredient.of(Items.EMERALD)),
    AMETHYST(2, 850, 7.5f, 3.0f, 22, () -> Ingredient.of(Items.AMETHYST_SHARD)),
    FLAME(3, 1561, 8.0f, 4.0f, 18, () -> Ingredient.of(Items.BLAZE_ROD)),
    GRAVITY(3, 1561, 8.0f, 5.0f, 15, () -> Ingredient.of(Items.ENDER_PEARL));

    private final int level;
    private final int uses;
    private final float speed;
    private final float damage;
    private final int enchantmentValue;
    private final Supplier<Ingredient> repairIngredient;

    ModToolMaterials(int level, int uses, float speed, float damage, int enchantmentValue, Supplier<Ingredient> repairIngredient) {
        this.level = level;
        this.uses = uses;
        this.speed = speed;
        this.damage = damage;
        this.enchantmentValue = enchantmentValue;
        this.repairIngredient = repairIngredient;
    }

    @Override
    public int getUses() {
        return uses;
    }

    @Override
    public float getSpeed() {
        return speed;
    }

    @Override
    public float getAttackDamageBonus() {
        return damage;
    }

    @Override
    public int getLevel() {
        return level;
    }

    @Override
    public int getEnchantmentValue() {
        return enchantmentValue;
    }

    @Override
    public Ingredient getRepairIngredient() {
        return repairIngredient.get();
    }
}
