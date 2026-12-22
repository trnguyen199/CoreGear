package com.coregear.registry;

import com.coregear.CoreGearMod;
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
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.ItemStack;
import net.minecraft.item.MiningToolItem;
import net.minecraft.item.SmithingTemplateItem;
import net.minecraft.item.SwordItem;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.Rarity;

import java.util.List;

/**
 * Registers all CoreGear items and the CoreGear creative mode tab.
 */
public final class ModItems {
    // Copper Armor Set
    public static final Item COPPER_HELMET = register("copper_helmet",
            new ModArmorItem(ModArmorMaterials.COPPER, ArmorItem.Type.HELMET,
                    new Item.Settings().maxDamage(ArmorItem.Type.HELMET.getMaxDamage(13))));
    public static final Item COPPER_CHESTPLATE = register("copper_chestplate",
            new ModArmorItem(ModArmorMaterials.COPPER, ArmorItem.Type.CHESTPLATE,
                    new Item.Settings().maxDamage(ArmorItem.Type.CHESTPLATE.getMaxDamage(13))));
    public static final Item COPPER_LEGGINGS = register("copper_leggings",
            new ModArmorItem(ModArmorMaterials.COPPER, ArmorItem.Type.LEGGINGS,
                    new Item.Settings().maxDamage(ArmorItem.Type.LEGGINGS.getMaxDamage(13))));
    public static final Item COPPER_BOOTS = register("copper_boots",
            new ModArmorItem(ModArmorMaterials.COPPER, ArmorItem.Type.BOOTS,
                    new Item.Settings().maxDamage(ArmorItem.Type.BOOTS.getMaxDamage(13))));

    // Emerald Armor Set
    public static final Item EMERALD_HELMET = register("emerald_helmet",
            new ModArmorItem(ModArmorMaterials.EMERALD, ArmorItem.Type.HELMET,
                    new Item.Settings().maxDamage(ArmorItem.Type.HELMET.getMaxDamage(28))));
    public static final Item EMERALD_CHESTPLATE = register("emerald_chestplate",
            new ModArmorItem(ModArmorMaterials.EMERALD, ArmorItem.Type.CHESTPLATE,
                    new Item.Settings().maxDamage(ArmorItem.Type.CHESTPLATE.getMaxDamage(28))));
    public static final Item EMERALD_LEGGINGS = register("emerald_leggings",
            new ModArmorItem(ModArmorMaterials.EMERALD, ArmorItem.Type.LEGGINGS,
                    new Item.Settings().maxDamage(ArmorItem.Type.LEGGINGS.getMaxDamage(28))));
    public static final Item EMERALD_BOOTS = register("emerald_boots",
            new ModArmorItem(ModArmorMaterials.EMERALD, ArmorItem.Type.BOOTS,
                    new Item.Settings().maxDamage(ArmorItem.Type.BOOTS.getMaxDamage(28))));

    // Amethyst Armor Set
    public static final Item AMETHYST_HELMET = register("amethyst_helmet",
            new ModArmorItem(ModArmorMaterials.AMETHYST, ArmorItem.Type.HELMET,
                    new Item.Settings().maxDamage(ArmorItem.Type.HELMET.getMaxDamage(24))));
    public static final Item AMETHYST_CHESTPLATE = register("amethyst_chestplate",
            new ModArmorItem(ModArmorMaterials.AMETHYST, ArmorItem.Type.CHESTPLATE,
                    new Item.Settings().maxDamage(ArmorItem.Type.CHESTPLATE.getMaxDamage(24))));
    public static final Item AMETHYST_LEGGINGS = register("amethyst_leggings",
            new ModArmorItem(ModArmorMaterials.AMETHYST, ArmorItem.Type.LEGGINGS,
                    new Item.Settings().maxDamage(ArmorItem.Type.LEGGINGS.getMaxDamage(24))));
    public static final Item AMETHYST_BOOTS = register("amethyst_boots",
            new ModArmorItem(ModArmorMaterials.AMETHYST, ArmorItem.Type.BOOTS,
                    new Item.Settings().maxDamage(ArmorItem.Type.BOOTS.getMaxDamage(24))));

    // Special Weapons (32x32 / oversized Blockbench-style display models)
    public static final Item FLAME_SWORD = register("flame_sword",
            new FlameSwordItem(ModToolMaterials.FLAME, new Item.Settings()
                    .rarity(Rarity.RARE)
                    .attributeModifiers(SwordItem.createAttributeModifiers(ModToolMaterials.FLAME, 4, -2.5f))));

    public static final Item GRAVITY_HAMMER = register("gravity_hammer",
            new GravityHammerItem(ModToolMaterials.GRAVITY, new Item.Settings()
                    .rarity(Rarity.RARE)
                    .attributeModifiers(SwordItem.createAttributeModifiers(ModToolMaterials.GRAVITY, 6, -3.0f))));

    public static final Item AMETHYST_SCYTHE = register("amethyst_scythe",
            new AmethystScytheItem(ModToolMaterials.AMETHYST, new Item.Settings()
                    .rarity(Rarity.UNCOMMON)
                    .attributeModifiers(SwordItem.createAttributeModifiers(ModToolMaterials.AMETHYST, 3, -2.3f))));

    // Paxels (3-in-1 Pickaxe + Axe + Shovel)
    public static final Item COPPER_PAXEL = register("copper_paxel",
            new PaxelItem(ModToolMaterials.COPPER, new Item.Settings()
                    .maxDamage(ModToolMaterials.COPPER.getDurability() * 2)
                    .attributeModifiers(MiningToolItem.createAttributeModifiers(ModToolMaterials.COPPER, 2.5f, -2.8f))));

    public static final Item EMERALD_PAXEL = register("emerald_paxel",
            new PaxelItem(ModToolMaterials.EMERALD, new Item.Settings()
                    .maxDamage(ModToolMaterials.EMERALD.getDurability() * 2)
                    .attributeModifiers(MiningToolItem.createAttributeModifiers(ModToolMaterials.EMERALD, 3.5f, -2.7f))));

    public static final Item AMETHYST_PAXEL = register("amethyst_paxel",
            new PaxelItem(ModToolMaterials.AMETHYST, new Item.Settings()
                    .maxDamage(ModToolMaterials.AMETHYST.getDurability() * 2)
                    .attributeModifiers(MiningToolItem.createAttributeModifiers(ModToolMaterials.AMETHYST, 3.0f, -2.7f))));

    // Smart 3x3 Hammers (Shift = 1x1, Normal = 3x3)
    public static final Item COPPER_HAMMER = register("copper_hammer",
            new SmartHammerItem(ModToolMaterials.COPPER, new Item.Settings()
                    .maxDamage(ModToolMaterials.COPPER.getDurability() * 3)
                    .attributeModifiers(MiningToolItem.createAttributeModifiers(ModToolMaterials.COPPER, 4.0f, -3.2f))));

    public static final Item EMERALD_HAMMER = register("emerald_hammer",
            new SmartHammerItem(ModToolMaterials.EMERALD, new Item.Settings()
                    .maxDamage(ModToolMaterials.EMERALD.getDurability() * 3)
                    .attributeModifiers(MiningToolItem.createAttributeModifiers(ModToolMaterials.EMERALD, 5.0f, -3.1f))));

    public static final Item AMETHYST_HAMMER = register("amethyst_hammer",
            new SmartHammerItem(ModToolMaterials.AMETHYST, new Item.Settings()
                    .maxDamage(ModToolMaterials.AMETHYST.getDurability() * 3)
                    .attributeModifiers(MiningToolItem.createAttributeModifiers(ModToolMaterials.AMETHYST, 4.5f, -3.1f))));

    // Filtered Magnet
    public static final Item FILTERED_MAGNET = register("filtered_magnet",
            new FilteredMagnetItem(new Item.Settings()
                    .maxCount(1)
                    .rarity(Rarity.UNCOMMON)
                    .component(CoreGearComponents.MAGNET_DATA, MagnetData.DEFAULT)));

    // Socket Smithing Template & Upgrade Cores
    public static final Item SOCKET_SMITHING_TEMPLATE = register("socket_smithing_template",
            new SmithingTemplateItem(
                    Text.translatable("item.coregear.socket_smithing_template.applies_to").formatted(Formatting.BLUE),
                    Text.translatable("item.coregear.socket_smithing_template.ingredients").formatted(Formatting.BLUE),
                    Text.translatable("upgrade.coregear.socket_upgrade").formatted(Formatting.GRAY),
                    Text.translatable("item.coregear.socket_smithing_template.base_slot_description"),
                    Text.translatable("item.coregear.socket_smithing_template.additions_slot_description"),
                    List.of(
                            Identifier.ofVanilla("item/empty_slot_sword"),
                            Identifier.ofVanilla("item/empty_slot_pickaxe"),
                            Identifier.ofVanilla("item/empty_slot_axe"),
                            Identifier.ofVanilla("item/empty_slot_shovel")
                    ),
                    List.of(
                            Identifier.ofVanilla("item/empty_slot_emerald"),
                            Identifier.ofVanilla("item/empty_slot_amethyst_shard")
                    )
            ));

    public static final Item SPEED_CORE = register("speed_core",
            new UpgradeCoreItem("speed", Formatting.AQUA, new Item.Settings().rarity(Rarity.UNCOMMON)));
    public static final Item POWER_CORE = register("power_core",
            new UpgradeCoreItem("power", Formatting.RED, new Item.Settings().rarity(Rarity.UNCOMMON)));
    public static final Item VAMPIRIC_CORE = register("vampiric_core",
            new UpgradeCoreItem("vampiric", Formatting.DARK_RED, new Item.Settings().rarity(Rarity.RARE)));
    public static final Item SMELTING_CORE = register("smelting_core",
            new UpgradeCoreItem("smelting", Formatting.GOLD, new Item.Settings().rarity(Rarity.RARE)));
    public static final Item REACH_CORE = register("reach_core",
            new UpgradeCoreItem("reach", Formatting.LIGHT_PURPLE, new Item.Settings().rarity(Rarity.UNCOMMON)));
    public static final Item FROST_CORE = register("frost_core",
            new UpgradeCoreItem("frost", Formatting.BLUE, new Item.Settings().rarity(Rarity.UNCOMMON)));
    public static final Item WISDOM_CORE = register("wisdom_core",
            new UpgradeCoreItem("wisdom", Formatting.GREEN, new Item.Settings().rarity(Rarity.UNCOMMON)));
    public static final Item SOLAR_CORE = register("solar_core",
            new UpgradeCoreItem("solar", Formatting.YELLOW, new Item.Settings().rarity(Rarity.RARE)));

    // Armor Upgrade Cores
    public static final Item VITALITY_CORE = register("vitality_core",
            new UpgradeCoreItem("vitality", Formatting.GREEN, new Item.Settings().rarity(Rarity.UNCOMMON)));
    public static final Item AGILITY_CORE = register("agility_core",
            new UpgradeCoreItem("agility", Formatting.AQUA, new Item.Settings().rarity(Rarity.UNCOMMON)));
    public static final Item STEADFAST_CORE = register("steadfast_core",
            new UpgradeCoreItem("steadfast", Formatting.GRAY, new Item.Settings().rarity(Rarity.UNCOMMON)));
    public static final Item FEATHER_CORE = register("feather_core",
            new UpgradeCoreItem("feather", Formatting.WHITE, new Item.Settings().rarity(Rarity.UNCOMMON)));

    // Core Extractor (removes socketed cores in Crafting Table)
    public static final Item CORE_EXTRACTOR = register("core_extractor",
            new Item(new Item.Settings().maxCount(16).rarity(Rarity.UNCOMMON)));

    public static final ItemGroup COREGEAR_GROUP = Registry.register(
            Registries.ITEM_GROUP,
            CoreGearMod.id("coregear_tab"),
            FabricItemGroup.builder()
                    .displayName(Text.translatable("itemGroup.coregear.coregear_tab"))
                    .icon(() -> new ItemStack(FLAME_SWORD))
                    .entries((displayContext, entries) -> {
                        entries.add(COPPER_HELMET);
                        entries.add(COPPER_CHESTPLATE);
                        entries.add(COPPER_LEGGINGS);
                        entries.add(COPPER_BOOTS);

                        entries.add(EMERALD_HELMET);
                        entries.add(EMERALD_CHESTPLATE);
                        entries.add(EMERALD_LEGGINGS);
                        entries.add(EMERALD_BOOTS);

                        entries.add(AMETHYST_HELMET);
                        entries.add(AMETHYST_CHESTPLATE);
                        entries.add(AMETHYST_LEGGINGS);
                        entries.add(AMETHYST_BOOTS);

                        entries.add(FLAME_SWORD);
                        entries.add(GRAVITY_HAMMER);
                        entries.add(AMETHYST_SCYTHE);

                        entries.add(COPPER_PAXEL);
                        entries.add(EMERALD_PAXEL);
                        entries.add(AMETHYST_PAXEL);

                        entries.add(COPPER_HAMMER);
                        entries.add(EMERALD_HAMMER);
                        entries.add(AMETHYST_HAMMER);

                        entries.add(FILTERED_MAGNET);
                        entries.add(SOCKET_SMITHING_TEMPLATE);
                        entries.add(SPEED_CORE);
                        entries.add(POWER_CORE);
                        entries.add(VAMPIRIC_CORE);
                        entries.add(SMELTING_CORE);
                        entries.add(REACH_CORE);
                        entries.add(FROST_CORE);
                        entries.add(WISDOM_CORE);
                        entries.add(SOLAR_CORE);
                        entries.add(VITALITY_CORE);
                        entries.add(AGILITY_CORE);
                        entries.add(STEADFAST_CORE);
                        entries.add(FEATHER_CORE);
                        entries.add(CORE_EXTRACTOR);
                    })
                    .build()
    );

    private ModItems() {
    }

    private static <T extends Item> T register(String name, T item) {
        return Registry.register(Registries.ITEM, CoreGearMod.id(name), item);
    }

    public static void init() {
        // Also populate standard vanilla Creative tabs so players can grab all CoreGear items easily
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.COMBAT).register(entries -> {
            entries.add(COPPER_HELMET);
            entries.add(COPPER_CHESTPLATE);
            entries.add(COPPER_LEGGINGS);
            entries.add(COPPER_BOOTS);
            entries.add(EMERALD_HELMET);
            entries.add(EMERALD_CHESTPLATE);
            entries.add(EMERALD_LEGGINGS);
            entries.add(EMERALD_BOOTS);
            entries.add(AMETHYST_HELMET);
            entries.add(AMETHYST_CHESTPLATE);
            entries.add(AMETHYST_LEGGINGS);
            entries.add(AMETHYST_BOOTS);
            entries.add(FLAME_SWORD);
            entries.add(GRAVITY_HAMMER);
            entries.add(AMETHYST_SCYTHE);
        });
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS).register(entries -> {
            entries.add(COPPER_PAXEL);
            entries.add(EMERALD_PAXEL);
            entries.add(AMETHYST_PAXEL);
            entries.add(COPPER_HAMMER);
            entries.add(EMERALD_HAMMER);
            entries.add(AMETHYST_HAMMER);
            entries.add(FILTERED_MAGNET);
        });
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.INGREDIENTS).register(entries -> {
            entries.add(SOCKET_SMITHING_TEMPLATE);
            entries.add(SPEED_CORE);
            entries.add(POWER_CORE);
            entries.add(VAMPIRIC_CORE);
            entries.add(SMELTING_CORE);
            entries.add(REACH_CORE);
            entries.add(FROST_CORE);
            entries.add(WISDOM_CORE);
            entries.add(SOLAR_CORE);
            entries.add(VITALITY_CORE);
            entries.add(AGILITY_CORE);
            entries.add(STEADFAST_CORE);
            entries.add(FEATHER_CORE);
            entries.add(CORE_EXTRACTOR);
        });
    }
}
