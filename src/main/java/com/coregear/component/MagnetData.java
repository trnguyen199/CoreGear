package com.coregear.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;

/**
 * Data Component storing the active toggle and trash-filter toggle of a Filtered Magnet.
 */
public record MagnetData(boolean active, boolean filterEnabled) {
    public static final MagnetData DEFAULT = new MagnetData(false, false);

    public static final Codec<MagnetData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.BOOL.fieldOf("active").forGetter(MagnetData::active),
            Codec.BOOL.fieldOf("filter_enabled").forGetter(MagnetData::filterEnabled)
    ).apply(instance, MagnetData::new));

    public static final PacketCodec<ByteBuf, MagnetData> PACKET_CODEC = PacketCodec.tuple(
            PacketCodecs.BOOL, MagnetData::active,
            PacketCodecs.BOOL, MagnetData::filterEnabled,
            MagnetData::new
    );

    public MagnetData toggleActive() {
        return new MagnetData(!active, filterEnabled);
    }

    public MagnetData toggleFilter() {
        return new MagnetData(active, !filterEnabled);
    }
}
