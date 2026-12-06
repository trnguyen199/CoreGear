package com.coregear.registry;

import com.coregear.Constants;
import net.minecraft.Util;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;

import java.util.EnumMap;

public final class ModArmorMaterials {
    public static final ArmorMaterial COPPER = new ArmorMaterial(
            13,
            Util.make(new EnumMap<>(ArmorType.class), map -> {
                map.put(ArmorType.BOOTS, 2);
                map.put(ArmorType.LEGGINGS, 4);
                map.put(ArmorType.CHESTPLATE, 5);
                map.put(ArmorType.HELMET, 2);
                map.put(ArmorType.BODY, 5);
            }),
            14,
            SoundEvents.ARMOR_EQUIP_IRON,
            0.0f,
            0.0f,
            ModTags.Items.COPPER_REPAIR,
            Constants.id("copper")
    );

    public static final ArmorMaterial EMERALD = new ArmorMaterial(
            28,
            Util.make(new EnumMap<>(ArmorType.class), map -> {
                map.put(ArmorType.BOOTS, 3);
                map.put(ArmorType.LEGGINGS, 6);
                map.put(ArmorType.CHESTPLATE, 7);
                map.put(ArmorType.HELMET, 3);
                map.put(ArmorType.BODY, 7);
            }),
            20,
            SoundEvents.ARMOR_EQUIP_DIAMOND,
            1.5f,
            0.05f,
            ModTags.Items.EMERALD_REPAIR,
            Constants.id("emerald")
    );

    public static final ArmorMaterial AMETHYST = new ArmorMaterial(
            24,
            Util.make(new EnumMap<>(ArmorType.class), map -> {
                map.put(ArmorType.BOOTS, 3);
                map.put(ArmorType.LEGGINGS, 5);
                map.put(ArmorType.CHESTPLATE, 7);
                map.put(ArmorType.HELMET, 3);
                map.put(ArmorType.BODY, 7);
            }),
            24,
            SoundEvents.ARMOR_EQUIP_GOLD,
            1.0f,
            0.0f,
            ModTags.Items.AMETHYST_REPAIR,
            Constants.id("amethyst")
    );

    private ModArmorMaterials() {
    }

    public static void init() {
    }
}
