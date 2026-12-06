package com.coregear.item;

import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.List;

public class UpgradeCoreItem extends Item {
    private final String coreId;
    private final TextFormatting color;

    public UpgradeCoreItem(String coreId, TextFormatting color, Properties properties) {
        super(properties);
        this.coreId = coreId;
        this.color = color;
    }

    public String getCoreId() {
        return coreId;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable World world, List<ITextComponent> tooltip, ITooltipFlag flag) {
        super.appendHoverText(stack, world, tooltip, flag);
        tooltip.add(new TranslationTextComponent("tooltip.coregear.core." + coreId).withStyle(color));
        tooltip.add(new TranslationTextComponent("tooltip.coregear.core.usage").withStyle(TextFormatting.GRAY));
    }
}
