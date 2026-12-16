package com.mrpg_lib.hud;

import com.mrpg_lib.MRPGCMod;
import com.mrpg_lib.api.hud.HudText;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record HudTextPayload(HudText text) implements CustomPayload {
    public static final CustomPayload.Id<HudTextPayload> ID = new CustomPayload.Id<>(Identifier.of(MRPGCMod.MOD_ID, "hud_text"));
    public static final PacketCodec<RegistryByteBuf, HudTextPayload> CODEC =
            PacketCodec.of((payload, buf) -> payload.text().write(buf), buf -> new HudTextPayload(HudText.read(buf)));

    @Override
    public CustomPayload.Id<? extends CustomPayload> getId() {
        return ID;
    }
}
