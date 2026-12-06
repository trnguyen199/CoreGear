package com.coregear.network;

import com.coregear.Constants;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record ToggleMagnetPayload() implements CustomPacketPayload {
    public static final Type<ToggleMagnetPayload> TYPE = new Type<>(Constants.id("toggle_magnet"));
    public static final StreamCodec<ByteBuf, ToggleMagnetPayload> STREAM_CODEC = StreamCodec.unit(new ToggleMagnetPayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}

