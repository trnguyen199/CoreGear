package com.coregear.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class UpgradeCoreItem extends Item {
    private final String coreId;
    private final ChatFormatting color;

    public UpgradeCoreItem(String coreId, ChatFormatting color, Properties properties) {
        super(properties);
        this.coreId = coreId;
        this.color = color;
    }

    public String getCoreId() {
        return coreId;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        tooltip.add(Component.translatable("tooltip.coregear.core." + coreId).withStyle(color));
        tooltip.add(Component.translatable("tooltip.coregear.core.usage").withStyle(ChatFormatting.GRAY));
    }
}
