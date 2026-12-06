package com.coregear;

import com.coregear.client.CoreGearClientCommon;
import net.minecraft.client.Minecraft;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

public final class CoreGearNeoForgeClient {
    private CoreGearNeoForgeClient() {
    }

    public static void onRegisterKeys(RegisterKeyMappingsEvent event) {
        event.register(CoreGearClientCommon.TOGGLE_MAGNET_KEY);
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        CoreGearClientCommon.onClientTick(Minecraft.getInstance());
    }

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        CoreGearClientCommon.appendSocketTooltips(event.getItemStack(), event.getToolTip());
    }
}

