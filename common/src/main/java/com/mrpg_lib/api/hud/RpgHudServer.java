package com.mrpg_lib.api.hud;

import com.mrpg_lib.hud.BadgePayload;
import com.mrpg_lib.hud.HudTextPayload;
import com.mrpg_lib.network.MRPGCNetworking;
import net.minecraft.entity.Entity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;

/** Sends HUD texts and badges from the server. The player needs More RPG Library on the client. */
public final class RpgHudServer {
    private RpgHudServer() {
    }

    public static void sendText(ServerPlayerEntity player, HudText text) {
        MRPGCNetworking.sendToPlayer(player, new HudTextPayload(text));
    }

    public static void sendBadge(ServerPlayerEntity player, Badge badge) {
        MRPGCNetworking.sendToPlayer(player, new BadgePayload(badge));
    }

    /** Shows the text to every player within radius blocks of the entity, in the same world. */
    public static void sendTextAround(Entity center, double radius, HudText text) {
        if (!(center.getWorld() instanceof ServerWorld world)) return;
        double max = radius * radius;
        var payload = new HudTextPayload(text);
        for (ServerPlayerEntity player : world.getPlayers()) {
            if (player.squaredDistanceTo(center) <= max) {
                MRPGCNetworking.sendToPlayer(player, payload);
            }
        }
    }
}
