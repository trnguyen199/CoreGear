package com.coregear.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.function.Consumer;

public class ModArmorItem extends Item {
    private final String materialKey;

    public ModArmorItem(String materialKey, Properties properties) {
        super(properties);
        this.materialKey = materialKey;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, display, tooltip, flag);
        tooltip.accept(Component.translatable("tooltip.coregear.full_set_header").withStyle(ChatFormatting.GOLD));
        switch (materialKey) {
            case "copper" -> {
                tooltip.accept(Component.translatable("tooltip.coregear.armor.copper.1").withStyle(ChatFormatting.GRAY));
                tooltip.accept(Component.translatable("tooltip.coregear.armor.copper.2").withStyle(ChatFormatting.AQUA));
            }
            case "emerald" -> {
                tooltip.accept(Component.translatable("tooltip.coregear.armor.emerald.1").withStyle(ChatFormatting.GRAY));
                tooltip.accept(Component.translatable("tooltip.coregear.armor.emerald.2").withStyle(ChatFormatting.GREEN));
            }
            case "amethyst" -> {
                tooltip.accept(Component.translatable("tooltip.coregear.armor.amethyst.1").withStyle(ChatFormatting.GRAY));
                tooltip.accept(Component.translatable("tooltip.coregear.armor.amethyst.2").withStyle(ChatFormatting.LIGHT_PURPLE));
            }
            default -> {
            }
        }
    }
}

