package com.coregear.registry;

import com.coregear.Constants;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public final class ModTags {
    public static final class Blocks {
        public static final TagKey<Block> PAXEL_MINEABLE = TagKey.create(
                Registries.BLOCK, Constants.id("mineable/paxel"));
        public static final TagKey<Block> RARE_ORES = TagKey.create(
                Registries.BLOCK, Constants.id("rare_ores"));

        private Blocks() {
        }
    }

    public static final class Items {
        public static final TagKey<Item> SOCKETABLE = TagKey.create(
                Registries.ITEM, Constants.id("socketable"));
        public static final TagKey<Item> UPGRADE_CORES = TagKey.create(
                Registries.ITEM, Constants.id("upgrade_cores"));
        public static final TagKey<Item> COPPER_REPAIR = TagKey.create(
                Registries.ITEM, Constants.id("copper_repair"));
        public static final TagKey<Item> EMERALD_REPAIR = TagKey.create(
                Registries.ITEM, Constants.id("emerald_repair"));
        public static final TagKey<Item> AMETHYST_REPAIR = TagKey.create(
                Registries.ITEM, Constants.id("amethyst_repair"));
        public static final TagKey<Item> FLAME_REPAIR = TagKey.create(
                Registries.ITEM, Constants.id("flame_repair"));
        public static final TagKey<Item> GRAVITY_REPAIR = TagKey.create(
                Registries.ITEM, Constants.id("gravity_repair"));

        private Items() {
        }
    }

    private ModTags() {
    }
}

