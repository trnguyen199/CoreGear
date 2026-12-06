package com.coregear;

import com.coregear.component.CoreGearComponents;
import com.coregear.component.SocketData;
import com.coregear.config.CoreGearConfig;
import com.coregear.network.ModNetworking;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.lwjgl.glfw.GLFW;

/**
 * Client entrypoint for CoreGear: registers magnet keybind and socket tooltips.
 */
public class CoreGearClient implements ClientModInitializer {
    private static KeyBinding toggleMagnetKey;
    private static boolean wasMagnetKeyDown = false;

    @Override
    public void onInitializeClient() {
        toggleMagnetKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.coregear.toggle_magnet",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_M,
                "category.coregear"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) {
                wasMagnetKeyDown = false;
                return;
            }

            boolean triggered = false;
            while (toggleMagnetKey.wasPressed()) {
                triggered = true;
            }

            // Fallback edge-detection in case another mod shares the same keycode in Minecraft's KeyBinding map
            InputUtil.Key boundKey = KeyBindingHelper.getBoundKeyOf(toggleMagnetKey);
            if (client.currentScreen == null
                    && boundKey.getCategory() == InputUtil.Type.KEYSYM
                    && boundKey.getCode() != GLFW.GLFW_KEY_UNKNOWN) {
                boolean isDown = InputUtil.isKeyPressed(client.getWindow().getHandle(), boundKey.getCode());
                if (isDown && !wasMagnetKeyDown && !triggered) {
                    triggered = true;
                }
                wasMagnetKeyDown = isDown;
            } else {
                wasMagnetKeyDown = false;
            }

            if (triggered && client.getNetworkHandler() != null) {
                ClientPlayNetworking.send(new ModNetworking.ToggleMagnetPayload());
            }
        });

        ItemTooltipCallback.EVENT.register((stack, context, type, lines) -> {
            SocketData data = stack.get(CoreGearComponents.SOCKET_DATA);
            if (data == null || data.cores().isEmpty()) {
                return;
            }
            int max = CoreGearConfig.get().maxSocketsPerItem;
            lines.add(Text.translatable("tooltip.coregear.sockets_header", data.cores().size(), max)
                    .formatted(Formatting.GOLD));
            for (String coreId : data.cores()) {
                Formatting color = switch (coreId) {
                    case "speed" -> Formatting.AQUA;
                    case "power" -> Formatting.RED;
                    case "vampiric" -> Formatting.DARK_RED;
                    case "smelting" -> Formatting.GOLD;
                    case "reach" -> Formatting.LIGHT_PURPLE;
                    default -> Formatting.WHITE;
                };
                MutableText line = Text.literal("  • ")
                        .formatted(Formatting.DARK_GRAY)
                        .append(Text.translatable("item.coregear." + coreId + "_core").formatted(color));
                lines.add(line);
            }
        });
    }
}
