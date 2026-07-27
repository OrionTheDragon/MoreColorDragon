package com.morecolordragon.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.minecraft.util.Uuids;

import java.util.UUID;

public record DragonColorSyncPayload(UUID dragonId, String abdomen, String back, String sides, String leftEye, String rightEye, String origAbdomen, String origBack, String origSides, String origLeftEye, String origRightEye) implements CustomPayload {

    public static final CustomPayload.Id<DragonColorSyncPayload> ID =
            new CustomPayload.Id<>(Identifier.of("morecolordragon", "color_sync"));

    public static final PacketCodec<net.minecraft.network.PacketByteBuf, DragonColorSyncPayload> CODEC = PacketCodec.of(
            DragonColorSyncPayload::write,
            DragonColorSyncPayload::new
    );

    private DragonColorSyncPayload(net.minecraft.network.PacketByteBuf buf) {
        this(
                buf.readUuid(),
                buf.readString(),
                buf.readString(),
                buf.readString(),
                buf.readString(),
                buf.readString(),
                buf.readString(),
                buf.readString(),
                buf.readString(),
                buf.readString(),
                buf.readString()
        );
    }

    private void write(net.minecraft.network.PacketByteBuf buf) {
        buf.writeUuid(this.dragonId);
        buf.writeString(this.abdomen);
        buf.writeString(this.back);
        buf.writeString(this.sides);
        buf.writeString(this.leftEye);
        buf.writeString(this.rightEye);
        buf.writeString(this.origAbdomen);
        buf.writeString(this.origBack);
        buf.writeString(this.origSides);
        buf.writeString(this.origLeftEye);
        buf.writeString(this.origRightEye);
    }

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
