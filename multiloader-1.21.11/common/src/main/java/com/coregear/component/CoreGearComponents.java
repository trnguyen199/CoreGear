package com.coregear.component;

import com.coregear.platform.Services;
import net.minecraft.core.component.DataComponentType;

import java.util.function.Supplier;

public final class CoreGearComponents {
    public static Supplier<DataComponentType<SocketData>> SOCKET_DATA;
    public static Supplier<DataComponentType<MagnetData>> MAGNET_DATA;

    private CoreGearComponents() {
    }

    public static void init() {
        SOCKET_DATA = Services.PLATFORM.registerDataComponent("socket_data",
                builder -> builder.persistent(SocketData.CODEC).networkSynchronized(SocketData.STREAM_CODEC));
        MAGNET_DATA = Services.PLATFORM.registerDataComponent("magnet_data",
                builder -> builder.persistent(MagnetData.CODEC).networkSynchronized(MagnetData.STREAM_CODEC));
    }
}

