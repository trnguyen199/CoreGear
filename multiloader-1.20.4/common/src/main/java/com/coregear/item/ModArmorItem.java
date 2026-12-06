package com.coregear.item;

import com.coregear.registry.ModArmorMaterials;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class ModArmorItem extends ArmorItem {
    public ModArmorItem(ArmorMaterial material, Type type, Properties properties) {
        super(material, type, properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        tooltip.add(Component.translatable("tooltip.coregear.full_set_header").withStyle(ChatFormatting.GOLD));
        if (this.material == ModArmorMaterials.COPPER) {
            tooltip.add(Component.translatable("tooltip.coregear.armor.copper.1").withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.translatable("tooltip.coregear.armor.copper.2").withStyle(ChatFormatting.AQUA));
        } else if (this.material == ModArmorMaterials.EMERALD) {
            tooltip.add(Component.translatable("tooltip.coregear.armor.emerald.1").withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.translatable("tooltip.coregear.armor.emerald.2").withStyle(ChatFormatting.GREEN));
        } else if (this.material == ModArmorMaterials.AMETHYST) {
            tooltip.add(Component.translatable("tooltip.coregear.armor.amethyst.1").withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.translatable("tooltip.coregear.armor.amethyst.2").withStyle(ChatFormatting.LIGHT_PURPLE));
        }
    }
}
