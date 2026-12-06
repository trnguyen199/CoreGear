package com.coregear.registry;

import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.ToolMaterial;

public final class ModToolMaterials {
    public static final ToolMaterial COPPER = new ToolMaterial(
            BlockTags.INCORRECT_FOR_STONE_TOOL, 190, 5.5f, 1.5f, 14, ModTags.Items.COPPER_REPAIR);
    public static final ToolMaterial EMERALD = new ToolMaterial(
            BlockTags.INCORRECT_FOR_DIAMOND_TOOL, 1250, 8.5f, 3.5f, 18, ModTags.Items.EMERALD_REPAIR);
    public static final ToolMaterial AMETHYST = new ToolMaterial(
            BlockTags.INCORRECT_FOR_IRON_TOOL, 850, 7.5f, 3.0f, 22, ModTags.Items.AMETHYST_REPAIR);
    public static final ToolMaterial FLAME = new ToolMaterial(
            BlockTags.INCORRECT_FOR_DIAMOND_TOOL, 1561, 8.0f, 4.0f, 18, ModTags.Items.FLAME_REPAIR);
    public static final ToolMaterial GRAVITY = new ToolMaterial(
            BlockTags.INCORRECT_FOR_DIAMOND_TOOL, 1561, 8.0f, 5.0f, 15, ModTags.Items.GRAVITY_REPAIR);

    private ModToolMaterials() {
    }
}

