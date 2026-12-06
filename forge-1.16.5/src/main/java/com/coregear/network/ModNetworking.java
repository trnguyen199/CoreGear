package com.coregear.network;

import com.coregear.CoreGearMod;
import com.coregear.item.FilteredMagnetItem;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraftforge.fml.network.NetworkEvent;
import net.minecraftforge.fml.network.NetworkRegistry;
import net.minecraftforge.fml.network.simple.SimpleChannel;

import java.util.function.Supplier;

public final class ModNetworking {
    private static final String PROTOCOL_VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            CoreGearMod.id("main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals
    );

    private ModNetworking() {
    }

    public static void init() {
        CHANNEL.registerMessage(0, ToggleMagnetPacket.class,
                ToggleMagnetPacket::encode,
                ToggleMagnetPacket::decode,
                ToggleMagnetPacket::handle);
    }

    public static class ToggleMagnetPacket {
        public static void encode(ToggleMagnetPacket msg, PacketBuffer buf) {
        }

        public static ToggleMagnetPacket decode(PacketBuffer buf) {
            return new ToggleMagnetPacket();
        }

        public static void handle(ToggleMagnetPacket msg, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                ServerPlayerEntity player = ctx.get().getSender();
                if (player != null) {
                    handleToggleMagnet(player);
                }
            });
            ctx.get().setPacketHandled(true);
        }
    }

    private static void handleToggleMagnet(ServerPlayerEntity player) {
        if (player.getMainHandItem().getItem() instanceof FilteredMagnetItem) {
            FilteredMagnetItem.toggleActiveWithFeedback(player, player.getMainHandItem());
            player.inventory.setChanged();
            return;
        }
        if (player.getOffhandItem().getItem() instanceof FilteredMagnetItem) {
            FilteredMagnetItem.toggleActiveWithFeedback(player, player.getOffhandItem());
            player.inventory.setChanged();
            return;
        }
        PlayerInventory inv = player.inventory;
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack stack = inv.getItem(i);
            if (stack.getItem() instanceof FilteredMagnetItem) {
                FilteredMagnetItem.toggleActiveWithFeedback(player, stack);
                inv.setChanged();
                return;
            }
        }
        player.displayClientMessage(new TranslationTextComponent("message.coregear.magnet.missing").withStyle(TextFormatting.YELLOW), true);
    }
}
