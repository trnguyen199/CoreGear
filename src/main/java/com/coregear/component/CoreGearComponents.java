package com.coregear.component;

import com.coregear.CoreGearMod;
import net.minecraft.component.ComponentType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/**
 * Registers custom Minecraft 1.21.1 Data Components for sockets and magnet state.
 */
public final class CoreGearComponents {
    public static final ComponentType<SocketData> SOCKET_DATA = Registry.register(
            Registries.DATA_COMPONENT_TYPE,
            CoreGearMod.id("socket_data"),
            ComponentType.<SocketData>builder()
                    .codec(SocketData.CODEC)
                    .packetCodec(SocketData.PACKET_CODEC)
                    .build()
    );

    public static final ComponentType<MagnetData> MAGNET_DATA = Registry.register(
            Registries.DATA_COMPONENT_TYPE,
            CoreGearMod.id("magnet_data"),
            ComponentType.<MagnetData>builder()
                    .codec(MagnetData.CODEC)
                    .packetCodec(MagnetData.PACKET_CODEC)
                    .build()
    );

    private CoreGearComponents() {
    }

    public static void init() {
        // Class-load triggers static registration
    }
}
