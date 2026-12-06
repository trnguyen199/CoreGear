package com.coregear.item;

import com.coregear.Constants;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

public class ModArmorItem extends ArmorItem {
    public ModArmorItem(Holder<ArmorMaterial> material, Type type, Properties properties) {
        super(material, type, properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(Component.translatable("tooltip.coregear.full_set_header").withStyle(ChatFormatting.GOLD));
        if (this.material.is(Constants.id("copper"))) {
            tooltip.add(Component.translatable("tooltip.coregear.armor.copper.1").withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.translatable("tooltip.coregear.armor.copper.2").withStyle(ChatFormatting.AQUA));
        } else if (this.material.is(Constants.id("emerald"))) {
            tooltip.add(Component.translatable("tooltip.coregear.armor.emerald.1").withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.translatable("tooltip.coregear.armor.emerald.2").withStyle(ChatFormatting.GREEN));
        } else if (this.material.is(Constants.id("amethyst"))) {
            tooltip.add(Component.translatable("tooltip.coregear.armor.amethyst.1").withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.translatable("tooltip.coregear.armor.amethyst.2").withStyle(ChatFormatting.LIGHT_PURPLE));
        }
    }
}
