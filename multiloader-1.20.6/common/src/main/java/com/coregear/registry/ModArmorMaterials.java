package com.coregear.registry;

import com.coregear.Constants;
import com.coregear.platform.Services;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.EnumMap;
import java.util.List;
import java.util.function.Supplier;

public final class ModArmorMaterials {
    public static Supplier<Holder<ArmorMaterial>> COPPER;
    public static Supplier<Holder<ArmorMaterial>> EMERALD;
    public static Supplier<Holder<ArmorMaterial>> AMETHYST;

    private ModArmorMaterials() {
    }

    public static void init() {
        COPPER = register("copper", new int[]{2, 4, 5, 2}, 14, SoundEvents.ARMOR_EQUIP_IRON,
                0.0f, 0.0f, () -> Ingredient.of(Items.COPPER_INGOT));
        EMERALD = register("emerald", new int[]{3, 6, 7, 3}, 20, SoundEvents.ARMOR_EQUIP_DIAMOND,
                1.5f, 0.05f, () -> Ingredient.of(Items.EMERALD));
        AMETHYST = register("amethyst", new int[]{3, 5, 7, 3}, 24, SoundEvents.ARMOR_EQUIP_GOLD,
                1.0f, 0.0f, () -> Ingredient.of(Items.AMETHYST_SHARD));
    }

    private static Supplier<Holder<ArmorMaterial>> register(
            String name,
            int[] defenseBootsToHelmet,
            int enchantmentValue,
            Holder<SoundEvent> equipSound,
            float toughness,
            float knockbackResistance,
            Supplier<Ingredient> repairIngredient) {
        return Services.PLATFORM.registerArmorMaterial(name, () -> {
            EnumMap<ArmorItem.Type, Integer> defense = new EnumMap<>(ArmorItem.Type.class);
            defense.put(ArmorItem.Type.BOOTS, defenseBootsToHelmet[0]);
            defense.put(ArmorItem.Type.LEGGINGS, defenseBootsToHelmet[1]);
            defense.put(ArmorItem.Type.CHESTPLATE, defenseBootsToHelmet[2]);
            defense.put(ArmorItem.Type.HELMET, defenseBootsToHelmet[3]);
            defense.put(ArmorItem.Type.BODY, defenseBootsToHelmet[2]);
            List<ArmorMaterial.Layer> layers = List.of(new ArmorMaterial.Layer(Constants.id(name)));
            return new ArmorMaterial(defense, enchantmentValue, equipSound, repairIngredient, layers, toughness, knockbackResistance);
        });
    }
}
