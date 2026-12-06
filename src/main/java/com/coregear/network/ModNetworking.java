package com.coregear.network;

import com.coregear.CoreGearMod;
import com.coregear.item.FilteredMagnetItem;
import io.netty.buffer.ByteBuf;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

/**
 * C2S networking payload for toggling the Filtered Magnet via client keybind.
 */
public final class ModNetworking {
    public record ToggleMagnetPayload() implements CustomPayload {
        public static final CustomPayload.Id<ToggleMagnetPayload> ID =
                new CustomPayload.Id<>(CoreGearMod.id("toggle_magnet"));
        public static final PacketCodec<ByteBuf, ToggleMagnetPayload> CODEC =
                PacketCodec.unit(new ToggleMagnetPayload());

        @Override
        public Id<? extends CustomPayload> getId() {
            return ID;
        }
    }

    private ModNetworking() {
    }

    public static void init() {
        PayloadTypeRegistry.playC2S().register(ToggleMagnetPayload.ID, ToggleMagnetPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(ToggleMagnetPayload.ID, (payload, context) ->
                context.server().execute(() -> handleToggleMagnet(context.player()))
        );
    }

    private static void handleToggleMagnet(ServerPlayerEntity player) {
        if (player == null) {
            return;
        }
        // Prefer mainhand or offhand, otherwise scan inventory
        if (player.getMainHandStack().getItem() instanceof FilteredMagnetItem) {
            FilteredMagnetItem.toggleActiveWithFeedback(player, player.getMainHandStack());
            player.getInventory().markDirty();
            player.currentScreenHandler.sendContentUpdates();
            return;
        }
        if (player.getOffHandStack().getItem() instanceof FilteredMagnetItem) {
            FilteredMagnetItem.toggleActiveWithFeedback(player, player.getOffHandStack());
            player.getInventory().markDirty();
            player.currentScreenHandler.sendContentUpdates();
            return;
        }
        PlayerInventory inv = player.getInventory();
        for (int i = 0; i < inv.size(); i++) {
            ItemStack stack = inv.getStack(i);
            if (stack.getItem() instanceof FilteredMagnetItem) {
                FilteredMagnetItem.toggleActiveWithFeedback(player, stack);
                inv.markDirty();
                player.currentScreenHandler.sendContentUpdates();
                return;
            }
        }
        player.sendMessage(Text.translatable("message.coregear.magnet.missing").formatted(Formatting.YELLOW), true);
    }
}
