package com.coregear.registry;

import com.coregear.CoreGearMod;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;

/**
 * Custom block and item tags used by Paxels, Amethyst Armor, and Socket Smithing Recipes.
 */
public final class ModTags {
    public static final class Blocks {
        public static final TagKey<Block> PAXEL_MINEABLE = TagKey.of(
                RegistryKeys.BLOCK, CoreGearMod.id("mineable/paxel"));
        public static final TagKey<Block> RARE_ORES = TagKey.of(
                RegistryKeys.BLOCK, CoreGearMod.id("rare_ores"));

        private Blocks() {
        }
    }

    public static final class Items {
        public static final TagKey<Item> SOCKETABLE = TagKey.of(
                RegistryKeys.ITEM, CoreGearMod.id("socketable"));
        public static final TagKey<Item> UPGRADE_CORES = TagKey.of(
                RegistryKeys.ITEM, CoreGearMod.id("upgrade_cores"));

        private Items() {
        }
    }

    private ModTags() {
    }
}
