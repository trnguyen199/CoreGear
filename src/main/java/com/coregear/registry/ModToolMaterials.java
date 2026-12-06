package com.coregear.registry;

import net.minecraft.block.Block;
import net.minecraft.item.Items;
import net.minecraft.item.ToolMaterial;
import net.minecraft.recipe.Ingredient;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.registry.tag.TagKey;

import java.util.function.Supplier;

/**
 * Custom ToolMaterials for Copper, Emerald, Amethyst, and CoreGear signature weapons.
 */
public enum ModToolMaterials implements ToolMaterial {
    COPPER(190, 5.5f, 1.5f, BlockTags.INCORRECT_FOR_STONE_TOOL, 14, () -> Ingredient.ofItems(Items.COPPER_INGOT)),
    EMERALD(1250, 8.5f, 3.5f, BlockTags.INCORRECT_FOR_DIAMOND_TOOL, 18, () -> Ingredient.ofItems(Items.EMERALD)),
    AMETHYST(850, 7.5f, 3.0f, BlockTags.INCORRECT_FOR_IRON_TOOL, 22, () -> Ingredient.ofItems(Items.AMETHYST_SHARD)),
    FLAME(1561, 8.0f, 4.0f, BlockTags.INCORRECT_FOR_DIAMOND_TOOL, 18, () -> Ingredient.ofItems(Items.BLAZE_ROD)),
    GRAVITY(1561, 8.0f, 5.0f, BlockTags.INCORRECT_FOR_DIAMOND_TOOL, 15, () -> Ingredient.ofItems(Items.ENDER_PEARL));

    private final int durability;
    private final float miningSpeed;
    private final float attackDamage;
    private final TagKey<Block> inverseTag;
    private final int enchantability;
    private final Supplier<Ingredient> repairIngredient;

    ModToolMaterials(
            int durability,
            float miningSpeed,
            float attackDamage,
            TagKey<Block> inverseTag,
            int enchantability,
            Supplier<Ingredient> repairIngredient) {
        this.durability = durability;
        this.miningSpeed = miningSpeed;
        this.attackDamage = attackDamage;
        this.inverseTag = inverseTag;
        this.enchantability = enchantability;
        this.repairIngredient = repairIngredient;
    }

    @Override
    public int getDurability() {
        return durability;
    }

    @Override
    public float getMiningSpeedMultiplier() {
        return miningSpeed;
    }

    @Override
    public float getAttackDamage() {
        return attackDamage;
    }

    @Override
    public TagKey<Block> getInverseTag() {
        return inverseTag;
    }

    @Override
    public int getEnchantability() {
        return enchantability;
    }

    @Override
    public Ingredient getRepairIngredient() {
        return repairIngredient.get();
    }
}
