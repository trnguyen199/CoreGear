package com.coregear.registry;

import com.coregear.Constants;
import net.minecraft.util.Util;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;

import java.util.EnumMap;

public final class ModArmorMaterials {
    private static ResourceKey<EquipmentAsset> asset(String name) {
        return ResourceKey.create(EquipmentAssets.ROOT_ID, Constants.id(name));
    }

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
            asset("copper")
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
            asset("emerald")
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
            asset("amethyst")
    );

    private ModArmorMaterials() {
    }

    public static void init() {
    }
}

