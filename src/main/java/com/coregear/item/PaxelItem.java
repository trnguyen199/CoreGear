package com.coregear.item;

import com.coregear.registry.ModTags;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.item.Items;
import net.minecraft.item.MiningToolItem;
import net.minecraft.item.ToolMaterial;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;

import java.util.List;

/**
 * Paxel: 3-in-1 multi-tool combining Pickaxe, Axe, and Shovel via #coregear:mineable/paxel.
 */
public class PaxelItem extends MiningToolItem {
    public PaxelItem(ToolMaterial material, Settings settings) {
        super(material, ModTags.Blocks.PAXEL_MINEABLE, settings);
    }

    @Override
    public ActionResult useOnBlock(ItemUsageContext context) {
        ActionResult axeResult = Items.NETHERITE_AXE.useOnBlock(context);
        if (axeResult != ActionResult.PASS) {
            return axeResult;
        }
        return Items.NETHERITE_SHOVEL.useOnBlock(context);
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        super.appendTooltip(stack, context, tooltip, type);
        tooltip.add(Text.translatable("tooltip.coregear.paxel.1").formatted(Formatting.YELLOW));
        tooltip.add(Text.translatable("tooltip.coregear.paxel.2").formatted(Formatting.GRAY));
    }
}
