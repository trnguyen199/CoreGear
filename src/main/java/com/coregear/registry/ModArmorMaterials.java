package com.coregear.registry;

import com.coregear.CoreGearMod;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterial;
import net.minecraft.item.Items;
import net.minecraft.recipe.Ingredient;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;

import java.util.EnumMap;
import java.util.List;
import java.util.function.Supplier;

/**
 * Registers custom ArmorMaterials for Copper, Emerald, and Amethyst armor sets.
 */
public final class ModArmorMaterials {
    public static final RegistryEntry<ArmorMaterial> COPPER = register("copper",
            new int[]{2, 4, 5, 2}, 14, SoundEvents.ITEM_ARMOR_EQUIP_IRON,
            0.0f, 0.0f, () -> Ingredient.ofItems(Items.COPPER_INGOT));

    public static final RegistryEntry<ArmorMaterial> EMERALD = register("emerald",
            new int[]{3, 6, 7, 3}, 20, SoundEvents.ITEM_ARMOR_EQUIP_DIAMOND,
            1.5f, 0.05f, () -> Ingredient.ofItems(Items.EMERALD));

    public static final RegistryEntry<ArmorMaterial> AMETHYST = register("amethyst",
            new int[]{3, 5, 7, 3}, 24, SoundEvents.ITEM_ARMOR_EQUIP_GOLD,
            1.0f, 0.0f, () -> Ingredient.ofItems(Items.AMETHYST_SHARD));

    private ModArmorMaterials() {
    }

    private static RegistryEntry<ArmorMaterial> register(
            String name,
            int[] defenseBootsToHelmet,
            int enchantability,
            RegistryEntry<SoundEvent> equipSound,
            float toughness,
            float knockbackResistance,
            Supplier<Ingredient> repairIngredient) {
        EnumMap<ArmorItem.Type, Integer> defense = new EnumMap<>(ArmorItem.Type.class);
        defense.put(ArmorItem.Type.BOOTS, defenseBootsToHelmet[0]);
        defense.put(ArmorItem.Type.LEGGINGS, defenseBootsToHelmet[1]);
        defense.put(ArmorItem.Type.CHESTPLATE, defenseBootsToHelmet[2]);
        defense.put(ArmorItem.Type.HELMET, defenseBootsToHelmet[3]);
        defense.put(ArmorItem.Type.BODY, defenseBootsToHelmet[2]);

        List<ArmorMaterial.Layer> layers = List.of(new ArmorMaterial.Layer(CoreGearMod.id(name)));
        ArmorMaterial material = new ArmorMaterial(
                defense, enchantability, equipSound, repairIngredient, layers, toughness, knockbackResistance);
        return Registry.registerReference(Registries.ARMOR_MATERIAL, CoreGearMod.id(name), material);
    }

    public static void init() {
        // Class-load triggers static registration
    }
}
