package com.mrpg_lib.api.client.hud;

import com.mrpg_lib.api.hud.Badge;
import com.mrpg_lib.api.hud.HudText;
import com.mrpg_lib.client.hud.HudClient;
import com.mrpg_lib.client.hud.HudLayoutScreen;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Client side of the shared HUD: animated texts and the badge stack.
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

    /** Removes every text and badge of one source, for example when your feature gets turned off. */
    public static void clear(Identifier source) {
        onClientThread(() -> HudClient.clear(source));
    }

    /** The screen where the player drags the badges and the text area around. */
    public static Screen createLayoutScreen(@Nullable Screen parent) {
        return new HudLayoutScreen(parent);
    }

    public static void openLayoutScreen(@Nullable Screen parent) {
        onClientThread(() -> MinecraftClient.getInstance().setScreen(createLayoutScreen(parent)));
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
