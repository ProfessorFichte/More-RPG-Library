package com.mrpg_lib.api.client.hub;

import com.mrpg_lib.client.hub.HubClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Shared menu hub for RPG mods. One key opens it, every registered mod gets a tile.
 * Register from your client init, it's safe to call from any thread.
 */
public final class RpgHub {
    private static final List<HubEntry> ENTRIES = new CopyOnWriteArrayList<>();

    private RpgHub() {
    }

    /** Adds a tile. Registering the same id again replaces the old one. */
    public static void register(HubEntry entry) {
        synchronized (ENTRIES) {
            ENTRIES.removeIf(existing -> existing.id().equals(entry.id()));
            ENTRIES.add(entry);
        }
    }

    public static List<HubEntry> entries() {
        return List.copyOf(ENTRIES);
    }

    public static @Nullable HubEntry get(Identifier id) {
        for (HubEntry entry : ENTRIES) {
            if (entry.id().equals(id)) return entry;
        }
        return null;
    }

    /** Opens the hub screen, same as pressing the hub key. */
    public static void open() {
        HubClient.openHub();
    }

    /** True while the player is in the hub or in a window opened from it. */
    public static boolean isSessionActive() {
        return HubClient.isSessionActive();
    }

    /** The hub screen if it's the current screen, used as parent for async windows. */
    public static @Nullable Screen currentHubScreen() {
        return HubClient.currentHubScreen();
    }
}
