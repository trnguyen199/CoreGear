package com.coregear;

import com.coregear.component.CoreGearComponents;
import com.coregear.component.SocketData;
import com.coregear.config.CoreGearConfig;
import com.coregear.item.SmartHammerItem;
import com.coregear.network.ModNetworking;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.ItemStack;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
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

        WorldRenderEvents.BLOCK_OUTLINE.register((worldRenderContext, blockOutlineContext) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player == null || client.world == null || client.player.isSneaking()
                    || !CoreGearConfig.get().enableSmartHammer3x3) {
                return true;
            }
            ItemStack mainHand = client.player.getMainHandStack();
            if (!(mainHand.getItem() instanceof SmartHammerItem)) {
                return true;
            }
            if (!(client.crosshairTarget instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) {
                return true;
            }
            BlockPos center = hit.getBlockPos();
            BlockState centerState = client.world.getBlockState(center);
            if (!mainHand.isSuitableFor(centerState)) {
                return true;
            }
            Vec3d camPos = worldRenderContext.camera().getPos();
            VertexConsumer lines = worldRenderContext.consumers().getBuffer(RenderLayer.getLines());
            for (BlockPos pos : SmartHammerItem.get3x3PlanePositions(center, hit.getSide())) {
                BlockState state = client.world.getBlockState(pos);
                if (state.isAir() || !mainHand.isSuitableFor(state)) {
                    continue;
                }
                WorldRenderer.drawBox(
                        worldRenderContext.matrixStack(),
                        lines,
                        pos.getX() - camPos.x, pos.getY() - camPos.y, pos.getZ() - camPos.z,
                        pos.getX() + 1.0 - camPos.x, pos.getY() + 1.0 - camPos.y, pos.getZ() + 1.0 - camPos.z,
                        0.2f, 0.85f, 1.0f, 0.55f
                );
            }
            return true;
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
                    case "frost" -> Formatting.BLUE;
                    case "wisdom" -> Formatting.GREEN;
                    case "solar" -> Formatting.YELLOW;
                    case "vitality" -> Formatting.GREEN;
                    case "agility" -> Formatting.AQUA;
                    case "steadfast" -> Formatting.GRAY;
                    case "feather" -> Formatting.WHITE;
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
