package com.coregear.item;

import com.coregear.registry.ModArmorMaterials;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterial;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.List;

/**
 * Custom armor piece that displays its material's Full Set Bonus tooltip.
 */
public class ModArmorItem extends ArmorItem {
    public ModArmorItem(RegistryEntry<ArmorMaterial> material, Type type, Settings settings) {
        super(material, type, settings);
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        super.appendTooltip(stack, context, tooltip, type);
        tooltip.add(Text.translatable("tooltip.coregear.full_set_header").formatted(Formatting.GOLD));
        if (this.material == ModArmorMaterials.COPPER) {
            tooltip.add(Text.translatable("tooltip.coregear.armor.copper.1").formatted(Formatting.GRAY));
            tooltip.add(Text.translatable("tooltip.coregear.armor.copper.2").formatted(Formatting.AQUA));
        } else if (this.material == ModArmorMaterials.EMERALD) {
            tooltip.add(Text.translatable("tooltip.coregear.armor.emerald.1").formatted(Formatting.GRAY));
            tooltip.add(Text.translatable("tooltip.coregear.armor.emerald.2").formatted(Formatting.GREEN));
        } else if (this.material == ModArmorMaterials.AMETHYST) {
            tooltip.add(Text.translatable("tooltip.coregear.armor.amethyst.1").formatted(Formatting.GRAY));
            tooltip.add(Text.translatable("tooltip.coregear.armor.amethyst.2").formatted(Formatting.LIGHT_PURPLE));
        }
    }
}
