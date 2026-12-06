package com.coregear.registry;

import com.coregear.CoreGearMod;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ITag;
import net.minecraft.tags.ItemTags;

public final class ModTags {
    public static final class Blocks {
        public static final ITag.INamedTag<Block> RARE_ORES = BlockTags.bind(CoreGearMod.id("rare_ores").toString());

        private Blocks() {
        }
    }

    public static final class Items {
        public static final ITag.INamedTag<Item> SOCKETABLE = ItemTags.bind(CoreGearMod.id("socketable").toString());
        public static final ITag.INamedTag<Item> UPGRADE_CORES = ItemTags.bind(CoreGearMod.id("upgrade_cores").toString());

        private Items() {
        }
    }

    private ModTags() {
    }
}
