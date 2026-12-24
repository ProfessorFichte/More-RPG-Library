package com.mrpg_lib.api.client.hud;

import com.mrpg_lib.api.hud.Badge;
import com.mrpg_lib.api.hud.BadgeIcon;
import com.mrpg_lib.api.hud.HudText;
import com.mrpg_lib.api.hud.Tracker;
import com.mrpg_lib.client.hud.HudClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Client side of the shared HUD: animated texts, the badge stack and tracker panels.
 * Everything here can be called from any thread, work is moved to the client thread.
 */
public final class RpgHud {
    private static final Map<Identifier, HudSource> SOURCES = new ConcurrentHashMap<>();

    private RpgHud() {
    }

    /** Register from your client init. Same id again replaces the old one. */
    public static void registerSource(HudSource source) {
        SOURCES.put(source.id(), source);
    }

    public static @Nullable HudSource source(Identifier id) {
        return SOURCES.get(id);
    }

    public static List<HudSource> sources() {
        return List.copyOf(SOURCES.values());
    }

    public static void showText(HudText text) {
        onClientThread(() -> HudClient.showText(text));
    }

    public static void pushBadge(Badge badge) {
        onClientThread(() -> HudClient.pushBadge(badge));
    }

    /** Shows a tracker panel, or replaces the one with the same source and key. */
    public static void showTracker(Tracker tracker) {
        onClientThread(() -> HudClient.showTracker(tracker));
    }

    /** Removes one tracker panel. */
    public static void clearTracker(Identifier source, String key) {
        onClientThread(() -> HudClient.clearTracker(source, key));
    }

    /** Removes every text, badge and tracker panel of one source, for example when your feature gets turned off. */
    public static void clear(Identifier source) {
        onClientThread(() -> HudClient.clear(source));
    }

    /** Draws a 16x16 icon, for your own {@link TrackerRenderer}. */
    public static void drawIcon(DrawContext context, BadgeIcon icon, int x, int y) {
        HudClient.drawIcon(context, icon, x, y);
    }

    /** True if the library config, the player's source list and your own switch all allow it. */
    public static boolean isAllowed(Identifier source, HudKind kind) {
        return HudClient.isAllowed(source, kind);
    }

    private static void onClientThread(Runnable task) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.isOnThread()) {
            task.run();
        } else {
            client.execute(task);
        }
    }
}
