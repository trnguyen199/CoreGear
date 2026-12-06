package com.coregear;

import com.coregear.config.CoreGearConfig;
import com.coregear.nbt.CoreGearNbt;
import com.coregear.network.ModNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.util.text.IFormattableTextComponent;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import org.lwjgl.glfw.GLFW;

import java.util.List;

public final class CoreGearClient {
    private static KeyBinding toggleMagnetKey;

    private CoreGearClient() {
    }

    public static void onClientSetup(final FMLClientSetupEvent event) {
        toggleMagnetKey = new KeyBinding("key.coregear.toggle_magnet", GLFW.GLFW_KEY_M, "category.coregear");
        ClientRegistry.registerKeyBinding(toggleMagnetKey);
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || toggleMagnetKey == null) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        while (toggleMagnetKey.consumeClick()) {
            ModNetworking.CHANNEL.sendToServer(new ModNetworking.ToggleMagnetPacket());
        }
    }

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        List<String> cores = CoreGearNbt.getSockets(event.getItemStack());
        if (cores.isEmpty()) return;
        int max = CoreGearConfig.get().maxSocketsPerItem;
        event.getToolTip().add(new TranslationTextComponent("tooltip.coregear.sockets_header", cores.size(), max)
                .withStyle(TextFormatting.GOLD));
        for (String coreId : cores) {
            TextFormatting color;
            switch (coreId) {
                case "speed": color = TextFormatting.AQUA; break;
                case "power": color = TextFormatting.RED; break;
                case "vampiric": color = TextFormatting.DARK_RED; break;
                case "smelting": color = TextFormatting.GOLD; break;
                case "reach": color = TextFormatting.LIGHT_PURPLE; break;
                default: color = TextFormatting.WHITE; break;
            }
            IFormattableTextComponent line = new StringTextComponent("  \u2022 ")
                    .withStyle(TextFormatting.DARK_GRAY)
                    .append(new TranslationTextComponent("item.coregear." + coreId + "_core").withStyle(color));
            event.getToolTip().add(line);
        }
    }
}
