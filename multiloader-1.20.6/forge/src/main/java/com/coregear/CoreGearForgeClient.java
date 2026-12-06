package com.coregear;

import com.coregear.client.CoreGearClientCommon;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public final class CoreGearForgeClient {
    private CoreGearForgeClient() {
    }

    public static void onRegisterKeys(RegisterKeyMappingsEvent event) {
        event.register(CoreGearClientCommon.TOGGLE_MAGNET_KEY);
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            CoreGearClientCommon.onClientTick(Minecraft.getInstance());
        }
    }

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        CoreGearClientCommon.appendSocketTooltips(event.getItemStack(), event.getToolTip());
    }
}
