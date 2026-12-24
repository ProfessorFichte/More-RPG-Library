package com.mrpg_lib.hud;

import com.mrpg_lib.MRPGCMod;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record TrackerClearPayload(Identifier source, String key) implements CustomPayload {
    public static final CustomPayload.Id<TrackerClearPayload> ID = new CustomPayload.Id<>(Identifier.of(MRPGCMod.MOD_ID, "hud_tracker_clear"));
    public static final PacketCodec<RegistryByteBuf, TrackerClearPayload> CODEC = PacketCodec.of(
            (payload, buf) -> {
                buf.writeIdentifier(payload.source());
                buf.writeString(payload.key());
            },
            buf -> new TrackerClearPayload(buf.readIdentifier(), buf.readString()));

    @Override
    public CustomPayload.Id<? extends CustomPayload> getId() {
        return ID;
    }
}
