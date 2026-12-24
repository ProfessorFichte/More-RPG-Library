package com.mrpg_lib.hud;

import com.mrpg_lib.MRPGCMod;
import com.mrpg_lib.api.hud.Tracker;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record TrackerPayload(Tracker tracker) implements CustomPayload {
    public static final CustomPayload.Id<TrackerPayload> ID = new CustomPayload.Id<>(Identifier.of(MRPGCMod.MOD_ID, "hud_tracker"));
    public static final PacketCodec<RegistryByteBuf, TrackerPayload> CODEC =
            PacketCodec.of((payload, buf) -> payload.tracker().write(buf), buf -> new TrackerPayload(Tracker.read(buf)));

    @Override
    public CustomPayload.Id<? extends CustomPayload> getId() {
        return ID;
    }
}
