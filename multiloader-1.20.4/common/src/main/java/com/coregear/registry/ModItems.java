package com.coregear.registry;

import com.coregear.item.AmethystScytheItem;
import com.coregear.item.FilteredMagnetItem;
import com.coregear.item.FlameSwordItem;
import com.coregear.item.GravityHammerItem;
import com.coregear.item.ModArmorItem;
import com.coregear.item.PaxelItem;
import com.coregear.item.SmartHammerItem;
import com.coregear.item.UpgradeCoreItem;
import com.coregear.platform.Services;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SmithingTemplateItem;

import java.util.List;
import java.util.function.Supplier;

public final class ModItems {
    public static Supplier<Item> COPPER_HELMET;
    public static Supplier<Item> COPPER_CHESTPLATE;
    public static Supplier<Item> COPPER_LEGGINGS;
    public static Supplier<Item> COPPER_BOOTS;

    public static Supplier<Item> EMERALD_HELMET;
    public static Supplier<Item> EMERALD_CHESTPLATE;
    public static Supplier<Item> EMERALD_LEGGINGS;
    public static Supplier<Item> EMERALD_BOOTS;

    public static Supplier<Item> AMETHYST_HELMET;
    public static Supplier<Item> AMETHYST_CHESTPLATE;
    public static Supplier<Item> AMETHYST_LEGGINGS;
    public static Supplier<Item> AMETHYST_BOOTS;

    public static Supplier<Item> FLAME_SWORD;
    public static Supplier<Item> GRAVITY_HAMMER;
    public static Supplier<Item> AMETHYST_SCYTHE;

    public static Supplier<Item> COPPER_PAXEL;
    public static Supplier<Item> EMERALD_PAXEL;
    public static Supplier<Item> AMETHYST_PAXEL;

    public static Supplier<Item> COPPER_HAMMER;
    public static Supplier<Item> EMERALD_HAMMER;
    public static Supplier<Item> AMETHYST_HAMMER;

    public static Supplier<Item> FILTERED_MAGNET;
    public static Supplier<Item> SOCKET_SMITHING_TEMPLATE;

    public static Supplier<Item> SPEED_CORE;
    public static Supplier<Item> POWER_CORE;
    public static Supplier<Item> VAMPIRIC_CORE;
    public static Supplier<Item> SMELTING_CORE;
    public static Supplier<Item> REACH_CORE;

    public static Supplier<CreativeModeTab> COREGEAR_TAB;

    private ModItems() {
    }

    public static void init() {
        COPPER_HELMET = Services.PLATFORM.registerItem("copper_helmet",
                () -> new ModArmorItem(ModArmorMaterials.COPPER, ArmorItem.Type.HELMET, new Item.Properties()));
        COPPER_CHESTPLATE = Services.PLATFORM.registerItem("copper_chestplate",
                () -> new ModArmorItem(ModArmorMaterials.COPPER, ArmorItem.Type.CHESTPLATE, new Item.Properties()));
        COPPER_LEGGINGS = Services.PLATFORM.registerItem("copper_leggings",
                () -> new ModArmorItem(ModArmorMaterials.COPPER, ArmorItem.Type.LEGGINGS, new Item.Properties()));
        COPPER_BOOTS = Services.PLATFORM.registerItem("copper_boots",
                () -> new ModArmorItem(ModArmorMaterials.COPPER, ArmorItem.Type.BOOTS, new Item.Properties()));

        EMERALD_HELMET = Services.PLATFORM.registerItem("emerald_helmet",
                () -> new ModArmorItem(ModArmorMaterials.EMERALD, ArmorItem.Type.HELMET, new Item.Properties()));
        EMERALD_CHESTPLATE = Services.PLATFORM.registerItem("emerald_chestplate",
                () -> new ModArmorItem(ModArmorMaterials.EMERALD, ArmorItem.Type.CHESTPLATE, new Item.Properties()));
        EMERALD_LEGGINGS = Services.PLATFORM.registerItem("emerald_leggings",
                () -> new ModArmorItem(ModArmorMaterials.EMERALD, ArmorItem.Type.LEGGINGS, new Item.Properties()));
        EMERALD_BOOTS = Services.PLATFORM.registerItem("emerald_boots",
                () -> new ModArmorItem(ModArmorMaterials.EMERALD, ArmorItem.Type.BOOTS, new Item.Properties()));

        AMETHYST_HELMET = Services.PLATFORM.registerItem("amethyst_helmet",
                () -> new ModArmorItem(ModArmorMaterials.AMETHYST, ArmorItem.Type.HELMET, new Item.Properties()));
        AMETHYST_CHESTPLATE = Services.PLATFORM.registerItem("amethyst_chestplate",
                () -> new ModArmorItem(ModArmorMaterials.AMETHYST, ArmorItem.Type.CHESTPLATE, new Item.Properties()));
        AMETHYST_LEGGINGS = Services.PLATFORM.registerItem("amethyst_leggings",
                () -> new ModArmorItem(ModArmorMaterials.AMETHYST, ArmorItem.Type.LEGGINGS, new Item.Properties()));
        AMETHYST_BOOTS = Services.PLATFORM.registerItem("amethyst_boots",
                () -> new ModArmorItem(ModArmorMaterials.AMETHYST, ArmorItem.Type.BOOTS, new Item.Properties()));

        FLAME_SWORD = Services.PLATFORM.registerItem("flame_sword",
                () -> new FlameSwordItem(ModToolMaterials.FLAME, 4, -2.5f, new Item.Properties().rarity(Rarity.RARE)));
        GRAVITY_HAMMER = Services.PLATFORM.registerItem("gravity_hammer",
                () -> new GravityHammerItem(ModToolMaterials.GRAVITY, 6, -3.0f, new Item.Properties().rarity(Rarity.RARE)));
        AMETHYST_SCYTHE = Services.PLATFORM.registerItem("amethyst_scythe",
                () -> new AmethystScytheItem(ModToolMaterials.AMETHYST, 3, -2.3f, new Item.Properties().rarity(Rarity.UNCOMMON)));

        COPPER_PAXEL = Services.PLATFORM.registerItem("copper_paxel",
                () -> new PaxelItem(ModToolMaterials.COPPER, 2.5f, -2.8f,
                        new Item.Properties().durability(ModToolMaterials.COPPER.getUses() * 2)));
        EMERALD_PAXEL = Services.PLATFORM.registerItem("emerald_paxel",
                () -> new PaxelItem(ModToolMaterials.EMERALD, 3.5f, -2.7f,
                        new Item.Properties().durability(ModToolMaterials.EMERALD.getUses() * 2)));
        AMETHYST_PAXEL = Services.PLATFORM.registerItem("amethyst_paxel",
                () -> new PaxelItem(ModToolMaterials.AMETHYST, 3.0f, -2.7f,
                        new Item.Properties().durability(ModToolMaterials.AMETHYST.getUses() * 2)));

        COPPER_HAMMER = Services.PLATFORM.registerItem("copper_hammer",
                () -> new SmartHammerItem(ModToolMaterials.COPPER, 4.0f, -3.2f,
                        new Item.Properties().durability(ModToolMaterials.COPPER.getUses() * 3)));
        EMERALD_HAMMER = Services.PLATFORM.registerItem("emerald_hammer",
                () -> new SmartHammerItem(ModToolMaterials.EMERALD, 5.0f, -3.1f,
                        new Item.Properties().durability(ModToolMaterials.EMERALD.getUses() * 3)));
        AMETHYST_HAMMER = Services.PLATFORM.registerItem("amethyst_hammer",
                () -> new SmartHammerItem(ModToolMaterials.AMETHYST, 4.5f, -3.1f,
                        new Item.Properties().durability(ModToolMaterials.AMETHYST.getUses() * 3)));

        FILTERED_MAGNET = Services.PLATFORM.registerItem("filtered_magnet",
                () -> new FilteredMagnetItem(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));

        SOCKET_SMITHING_TEMPLATE = Services.PLATFORM.registerItem("socket_smithing_template",
                () -> new SmithingTemplateItem(
                        Component.translatable("item.coregear.socket_smithing_template.applies_to").withStyle(ChatFormatting.BLUE),
                        Component.translatable("item.coregear.socket_smithing_template.ingredients").withStyle(ChatFormatting.BLUE),
                        Component.translatable("upgrade.coregear.socket_upgrade").withStyle(ChatFormatting.GRAY),
                        Component.translatable("item.coregear.socket_smithing_template.base_slot_description"),
                        Component.translatable("item.coregear.socket_smithing_template.additions_slot_description"),
                        List.of(
                                new ResourceLocation("item/empty_slot_sword"),
                                new ResourceLocation("item/empty_slot_pickaxe"),
                                new ResourceLocation("item/empty_slot_axe"),
                                new ResourceLocation("item/empty_slot_shovel")
                        ),
                        List.of(
                                new ResourceLocation("item/empty_slot_emerald"),
                                new ResourceLocation("item/empty_slot_amethyst_shard")
                        )
                ));

        SPEED_CORE = Services.PLATFORM.registerItem("speed_core",
                () -> new UpgradeCoreItem("speed", ChatFormatting.AQUA, new Item.Properties().rarity(Rarity.UNCOMMON)));
        POWER_CORE = Services.PLATFORM.registerItem("power_core",
                () -> new UpgradeCoreItem("power", ChatFormatting.RED, new Item.Properties().rarity(Rarity.UNCOMMON)));
        VAMPIRIC_CORE = Services.PLATFORM.registerItem("vampiric_core",
                () -> new UpgradeCoreItem("vampiric", ChatFormatting.DARK_RED, new Item.Properties().rarity(Rarity.RARE)));
        SMELTING_CORE = Services.PLATFORM.registerItem("smelting_core",
                () -> new UpgradeCoreItem("smelting", ChatFormatting.GOLD, new Item.Properties().rarity(Rarity.RARE)));
        REACH_CORE = Services.PLATFORM.registerItem("reach_core",
                () -> new UpgradeCoreItem("reach", ChatFormatting.LIGHT_PURPLE, new Item.Properties().rarity(Rarity.UNCOMMON)));

        COREGEAR_TAB = Services.PLATFORM.registerCreativeTab("coregear_tab",
                () -> new ItemStack(FLAME_SWORD.get()),
                () -> List.of(
                        COPPER_HELMET, COPPER_CHESTPLATE, COPPER_LEGGINGS, COPPER_BOOTS,
                        EMERALD_HELMET, EMERALD_CHESTPLATE, EMERALD_LEGGINGS, EMERALD_BOOTS,
                        AMETHYST_HELMET, AMETHYST_CHESTPLATE, AMETHYST_LEGGINGS, AMETHYST_BOOTS,
                        FLAME_SWORD, GRAVITY_HAMMER, AMETHYST_SCYTHE,
                        COPPER_PAXEL, EMERALD_PAXEL, AMETHYST_PAXEL,
                        COPPER_HAMMER, EMERALD_HAMMER, AMETHYST_HAMMER,
                        FILTERED_MAGNET, SOCKET_SMITHING_TEMPLATE,
                        SPEED_CORE, POWER_CORE, VAMPIRIC_CORE, SMELTING_CORE, REACH_CORE
                ));

        Services.PLATFORM.addItemsToVanillaTab(
                ResourceKey.create(Registries.CREATIVE_MODE_TAB, new ResourceLocation("combat")), () -> List.of(
                COPPER_HELMET, COPPER_CHESTPLATE, COPPER_LEGGINGS, COPPER_BOOTS,
                EMERALD_HELMET, EMERALD_CHESTPLATE, EMERALD_LEGGINGS, EMERALD_BOOTS,
                AMETHYST_HELMET, AMETHYST_CHESTPLATE, AMETHYST_LEGGINGS, AMETHYST_BOOTS,
                FLAME_SWORD, GRAVITY_HAMMER, AMETHYST_SCYTHE
        ));
        Services.PLATFORM.addItemsToVanillaTab(
                ResourceKey.create(Registries.CREATIVE_MODE_TAB, new ResourceLocation("tools_and_utilities")), () -> List.of(
                COPPER_PAXEL, EMERALD_PAXEL, AMETHYST_PAXEL,
                COPPER_HAMMER, EMERALD_HAMMER, AMETHYST_HAMMER,
                FILTERED_MAGNET
        ));
        Services.PLATFORM.addItemsToVanillaTab(
                ResourceKey.create(Registries.CREATIVE_MODE_TAB, new ResourceLocation("ingredients")), () -> List.of(
                SOCKET_SMITHING_TEMPLATE, SPEED_CORE, POWER_CORE, VAMPIRIC_CORE, SMELTING_CORE, REACH_CORE
        ));
    }
}
