package com.mrpg_lib.hud;

import com.mrpg_lib.MRPGCMod;
import com.mrpg_lib.api.hud.Badge;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record BadgePayload(Badge badge) implements CustomPayload {
    public static final CustomPayload.Id<BadgePayload> ID = new CustomPayload.Id<>(Identifier.of(MRPGCMod.MOD_ID, "hud_badge"));
    public static final PacketCodec<RegistryByteBuf, BadgePayload> CODEC =
            PacketCodec.of((payload, buf) -> payload.badge().write(buf), buf -> new BadgePayload(Badge.read(buf)));

    @Override
    public CustomPayload.Id<? extends CustomPayload> getId() {
        return ID;
    }
}
