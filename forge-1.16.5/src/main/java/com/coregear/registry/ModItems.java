package com.coregear.registry;

import com.coregear.CoreGearMod;
import com.coregear.item.AmethystScytheItem;
import com.coregear.item.FilteredMagnetItem;
import com.coregear.item.FlameSwordItem;
import com.coregear.item.GravityHammerItem;
import com.coregear.item.ModArmorItem;
import com.coregear.item.PaxelItem;
import com.coregear.item.SmartHammerItem;
import com.coregear.item.UpgradeCoreItem;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Rarity;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, CoreGearMod.MOD_ID);

    public static final ItemGroup COREGEAR_TAB = new ItemGroup("coregear.coregear_tab") {
        @Override
        public ItemStack makeIcon() {
            return new ItemStack(FLAME_SWORD.get());
        }
    };

    private static Item.Properties baseProps() {
        return new Item.Properties().tab(COREGEAR_TAB);
    }

    public static final RegistryObject<Item> COPPER_HELMET = ITEMS.register("copper_helmet",
            () -> new ModArmorItem(ModArmorMaterials.COPPER, EquipmentSlotType.HEAD, baseProps()));
    public static final RegistryObject<Item> COPPER_CHESTPLATE = ITEMS.register("copper_chestplate",
            () -> new ModArmorItem(ModArmorMaterials.COPPER, EquipmentSlotType.CHEST, baseProps()));
    public static final RegistryObject<Item> COPPER_LEGGINGS = ITEMS.register("copper_leggings",
            () -> new ModArmorItem(ModArmorMaterials.COPPER, EquipmentSlotType.LEGS, baseProps()));
    public static final RegistryObject<Item> COPPER_BOOTS = ITEMS.register("copper_boots",
            () -> new ModArmorItem(ModArmorMaterials.COPPER, EquipmentSlotType.FEET, baseProps()));

    public static final RegistryObject<Item> EMERALD_HELMET = ITEMS.register("emerald_helmet",
            () -> new ModArmorItem(ModArmorMaterials.EMERALD, EquipmentSlotType.HEAD, baseProps()));
    public static final RegistryObject<Item> EMERALD_CHESTPLATE = ITEMS.register("emerald_chestplate",
            () -> new ModArmorItem(ModArmorMaterials.EMERALD, EquipmentSlotType.CHEST, baseProps()));
    public static final RegistryObject<Item> EMERALD_LEGGINGS = ITEMS.register("emerald_leggings",
            () -> new ModArmorItem(ModArmorMaterials.EMERALD, EquipmentSlotType.LEGS, baseProps()));
    public static final RegistryObject<Item> EMERALD_BOOTS = ITEMS.register("emerald_boots",
            () -> new ModArmorItem(ModArmorMaterials.EMERALD, EquipmentSlotType.FEET, baseProps()));

    public static final RegistryObject<Item> AMETHYST_HELMET = ITEMS.register("amethyst_helmet",
            () -> new ModArmorItem(ModArmorMaterials.AMETHYST, EquipmentSlotType.HEAD, baseProps()));
    public static final RegistryObject<Item> AMETHYST_CHESTPLATE = ITEMS.register("amethyst_chestplate",
            () -> new ModArmorItem(ModArmorMaterials.AMETHYST, EquipmentSlotType.CHEST, baseProps()));
    public static final RegistryObject<Item> AMETHYST_LEGGINGS = ITEMS.register("amethyst_leggings",
            () -> new ModArmorItem(ModArmorMaterials.AMETHYST, EquipmentSlotType.LEGS, baseProps()));
    public static final RegistryObject<Item> AMETHYST_BOOTS = ITEMS.register("amethyst_boots",
            () -> new ModArmorItem(ModArmorMaterials.AMETHYST, EquipmentSlotType.FEET, baseProps()));

    public static final RegistryObject<Item> FLAME_SWORD = ITEMS.register("flame_sword",
            () -> new FlameSwordItem(ModToolMaterials.FLAME, 4, -2.5f, baseProps().rarity(Rarity.RARE)));
    public static final RegistryObject<Item> GRAVITY_HAMMER = ITEMS.register("gravity_hammer",
            () -> new GravityHammerItem(ModToolMaterials.GRAVITY, 6, -3.0f, baseProps().rarity(Rarity.RARE)));
    public static final RegistryObject<Item> AMETHYST_SCYTHE = ITEMS.register("amethyst_scythe",
            () -> new AmethystScytheItem(ModToolMaterials.AMETHYST, 3, -2.3f, baseProps().rarity(Rarity.UNCOMMON)));

    public static final RegistryObject<Item> COPPER_PAXEL = ITEMS.register("copper_paxel",
            () -> new PaxelItem(ModToolMaterials.COPPER, 2.5f, -2.8f,
                    baseProps().durability(ModToolMaterials.COPPER.getUses() * 2)));
    public static final RegistryObject<Item> EMERALD_PAXEL = ITEMS.register("emerald_paxel",
            () -> new PaxelItem(ModToolMaterials.EMERALD, 3.5f, -2.7f,
                    baseProps().durability(ModToolMaterials.EMERALD.getUses() * 2)));
    public static final RegistryObject<Item> AMETHYST_PAXEL = ITEMS.register("amethyst_paxel",
            () -> new PaxelItem(ModToolMaterials.AMETHYST, 3.0f, -2.7f,
                    baseProps().durability(ModToolMaterials.AMETHYST.getUses() * 2)));

    public static final RegistryObject<Item> COPPER_HAMMER = ITEMS.register("copper_hammer",
            () -> new SmartHammerItem(ModToolMaterials.COPPER, 4.0f, -3.2f,
                    baseProps().durability(ModToolMaterials.COPPER.getUses() * 3)));
    public static final RegistryObject<Item> EMERALD_HAMMER = ITEMS.register("emerald_hammer",
            () -> new SmartHammerItem(ModToolMaterials.EMERALD, 5.0f, -3.1f,
                    baseProps().durability(ModToolMaterials.EMERALD.getUses() * 3)));
    public static final RegistryObject<Item> AMETHYST_HAMMER = ITEMS.register("amethyst_hammer",
            () -> new SmartHammerItem(ModToolMaterials.AMETHYST, 4.5f, -3.1f,
                    baseProps().durability(ModToolMaterials.AMETHYST.getUses() * 3)));

    public static final RegistryObject<Item> FILTERED_MAGNET = ITEMS.register("filtered_magnet",
            () -> new FilteredMagnetItem(baseProps().stacksTo(1).rarity(Rarity.UNCOMMON)));

    public static final RegistryObject<Item> SOCKET_SMITHING_TEMPLATE = ITEMS.register("socket_smithing_template",
            () -> new Item(baseProps().rarity(Rarity.UNCOMMON)));

    public static final RegistryObject<Item> SPEED_CORE = ITEMS.register("speed_core",
            () -> new UpgradeCoreItem("speed", TextFormatting.AQUA, baseProps().rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> POWER_CORE = ITEMS.register("power_core",
            () -> new UpgradeCoreItem("power", TextFormatting.RED, baseProps().rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> VAMPIRIC_CORE = ITEMS.register("vampiric_core",
            () -> new UpgradeCoreItem("vampiric", TextFormatting.DARK_RED, baseProps().rarity(Rarity.RARE)));
    public static final RegistryObject<Item> SMELTING_CORE = ITEMS.register("smelting_core",
            () -> new UpgradeCoreItem("smelting", TextFormatting.GOLD, baseProps().rarity(Rarity.RARE)));
    public static final RegistryObject<Item> REACH_CORE = ITEMS.register("reach_core",
            () -> new UpgradeCoreItem("reach", TextFormatting.LIGHT_PURPLE, baseProps().rarity(Rarity.UNCOMMON)));

    private ModItems() {
    }
}
