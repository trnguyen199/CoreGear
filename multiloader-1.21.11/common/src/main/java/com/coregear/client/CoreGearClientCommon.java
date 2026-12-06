package com.coregear.client;

import com.coregear.component.CoreGearComponents;
import com.coregear.component.SocketData;
import com.coregear.config.CoreGearConfig;
import com.coregear.platform.Services;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;

import java.util.List;

public final class CoreGearClientCommon {
    public static final KeyMapping TOGGLE_MAGNET_KEY = new KeyMapping(
            "key.coregear.toggle_magnet",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_M,
            KeyMapping.Category.MISC
    );

    private CoreGearClientCommon() {
    }

    public static void onClientTick(Minecraft client) {
        if (client.player == null) return;
        while (TOGGLE_MAGNET_KEY.consumeClick()) {
            if (client.getConnection() != null) {
                Services.PLATFORM.sendToggleMagnetToServer();
            }
        }
    }

    public static void appendSocketTooltips(ItemStack stack, List<Component> lines) {
        SocketData data = stack.get(CoreGearComponents.SOCKET_DATA.get());
        if (data == null || data.cores().isEmpty()) return;
        int max = CoreGearConfig.get().maxSocketsPerItem;
        lines.add(Component.translatable("tooltip.coregear.sockets_header", data.cores().size(), max)
                .withStyle(ChatFormatting.GOLD));
        for (String coreId : data.cores()) {
            ChatFormatting color = switch (coreId) {
                case "speed" -> ChatFormatting.AQUA;
                case "power" -> ChatFormatting.RED;
                case "vampiric" -> ChatFormatting.DARK_RED;
                case "smelting" -> ChatFormatting.GOLD;
                case "reach" -> ChatFormatting.LIGHT_PURPLE;
                default -> ChatFormatting.WHITE;
            };
            MutableComponent line = Component.literal("  \u2022 ")
                    .withStyle(ChatFormatting.DARK_GRAY)
                    .append(Component.translatable("item.coregear." + coreId + "_core").withStyle(color));
            lines.add(line);
        }
    }
}


