package com.coregear.item;

import com.coregear.component.CoreGearComponents;
import com.coregear.component.MagnetData;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

import java.util.List;

/**
 * Filtered Magnet:
 * - Right-click (or press Keybind) to toggle magnet attraction ON/OFF.
 * - Shift + Right-click to toggle the trash filter (Cobblestone, Dirt, Gravel, etc.).
 */
public class FilteredMagnetItem extends Item {
    public FilteredMagnetItem(Settings settings) {
        super(settings);
    }

    public static MagnetData getData(ItemStack stack) {
        return stack.getOrDefault(CoreGearComponents.MAGNET_DATA, MagnetData.DEFAULT);
    }

    public static void toggleActiveWithFeedback(PlayerEntity player, ItemStack stack) {
        MagnetData next = getData(stack).toggleActive();
        stack.set(CoreGearComponents.MAGNET_DATA, next);

        float pitch = next.active() ? 1.35f : 0.8f;
        player.getWorld().playSound(
                null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, SoundCategory.PLAYERS,
                0.55f, pitch
        );

        String key = next.active()
                ? (next.filterEnabled() ? "message.coregear.magnet.on_filtered" : "message.coregear.magnet.on")
                : "message.coregear.magnet.off";
        Formatting color = next.active() ? Formatting.GREEN : Formatting.RED;
        player.sendMessage(Text.translatable(key).formatted(color), true);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (!world.isClient) {
            if (user.isSneaking()) {
                MagnetData next = getData(stack).toggleFilter();
                stack.set(CoreGearComponents.MAGNET_DATA, next);
                float pitch = next.filterEnabled() ? 1.2f : 0.75f;
                world.playSound(
                        null, user.getX(), user.getY(), user.getZ(),
                        SoundEvents.UI_BUTTON_CLICK.value(), SoundCategory.PLAYERS,
                        0.6f, pitch
                );
                String key = next.filterEnabled()
                        ? "message.coregear.magnet.filter_on"
                        : "message.coregear.magnet.filter_off";
                user.sendMessage(Text.translatable(key).formatted(Formatting.AQUA), true);
            } else {
                toggleActiveWithFeedback(user, stack);
            }
        }
        return TypedActionResult.success(stack, world.isClient());
    }

    @Override
    public boolean hasGlint(ItemStack stack) {
        return getData(stack).active() || super.hasGlint(stack);
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        super.appendTooltip(stack, context, tooltip, type);
        MagnetData data = getData(stack);
        tooltip.add(Text.translatable(
                data.active() ? "tooltip.coregear.magnet.status_on" : "tooltip.coregear.magnet.status_off"
        ).formatted(data.active() ? Formatting.GREEN : Formatting.RED));
        tooltip.add(Text.translatable(
                data.filterEnabled() ? "tooltip.coregear.magnet.filter_on" : "tooltip.coregear.magnet.filter_off"
        ).formatted(data.filterEnabled() ? Formatting.AQUA : Formatting.YELLOW));
        tooltip.add(Text.translatable("tooltip.coregear.magnet.help.1").formatted(Formatting.GRAY));
        tooltip.add(Text.translatable("tooltip.coregear.magnet.help.2").formatted(Formatting.GRAY));
    }
}
