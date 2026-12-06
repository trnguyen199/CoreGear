package com.coregear.item;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.List;

/**
 * Upgrade Core / Rune item used in a Smithing Table with the Socket Smithing Template.
 */
public class UpgradeCoreItem extends Item {
    private final String coreId;
    private final Formatting color;

    public UpgradeCoreItem(String coreId, Formatting color, Settings settings) {
        super(settings);
        this.coreId = coreId;
        this.color = color;
    }

    public String getCoreId() {
        return coreId;
    }

    public Formatting getColor() {
        return color;
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        super.appendTooltip(stack, context, tooltip, type);
        tooltip.add(Text.translatable("tooltip.coregear.core." + coreId).formatted(color));
        tooltip.add(Text.translatable("tooltip.coregear.core.usage").formatted(Formatting.GRAY));
    }
}
