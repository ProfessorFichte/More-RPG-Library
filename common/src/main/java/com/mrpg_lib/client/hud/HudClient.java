package com.mrpg_lib.client.hud;

import com.mrpg_lib.MRPGCMod;
import com.mrpg_lib.api.client.hud.HudKind;
import com.mrpg_lib.api.client.hud.HudSource;
import com.mrpg_lib.api.client.hud.RpgHud;
import com.mrpg_lib.api.hud.Badge;
import com.mrpg_lib.api.hud.BadgeIcon;
import com.mrpg_lib.api.hud.HudText;
import com.mrpg_lib.api.hud.Tracker;
import com.mrpg_lib.config.HudClientConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.util.Identifier;
import net.tiny_config.ConfigManager;

import java.util.Arrays;

public final class HudClient {
    public static final ConfigManager<HudClientConfig> config = new ConfigManager<>("hud_client", new HudClientConfig())
            .builder()
            .setDirectory(MRPGCMod.MOD_ID)
            .sanitize(true)
            .build();

    static final float MIN_SCALE = 0.25F;
    static final float MAX_SCALE = 4F;

    private HudClient() {
    }

    public static void init() {
        config.refresh();
        sanitize();
        config.save();
    }

    static void sanitize() {
        HudClientConfig value = config.value;
        value.max_badges = Math.max(1, Math.min(10, value.max_badges));
        value.badge_duration_ticks = Math.max(0, value.badge_duration_ticks);
        value.fade_ticks = Math.max(1, value.fade_ticks);
        value.badge_scale = Math.max(MIN_SCALE, Math.min(MAX_SCALE, value.badge_scale));
        value.text_scale = Math.max(MIN_SCALE, Math.min(MAX_SCALE, value.text_scale));
        value.tracker_scale = Math.max(MIN_SCALE, Math.min(MAX_SCALE, value.tracker_scale));
        value.tracker_width = Math.max(80, Math.min(300, value.tracker_width));
        value.tracker_max_lines = Math.max(1, Math.min(12, value.tracker_max_lines));
        value.tracker_max = Math.max(1, Math.min(4, value.tracker_max));
        if (value.disabled_tracker_sources == null) value.disabled_tracker_sources = new String[]{};
        if (value.disabled_badge_sources == null) value.disabled_badge_sources = new String[]{};
        if (value.disabled_text_sources == null) value.disabled_text_sources = new String[]{};
    }

    public static void showText(HudText text) {
        if (isAllowed(text.source(), HudKind.TEXT)) {
            TextHud.show(text);
        }
    }

    public static void pushBadge(Badge badge) {
        if (isAllowed(badge.source(), HudKind.BADGE)) {
            BadgeHud.push(badge);
        }
    }

    public static void showTracker(Tracker tracker) {
        if (isAllowed(tracker.source(), HudKind.TRACKER)) {
            TrackerHud.show(tracker);
        }
    }

    public static void clearTracker(Identifier source, String key) {
        TrackerHud.clear(source, key);
    }

    public static void clear() {
        TrackerHud.clear();
        BadgeHud.clear();
        TextHud.clear();
    }

    public static void clear(Identifier source) {
        BadgeHud.clear(source);
        TrackerHud.clear(source);
        TextHud.clear(source);
    }

    public static void drawIcon(DrawContext context, BadgeIcon icon, int x, int y) {
        BadgeHud.drawIcon(context, icon, x, y, 255);
    }

    public static boolean isAllowed(Identifier source, HudKind kind) {
        HudClientConfig value = config.value;
        boolean enabled = switch (kind) {
            case BADGE -> value.badges_enabled;
            case TEXT -> value.hud_text_enabled;
            case TRACKER -> value.tracker_enabled;
        };
        if (!enabled) return false;
        String[] disabled = switch (kind) {
            case BADGE -> value.disabled_badge_sources;
            case TEXT -> value.disabled_text_sources;
            case TRACKER -> value.disabled_tracker_sources;
        };
        if (Arrays.asList(disabled).contains(source.toString())) return false;
        HudSource registered = RpgHud.source(source);
        if (registered == null) return true;
        return switch (kind) {
            case BADGE -> registered.badgesWhen().getAsBoolean();
            case TEXT -> registered.textWhen().getAsBoolean();
            case TRACKER -> registered.trackerWhen().getAsBoolean();
        };
    }

    public static void render(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.options.hudHidden || client.player == null || client.currentScreen instanceof HudLayoutScreen) return;
        if (!client.getDebugHud().shouldShowDebugHud()) {
            BadgeHud.render(context, client.textRenderer);
            boolean chatOpen = client.currentScreen instanceof ChatScreen;
            if (!(chatOpen && config.value.tracker_hide_in_chat)) {
                TrackerHud.render(context, client.textRenderer);
            }
        }
        TextHud.render(context, client.textRenderer);
    }
}
