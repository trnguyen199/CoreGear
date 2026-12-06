package com.coregear.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;

import java.util.List;

public class ModArmorItem extends ArmorItem {
    private final String materialKey;

    public ModArmorItem(String materialKey, ArmorMaterial material, ArmorType type, Properties properties) {
        super(material, type, properties);
        this.materialKey = materialKey;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(Component.translatable("tooltip.coregear.full_set_header").withStyle(ChatFormatting.GOLD));
        switch (materialKey) {
            case "copper" -> {
                tooltip.add(Component.translatable("tooltip.coregear.armor.copper.1").withStyle(ChatFormatting.GRAY));
                tooltip.add(Component.translatable("tooltip.coregear.armor.copper.2").withStyle(ChatFormatting.AQUA));
            }
            case "emerald" -> {
                tooltip.add(Component.translatable("tooltip.coregear.armor.emerald.1").withStyle(ChatFormatting.GRAY));
                tooltip.add(Component.translatable("tooltip.coregear.armor.emerald.2").withStyle(ChatFormatting.GREEN));
            }
            case "amethyst" -> {
                tooltip.add(Component.translatable("tooltip.coregear.armor.amethyst.1").withStyle(ChatFormatting.GRAY));
                tooltip.add(Component.translatable("tooltip.coregear.armor.amethyst.2").withStyle(ChatFormatting.LIGHT_PURPLE));
            }
            default -> {
            }
        }
    }
}
