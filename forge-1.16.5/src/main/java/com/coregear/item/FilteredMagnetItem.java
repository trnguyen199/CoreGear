package com.coregear.item;

import com.coregear.nbt.CoreGearNbt;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.List;

public class FilteredMagnetItem extends Item {
    public FilteredMagnetItem(Properties properties) {
        super(properties);
    }

    public static void toggleActiveWithFeedback(PlayerEntity player, ItemStack stack) {
        boolean nextActive = !CoreGearNbt.isMagnetActive(stack);
        boolean filterOn = CoreGearNbt.isMagnetFilterEnabled(stack);
        CoreGearNbt.setMagnetState(stack, nextActive, filterOn);

        float pitch = nextActive ? 1.35f : 0.8f;
        player.level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.EXPERIENCE_ORB_PICKUP, SoundCategory.PLAYERS, 0.55f, pitch);

        String key = nextActive
                ? (filterOn ? "message.coregear.magnet.on_filtered" : "message.coregear.magnet.on")
                : "message.coregear.magnet.off";
        TextFormatting color = nextActive ? TextFormatting.GREEN : TextFormatting.RED;
        player.displayClientMessage(new TranslationTextComponent(key).withStyle(color), true);
    }

    @Override
    public ActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getItemInHand(hand);
        if (!world.isClientSide) {
            if (user.isShiftKeyDown()) {
                boolean active = CoreGearNbt.isMagnetActive(stack);
                boolean nextFilter = !CoreGearNbt.isMagnetFilterEnabled(stack);
                CoreGearNbt.setMagnetState(stack, active, nextFilter);
                float pitch = nextFilter ? 1.2f : 0.75f;
                world.playSound(null, user.getX(), user.getY(), user.getZ(),
                        SoundEvents.UI_BUTTON_CLICK, SoundCategory.PLAYERS, 0.6f, pitch);
                String key = nextFilter ? "message.coregear.magnet.filter_on" : "message.coregear.magnet.filter_off";
                user.displayClientMessage(new TranslationTextComponent(key).withStyle(TextFormatting.AQUA), true);
            } else {
                toggleActiveWithFeedback(user, stack);
            }
        }
        return ActionResult.sidedSuccess(stack, world.isClientSide());
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return CoreGearNbt.isMagnetActive(stack) || super.isFoil(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable World world, List<ITextComponent> tooltip, ITooltipFlag flag) {
        super.appendHoverText(stack, world, tooltip, flag);
        boolean active = CoreGearNbt.isMagnetActive(stack);
        boolean filter = CoreGearNbt.isMagnetFilterEnabled(stack);
        tooltip.add(new TranslationTextComponent(active ? "tooltip.coregear.magnet.status_on" : "tooltip.coregear.magnet.status_off")
                .withStyle(active ? TextFormatting.GREEN : TextFormatting.RED));
        tooltip.add(new TranslationTextComponent(filter ? "tooltip.coregear.magnet.filter_on" : "tooltip.coregear.magnet.filter_off")
                .withStyle(filter ? TextFormatting.AQUA : TextFormatting.YELLOW));
        tooltip.add(new TranslationTextComponent("tooltip.coregear.magnet.help.1").withStyle(TextFormatting.GRAY));
        tooltip.add(new TranslationTextComponent("tooltip.coregear.magnet.help.2").withStyle(TextFormatting.GRAY));
    }
}
