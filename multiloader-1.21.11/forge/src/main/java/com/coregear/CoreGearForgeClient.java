package com.coregear;

import com.coregear.client.CoreGearClientCommon;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

public final class CoreGearForgeClient {
    private CoreGearForgeClient() {
    }

    @Mod.EventBusSubscriber(modid = Constants.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static final class ModBusClientEvents {
        @SubscribeEvent
        public static void onRegisterKeys(RegisterKeyMappingsEvent event) {
            event.register(CoreGearClientCommon.TOGGLE_MAGNET_KEY);
        }
    }

    @Mod.EventBusSubscriber(modid = Constants.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
    public static final class ForgeBusClientEvents {
        @SubscribeEvent
        public static void onClientTick(TickEvent.ClientTickEvent.Post event) {
            CoreGearClientCommon.onClientTick(Minecraft.getInstance());
        }

        @SubscribeEvent
        public static void onItemTooltip(ItemTooltipEvent event) {
            CoreGearClientCommon.appendSocketTooltips(event.getItemStack(), event.getToolTip());
        }
    }
}