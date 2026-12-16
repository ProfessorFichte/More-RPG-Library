package com.mrpg_lib.api.client.hub;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import org.jetbrains.annotations.Nullable;

/**
 * Opens a hub entry. Use this instead of a plain screen factory
 * when the window only appears later, e.g. after a server reply.
 * The parent is the hub screen, or null if the player should land back in the game.
 */
@FunctionalInterface
public interface HubOpener {
    void open(MinecraftClient client, @Nullable Screen parent);
}
