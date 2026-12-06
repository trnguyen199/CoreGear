package com.coregear.item;

import com.coregear.registry.ModTags;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

public class PaxelItem extends DiggerItem {
    public PaxelItem(Tier tier, Properties properties) {
        super(tier, ModTags.Blocks.PAXEL_MINEABLE, properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(Component.translatable("tooltip.coregear.paxel.1").withStyle(ChatFormatting.YELLOW));
        tooltip.add(Component.translatable("tooltip.coregear.paxel.2").withStyle(ChatFormatting.GRAY));
    }
}
