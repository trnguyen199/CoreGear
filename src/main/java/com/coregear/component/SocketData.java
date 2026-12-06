package com.coregear.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;

import java.util.ArrayList;
import java.util.List;

/**
 * Data Component storing upgrade cores socketed into a weapon or tool.
 */
public record SocketData(List<String> cores) {
    public static final SocketData EMPTY = new SocketData(List.of());

    public static final Codec<SocketData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.listOf().fieldOf("cores").forGetter(SocketData::cores)
    ).apply(instance, SocketData::new));

    public static final PacketCodec<ByteBuf, SocketData> PACKET_CODEC = PacketCodec.tuple(
            PacketCodecs.STRING.collect(PacketCodecs.toList()),
            SocketData::cores,
            SocketData::new
    );

    public SocketData withCore(String coreId) {
        List<String> next = new ArrayList<>(this.cores);
        next.add(coreId);
        return new SocketData(List.copyOf(next));
    }

    public int count(String coreId) {
        int total = 0;
        for (String c : cores) {
            if (c.equals(coreId)) {
                total++;
            }
        }
        return total;
    }

    public boolean hasCore(String coreId) {
        return cores.contains(coreId);
    }
}
