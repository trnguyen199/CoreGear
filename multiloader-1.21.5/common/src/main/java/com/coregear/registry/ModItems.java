package com.coregear.registry;

import com.coregear.component.CoreGearComponents;
import com.coregear.component.MagnetData;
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
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SmithingTemplateItem;
import net.minecraft.world.item.equipment.ArmorType;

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
                key -> new ModArmorItem("copper", new Item.Properties().humanoidArmor(ModArmorMaterials.COPPER, ArmorType.HELMET).setId(key)));
        COPPER_CHESTPLATE = Services.PLATFORM.registerItem("copper_chestplate",
                key -> new ModArmorItem("copper", new Item.Properties().humanoidArmor(ModArmorMaterials.COPPER, ArmorType.CHESTPLATE).setId(key)));
        COPPER_LEGGINGS = Services.PLATFORM.registerItem("copper_leggings",
                key -> new ModArmorItem("copper", new Item.Properties().humanoidArmor(ModArmorMaterials.COPPER, ArmorType.LEGGINGS).setId(key)));
        COPPER_BOOTS = Services.PLATFORM.registerItem("copper_boots",
                key -> new ModArmorItem("copper", new Item.Properties().humanoidArmor(ModArmorMaterials.COPPER, ArmorType.BOOTS).setId(key)));

        EMERALD_HELMET = Services.PLATFORM.registerItem("emerald_helmet",
                key -> new ModArmorItem("emerald", new Item.Properties().humanoidArmor(ModArmorMaterials.EMERALD, ArmorType.HELMET).setId(key)));
        EMERALD_CHESTPLATE = Services.PLATFORM.registerItem("emerald_chestplate",
                key -> new ModArmorItem("emerald", new Item.Properties().humanoidArmor(ModArmorMaterials.EMERALD, ArmorType.CHESTPLATE).setId(key)));
        EMERALD_LEGGINGS = Services.PLATFORM.registerItem("emerald_leggings",
                key -> new ModArmorItem("emerald", new Item.Properties().humanoidArmor(ModArmorMaterials.EMERALD, ArmorType.LEGGINGS).setId(key)));
        EMERALD_BOOTS = Services.PLATFORM.registerItem("emerald_boots",
                key -> new ModArmorItem("emerald", new Item.Properties().humanoidArmor(ModArmorMaterials.EMERALD, ArmorType.BOOTS).setId(key)));

        AMETHYST_HELMET = Services.PLATFORM.registerItem("amethyst_helmet",
                key -> new ModArmorItem("amethyst", new Item.Properties().humanoidArmor(ModArmorMaterials.AMETHYST, ArmorType.HELMET).setId(key)));
        AMETHYST_CHESTPLATE = Services.PLATFORM.registerItem("amethyst_chestplate",
                key -> new ModArmorItem("amethyst", new Item.Properties().humanoidArmor(ModArmorMaterials.AMETHYST, ArmorType.CHESTPLATE).setId(key)));
        AMETHYST_LEGGINGS = Services.PLATFORM.registerItem("amethyst_leggings",
                key -> new ModArmorItem("amethyst", new Item.Properties().humanoidArmor(ModArmorMaterials.AMETHYST, ArmorType.LEGGINGS).setId(key)));
        AMETHYST_BOOTS = Services.PLATFORM.registerItem("amethyst_boots",
                key -> new ModArmorItem("amethyst", new Item.Properties().humanoidArmor(ModArmorMaterials.AMETHYST, ArmorType.BOOTS).setId(key)));

        FLAME_SWORD = Services.PLATFORM.registerItem("flame_sword",
                key -> new FlameSwordItem(new Item.Properties().sword(ModToolMaterials.FLAME, 4.0f, -2.5f).rarity(Rarity.RARE).setId(key)));
        GRAVITY_HAMMER = Services.PLATFORM.registerItem("gravity_hammer",
                key -> new GravityHammerItem(new Item.Properties().sword(ModToolMaterials.GRAVITY, 6.0f, -3.0f).rarity(Rarity.RARE).setId(key)));
        AMETHYST_SCYTHE = Services.PLATFORM.registerItem("amethyst_scythe",
                key -> new AmethystScytheItem(ModToolMaterials.AMETHYST,
                        new Item.Properties().sword(ModToolMaterials.AMETHYST, 3.0f, -2.3f).rarity(Rarity.UNCOMMON).setId(key)));

        COPPER_PAXEL = Services.PLATFORM.registerItem("copper_paxel",
                key -> new PaxelItem(new Item.Properties()
                        .tool(ModToolMaterials.COPPER, ModTags.Blocks.PAXEL_MINEABLE, 2.5f, -2.8f, 0.0f)
                        .durability(ModToolMaterials.COPPER.durability() * 2).setId(key)));
        EMERALD_PAXEL = Services.PLATFORM.registerItem("emerald_paxel",
                key -> new PaxelItem(new Item.Properties()
                        .tool(ModToolMaterials.EMERALD, ModTags.Blocks.PAXEL_MINEABLE, 3.5f, -2.7f, 0.0f)
                        .durability(ModToolMaterials.EMERALD.durability() * 2).setId(key)));
        AMETHYST_PAXEL = Services.PLATFORM.registerItem("amethyst_paxel",
                key -> new PaxelItem(new Item.Properties()
                        .tool(ModToolMaterials.AMETHYST, ModTags.Blocks.PAXEL_MINEABLE, 3.0f, -2.7f, 0.0f)
                        .durability(ModToolMaterials.AMETHYST.durability() * 2).setId(key)));

        COPPER_HAMMER = Services.PLATFORM.registerItem("copper_hammer",
                key -> new SmartHammerItem(new Item.Properties()
                        .pickaxe(ModToolMaterials.COPPER, 4.0f, -3.2f)
                        .durability(ModToolMaterials.COPPER.durability() * 3).setId(key)));
        EMERALD_HAMMER = Services.PLATFORM.registerItem("emerald_hammer",
                key -> new SmartHammerItem(new Item.Properties()
                        .pickaxe(ModToolMaterials.EMERALD, 5.0f, -3.1f)
                        .durability(ModToolMaterials.EMERALD.durability() * 3).setId(key)));
        AMETHYST_HAMMER = Services.PLATFORM.registerItem("amethyst_hammer",
                key -> new SmartHammerItem(new Item.Properties()
                        .pickaxe(ModToolMaterials.AMETHYST, 4.5f, -3.1f)
                        .durability(ModToolMaterials.AMETHYST.durability() * 3).setId(key)));

        FILTERED_MAGNET = Services.PLATFORM.registerItem("filtered_magnet",
                key -> new FilteredMagnetItem(new Item.Properties()
                        .stacksTo(1)
                        .rarity(Rarity.UNCOMMON)
                        .component(CoreGearComponents.MAGNET_DATA.get(), MagnetData.DEFAULT)
                        .setId(key)));

        SOCKET_SMITHING_TEMPLATE = Services.PLATFORM.registerItem("socket_smithing_template",
                key -> new SmithingTemplateItem(
                        Component.translatable("item.coregear.socket_smithing_template.applies_to").withStyle(ChatFormatting.BLUE),
                        Component.translatable("item.coregear.socket_smithing_template.ingredients").withStyle(ChatFormatting.BLUE),
                        Component.translatable("item.coregear.socket_smithing_template.base_slot_description"),
                        Component.translatable("item.coregear.socket_smithing_template.additions_slot_description"),
                        List.of(
                                ResourceLocation.withDefaultNamespace("item/empty_slot_sword"),
                                ResourceLocation.withDefaultNamespace("item/empty_slot_pickaxe"),
                                ResourceLocation.withDefaultNamespace("item/empty_slot_axe"),
                                ResourceLocation.withDefaultNamespace("item/empty_slot_shovel")
                        ),
                        List.of(
                                ResourceLocation.withDefaultNamespace("item/empty_slot_emerald"),
                                ResourceLocation.withDefaultNamespace("item/empty_slot_amethyst_shard")
                        ),
                        new Item.Properties().setId(key)
                ));

        SPEED_CORE = Services.PLATFORM.registerItem("speed_core",
                key -> new UpgradeCoreItem("speed", ChatFormatting.AQUA, new Item.Properties().rarity(Rarity.UNCOMMON).setId(key)));
        POWER_CORE = Services.PLATFORM.registerItem("power_core",
                key -> new UpgradeCoreItem("power", ChatFormatting.RED, new Item.Properties().rarity(Rarity.UNCOMMON).setId(key)));
        VAMPIRIC_CORE = Services.PLATFORM.registerItem("vampiric_core",
                key -> new UpgradeCoreItem("vampiric", ChatFormatting.DARK_RED, new Item.Properties().rarity(Rarity.RARE).setId(key)));
        SMELTING_CORE = Services.PLATFORM.registerItem("smelting_core",
                key -> new UpgradeCoreItem("smelting", ChatFormatting.GOLD, new Item.Properties().rarity(Rarity.RARE).setId(key)));
        REACH_CORE = Services.PLATFORM.registerItem("reach_core",
                key -> new UpgradeCoreItem("reach", ChatFormatting.LIGHT_PURPLE, new Item.Properties().rarity(Rarity.UNCOMMON).setId(key)));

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
                ResourceKey.create(Registries.CREATIVE_MODE_TAB, ResourceLocation.withDefaultNamespace("combat")), () -> List.of(
                        COPPER_HELMET, COPPER_CHESTPLATE, COPPER_LEGGINGS, COPPER_BOOTS,
                        EMERALD_HELMET, EMERALD_CHESTPLATE, EMERALD_LEGGINGS, EMERALD_BOOTS,
                        AMETHYST_HELMET, AMETHYST_CHESTPLATE, AMETHYST_LEGGINGS, AMETHYST_BOOTS,
                        FLAME_SWORD, GRAVITY_HAMMER, AMETHYST_SCYTHE
                ));
        Services.PLATFORM.addItemsToVanillaTab(
                ResourceKey.create(Registries.CREATIVE_MODE_TAB, ResourceLocation.withDefaultNamespace("tools_and_utilities")), () -> List.of(
                        COPPER_PAXEL, EMERALD_PAXEL, AMETHYST_PAXEL,
                        COPPER_HAMMER, EMERALD_HAMMER, AMETHYST_HAMMER,
                        FILTERED_MAGNET
                ));
        Services.PLATFORM.addItemsToVanillaTab(
                ResourceKey.create(Registries.CREATIVE_MODE_TAB, ResourceLocation.withDefaultNamespace("ingredients")), () -> List.of(
                        SOCKET_SMITHING_TEMPLATE, SPEED_CORE, POWER_CORE, VAMPIRIC_CORE, SMELTING_CORE, REACH_CORE
                ));
    }
}
