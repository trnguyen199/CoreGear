package com.coregear.registry;

import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;

import java.util.function.Supplier;

public enum ModToolMaterials implements Tier {
    COPPER(190, 5.5f, 1.5f, BlockTags.INCORRECT_FOR_STONE_TOOL, 14, () -> Ingredient.of(Items.COPPER_INGOT)),
    EMERALD(1250, 8.5f, 3.5f, BlockTags.INCORRECT_FOR_DIAMOND_TOOL, 18, () -> Ingredient.of(Items.EMERALD)),
    AMETHYST(850, 7.5f, 3.0f, BlockTags.INCORRECT_FOR_IRON_TOOL, 22, () -> Ingredient.of(Items.AMETHYST_SHARD)),
    FLAME(1561, 8.0f, 4.0f, BlockTags.INCORRECT_FOR_DIAMOND_TOOL, 18, () -> Ingredient.of(Items.BLAZE_ROD)),
    GRAVITY(1561, 8.0f, 5.0f, BlockTags.INCORRECT_FOR_DIAMOND_TOOL, 15, () -> Ingredient.of(Items.ENDER_PEARL));

    private final int uses;
    private final float speed;
    private final float damage;
    private final TagKey<Block> incorrectBlocksForDrops;
    private final int enchantmentValue;
    private final Supplier<Ingredient> repairIngredient;

    ModToolMaterials(int uses, float speed, float damage, TagKey<Block> incorrectBlocksForDrops, int enchantmentValue, Supplier<Ingredient> repairIngredient) {
        this.uses = uses;
        this.speed = speed;
        this.damage = damage;
        this.incorrectBlocksForDrops = incorrectBlocksForDrops;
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
    public TagKey<Block> getIncorrectBlocksForDrops() {
        return incorrectBlocksForDrops;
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
