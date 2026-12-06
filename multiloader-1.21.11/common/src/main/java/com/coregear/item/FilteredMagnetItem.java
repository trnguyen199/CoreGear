package com.coregear.item;

import com.coregear.component.CoreGearComponents;
import com.coregear.component.MagnetData;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

import java.util.function.Consumer;

public class FilteredMagnetItem extends Item {
    public FilteredMagnetItem(Properties properties) {
        super(properties);
    }

    public static MagnetData getData(ItemStack stack) {
        return stack.getOrDefault(CoreGearComponents.MAGNET_DATA.get(), MagnetData.DEFAULT);
    }

    public static void toggleActiveWithFeedback(Player player, ItemStack stack) {
        MagnetData next = getData(stack).toggleActive();
        stack.set(CoreGearComponents.MAGNET_DATA.get(), next);

        float pitch = next.active() ? 1.35f : 0.8f;
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.55f, pitch);

        String key = next.active()
                ? (next.filterEnabled() ? "message.coregear.magnet.on_filtered" : "message.coregear.magnet.on")
                : "message.coregear.magnet.off";
        ChatFormatting color = next.active() ? ChatFormatting.GREEN : ChatFormatting.RED;
        player.displayClientMessage(Component.translatable(key).withStyle(color), true);
    }

    @Override
    public InteractionResult use(Level level, Player user, InteractionHand hand) {
        ItemStack stack = user.getItemInHand(hand);
        if (!level.isClientSide()) {
            if (user.isShiftKeyDown()) {
                MagnetData next = getData(stack).toggleFilter();
                stack.set(CoreGearComponents.MAGNET_DATA.get(), next);
                float pitch = next.filterEnabled() ? 1.2f : 0.75f;
                level.playSound(null, user.getX(), user.getY(), user.getZ(),
                        SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.PLAYERS, 0.6f, pitch);
                String key = next.filterEnabled() ? "message.coregear.magnet.filter_on" : "message.coregear.magnet.filter_off";
                user.displayClientMessage(Component.translatable(key).withStyle(ChatFormatting.AQUA), true);
            } else {
                toggleActiveWithFeedback(user, stack);
            }
        }
        return level.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.CONSUME;
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return getData(stack).active() || super.isFoil(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, display, tooltip, flag);
        MagnetData data = getData(stack);
        tooltip.accept(Component.translatable(data.active() ? "tooltip.coregear.magnet.status_on" : "tooltip.coregear.magnet.status_off")
                .withStyle(data.active() ? ChatFormatting.GREEN : ChatFormatting.RED));
        tooltip.accept(Component.translatable(data.filterEnabled() ? "tooltip.coregear.magnet.filter_on" : "tooltip.coregear.magnet.filter_off")
                .withStyle(data.filterEnabled() ? ChatFormatting.AQUA : ChatFormatting.YELLOW));
        tooltip.accept(Component.translatable("tooltip.coregear.magnet.help.1").withStyle(ChatFormatting.GRAY));
        tooltip.accept(Component.translatable("tooltip.coregear.magnet.help.2").withStyle(ChatFormatting.GRAY));
    }
}

