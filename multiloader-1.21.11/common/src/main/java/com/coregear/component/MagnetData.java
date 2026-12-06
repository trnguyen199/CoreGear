package com.coregear.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record MagnetData(boolean active, boolean filterEnabled) {
    public static final MagnetData DEFAULT = new MagnetData(false, false);

    public static final Codec<MagnetData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.BOOL.fieldOf("active").forGetter(MagnetData::active),
            Codec.BOOL.fieldOf("filter_enabled").forGetter(MagnetData::filterEnabled)
    ).apply(instance, MagnetData::new));

    public static final StreamCodec<ByteBuf, MagnetData> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, MagnetData::active,
            ByteBufCodecs.BOOL, MagnetData::filterEnabled,
            MagnetData::new
    );

    public MagnetData toggleActive() {
        return new MagnetData(!active, filterEnabled);
    }

    public MagnetData toggleFilter() {
        return new MagnetData(active, !filterEnabled);
    }
}

