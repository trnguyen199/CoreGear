package com.coregear.registry;

import com.coregear.Constants;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.EnumMap;
import java.util.function.Supplier;

public enum ModArmorMaterials implements ArmorMaterial {
    COPPER("copper", 13, new int[]{2, 4, 5, 2}, 14, SoundEvents.ARMOR_EQUIP_IRON, 0.0f, 0.0f,
            () -> Ingredient.of(Items.COPPER_INGOT)),
    EMERALD("emerald", 28, new int[]{3, 6, 7, 3}, 20, SoundEvents.ARMOR_EQUIP_DIAMOND, 1.5f, 0.05f,
            () -> Ingredient.of(Items.EMERALD)),
    AMETHYST("amethyst", 24, new int[]{3, 5, 7, 3}, 24, SoundEvents.ARMOR_EQUIP_GOLD, 1.0f, 0.0f,
            () -> Ingredient.of(Items.AMETHYST_SHARD));

    private static final EnumMap<ArmorItem.Type, Integer> HEALTH_FUNCTION_FOR_TYPE = new EnumMap<>(ArmorItem.Type.class);

    static {
        HEALTH_FUNCTION_FOR_TYPE.put(ArmorItem.Type.BOOTS, 13);
        HEALTH_FUNCTION_FOR_TYPE.put(ArmorItem.Type.LEGGINGS, 15);
        HEALTH_FUNCTION_FOR_TYPE.put(ArmorItem.Type.CHESTPLATE, 16);
        HEALTH_FUNCTION_FOR_TYPE.put(ArmorItem.Type.HELMET, 11);
    }

    private final String name;
    private final int durabilityMultiplier;
    private final EnumMap<ArmorItem.Type, Integer> protectionFunctionForType;
    private final int enchantmentValue;
    private final SoundEvent sound;
    private final float toughness;
    private final float knockbackResistance;
    private final Supplier<Ingredient> repairIngredient;

    ModArmorMaterials(String name, int durabilityMultiplier, int[] defenseBootsToHelmet, int enchantmentValue,
                      SoundEvent sound, float toughness, float knockbackResistance, Supplier<Ingredient> repairIngredient) {
        this.name = Constants.MOD_ID + ":" + name;
        this.durabilityMultiplier = durabilityMultiplier;
        this.protectionFunctionForType = new EnumMap<>(ArmorItem.Type.class);
        this.protectionFunctionForType.put(ArmorItem.Type.BOOTS, defenseBootsToHelmet[0]);
        this.protectionFunctionForType.put(ArmorItem.Type.LEGGINGS, defenseBootsToHelmet[1]);
        this.protectionFunctionForType.put(ArmorItem.Type.CHESTPLATE, defenseBootsToHelmet[2]);
        this.protectionFunctionForType.put(ArmorItem.Type.HELMET, defenseBootsToHelmet[3]);
        this.enchantmentValue = enchantmentValue;
        this.sound = sound;
        this.toughness = toughness;
        this.knockbackResistance = knockbackResistance;
        this.repairIngredient = repairIngredient;
    }

    @Override
    public int getDurabilityForType(ArmorItem.Type type) {
        return HEALTH_FUNCTION_FOR_TYPE.get(type) * durabilityMultiplier;
    }

    @Override
    public int getDefenseForType(ArmorItem.Type type) {
        return protectionFunctionForType.get(type);
    }

    @Override
    public int getEnchantmentValue() {
        return enchantmentValue;
    }

    @Override
    public SoundEvent getEquipSound() {
        return sound;
    }

    @Override
    public Ingredient getRepairIngredient() {
        return repairIngredient.get();
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public float getToughness() {
        return toughness;
    }

    @Override
    public float getKnockbackResistance() {
        return knockbackResistance;
    }
}
