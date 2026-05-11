package com.wavedashmod.packet;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;

public record WavedashPacket(Vec3d boost)
        implements CustomPayload {

    public static final Id<WavedashPacket> ID =
            new Id<>(
                    Identifier.of(
                            "wavedashmod",
                            "wavedash"
                    )
            );

    public static final PacketCodec<
            RegistryByteBuf,
            WavedashPacket
    > CODEC =
            PacketCodec.of(

                    (packet, buf) -> {
                        buf.writeDouble(packet.boost().x);
                        buf.writeDouble(packet.boost().y);
                        buf.writeDouble(packet.boost().z);
                    },

                    buf -> new WavedashPacket(
                            new Vec3d(
                                    buf.readDouble(),
                                    buf.readDouble(),
                                    buf.readDouble()
                            )
                    )
            );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}