package com.coregear;

import com.coregear.client.CoreGearClientCommon;
import com.coregear.platform.FabricPlatformHelper;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;

public class CoreGearFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        KeyBindingHelper.registerKeyBinding(CoreGearClientCommon.TOGGLE_MAGNET_KEY);
        FabricPlatformHelper.setClientToggleMagnetSender(() ->
                ClientPlayNetworking.send(FabricPlatformHelper.TOGGLE_MAGNET_ID, PacketByteBufs.empty()));

        ClientTickEvents.END_CLIENT_TICK.register(CoreGearClientCommon::onClientTick);
        ItemTooltipCallback.EVENT.register((stack, context, lines) ->
                CoreGearClientCommon.appendSocketTooltips(stack, lines));
    }
}
