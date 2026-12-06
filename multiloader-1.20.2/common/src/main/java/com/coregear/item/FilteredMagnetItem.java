package com.coregear.item;

import com.coregear.nbt.CoreGearNbt;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class FilteredMagnetItem extends Item {
    public FilteredMagnetItem(Properties properties) {
        super(properties);
    }

    public static void toggleActiveWithFeedback(Player player, ItemStack stack) {
        boolean nextActive = !CoreGearNbt.isMagnetActive(stack);
        boolean filterOn = CoreGearNbt.isMagnetFilterEnabled(stack);
        CoreGearNbt.setMagnetState(stack, nextActive, filterOn);

        float pitch = nextActive ? 1.35f : 0.8f;
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.55f, pitch);

        String key = nextActive
                ? (filterOn ? "message.coregear.magnet.on_filtered" : "message.coregear.magnet.on")
                : "message.coregear.magnet.off";
        ChatFormatting color = nextActive ? ChatFormatting.GREEN : ChatFormatting.RED;
        player.displayClientMessage(Component.translatable(key).withStyle(color), true);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player user, InteractionHand hand) {
        ItemStack stack = user.getItemInHand(hand);
        if (!level.isClientSide) {
            if (user.isShiftKeyDown()) {
                boolean active = CoreGearNbt.isMagnetActive(stack);
                boolean nextFilter = !CoreGearNbt.isMagnetFilterEnabled(stack);
                CoreGearNbt.setMagnetState(stack, active, nextFilter);
                float pitch = nextFilter ? 1.2f : 0.75f;
                level.playSound(null, user.getX(), user.getY(), user.getZ(),
                        SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.PLAYERS, 0.6f, pitch);
                String key = nextFilter ? "message.coregear.magnet.filter_on" : "message.coregear.magnet.filter_off";
                user.displayClientMessage(Component.translatable(key).withStyle(ChatFormatting.AQUA), true);
            } else {
                toggleActiveWithFeedback(user, stack);
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return CoreGearNbt.isMagnetActive(stack) || super.isFoil(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        boolean active = CoreGearNbt.isMagnetActive(stack);
        boolean filter = CoreGearNbt.isMagnetFilterEnabled(stack);
        tooltip.add(Component.translatable(active ? "tooltip.coregear.magnet.status_on" : "tooltip.coregear.magnet.status_off")
                .withStyle(active ? ChatFormatting.GREEN : ChatFormatting.RED));
        tooltip.add(Component.translatable(filter ? "tooltip.coregear.magnet.filter_on" : "tooltip.coregear.magnet.filter_off")
                .withStyle(filter ? ChatFormatting.AQUA : ChatFormatting.YELLOW));
        tooltip.add(Component.translatable("tooltip.coregear.magnet.help.1").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.coregear.magnet.help.2").withStyle(ChatFormatting.GRAY));
    }
}
