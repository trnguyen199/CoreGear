package com.coregear.item;

import com.coregear.registry.ModTags;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

public class PaxelItem extends DiggerItem {
    public PaxelItem(ToolMaterial tier, float attackDamage, float attackSpeed, Properties properties) {
        super(tier, ModTags.Blocks.PAXEL_MINEABLE, attackDamage, attackSpeed, properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(Component.translatable("tooltip.coregear.paxel.1").withStyle(ChatFormatting.YELLOW));
        tooltip.add(Component.translatable("tooltip.coregear.paxel.2").withStyle(ChatFormatting.GRAY));
    }
}
