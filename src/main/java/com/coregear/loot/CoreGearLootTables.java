package com.coregear.loot;

import com.coregear.registry.ModItems;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.loot.LootPool;
import net.minecraft.loot.LootTable;
import net.minecraft.loot.LootTables;
import net.minecraft.loot.condition.RandomChanceLootCondition;
import net.minecraft.loot.entry.ItemEntry;
import net.minecraft.loot.provider.number.ConstantLootNumberProvider;
import net.minecraft.registry.RegistryKey;

import java.util.Set;

/**
 * Injects Socket Smithing Templates and Upgrade Cores into vanilla dungeon/structure chests.
 */
public final class CoreGearLootTables {
    private static final Set<RegistryKey<LootTable>> TARGET_CHESTS = Set.of(
            LootTables.ABANDONED_MINESHAFT_CHEST,
            LootTables.SIMPLE_DUNGEON_CHEST,
            LootTables.BASTION_TREASURE_CHEST,
            LootTables.ANCIENT_CITY_CHEST,
            LootTables.TRIAL_CHAMBERS_REWARD_CHEST
    );

    private CoreGearLootTables() {
    }

    public static void init() {
        LootTableEvents.MODIFY.register((key, tableBuilder, source, registries) -> {
            if (!source.isBuiltin() || !TARGET_CHESTS.contains(key)) {
                return;
            }
            LootPool.Builder pool = LootPool.builder()
                    .rolls(ConstantLootNumberProvider.create(1))
                    .conditionally(RandomChanceLootCondition.builder(0.28f))
                    .with(ItemEntry.builder(ModItems.SOCKET_SMITHING_TEMPLATE).weight(4))
                    .with(ItemEntry.builder(ModItems.SPEED_CORE).weight(2))
                    .with(ItemEntry.builder(ModItems.POWER_CORE).weight(2))
                    .with(ItemEntry.builder(ModItems.FROST_CORE).weight(2))
                    .with(ItemEntry.builder(ModItems.WISDOM_CORE).weight(2))
                    .with(ItemEntry.builder(ModItems.VITALITY_CORE).weight(2))
                    .with(ItemEntry.builder(ModItems.AGILITY_CORE).weight(2))
                    .with(ItemEntry.builder(ModItems.STEADFAST_CORE).weight(2))
                    .with(ItemEntry.builder(ModItems.FEATHER_CORE).weight(2))
                    .with(ItemEntry.builder(ModItems.VAMPIRIC_CORE).weight(1))
                    .with(ItemEntry.builder(ModItems.SMELTING_CORE).weight(1))
                    .with(ItemEntry.builder(ModItems.SOLAR_CORE).weight(1));
            tableBuilder.pool(pool);
        });
    }
}
