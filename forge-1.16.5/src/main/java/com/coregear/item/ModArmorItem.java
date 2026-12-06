package com.coregear.item;

import com.coregear.registry.ModArmorMaterials;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.IArmorMaterial;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.List;

public class ModArmorItem extends ArmorItem {
    public ModArmorItem(IArmorMaterial material, EquipmentSlotType slot, Properties properties) {
        super(material, slot, properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable World world, List<ITextComponent> tooltip, ITooltipFlag flag) {
        super.appendHoverText(stack, world, tooltip, flag);
        tooltip.add(new TranslationTextComponent("tooltip.coregear.full_set_header").withStyle(TextFormatting.GOLD));
        if (this.material == ModArmorMaterials.COPPER) {
            tooltip.add(new TranslationTextComponent("tooltip.coregear.armor.copper.1").withStyle(TextFormatting.GRAY));
            tooltip.add(new TranslationTextComponent("tooltip.coregear.armor.copper.2").withStyle(TextFormatting.AQUA));
        } else if (this.material == ModArmorMaterials.EMERALD) {
            tooltip.add(new TranslationTextComponent("tooltip.coregear.armor.emerald.1").withStyle(TextFormatting.GRAY));
            tooltip.add(new TranslationTextComponent("tooltip.coregear.armor.emerald.2").withStyle(TextFormatting.GREEN));
        } else if (this.material == ModArmorMaterials.AMETHYST) {
            tooltip.add(new TranslationTextComponent("tooltip.coregear.armor.amethyst.1").withStyle(TextFormatting.GRAY));
            tooltip.add(new TranslationTextComponent("tooltip.coregear.armor.amethyst.2").withStyle(TextFormatting.LIGHT_PURPLE));
        }
    }
}
