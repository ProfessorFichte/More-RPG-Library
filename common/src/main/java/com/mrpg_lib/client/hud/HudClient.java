package com.mrpg_lib.client.hud;

import com.mrpg_lib.MRPGCMod;
import com.mrpg_lib.api.client.hud.HudKind;
import com.mrpg_lib.api.client.hud.HudSource;
import com.mrpg_lib.api.client.hud.RpgHud;
import com.mrpg_lib.api.hud.Badge;
import com.mrpg_lib.api.hud.HudText;
import com.mrpg_lib.config.HudClientConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;
import net.tiny_config.ConfigManager;

import java.util.Arrays;

public final class HudClient {
    public static final ConfigManager<HudClientConfig> config = new ConfigManager<>("hud_client", new HudClientConfig())
            .builder()
            .setDirectory(MRPGCMod.MOD_ID)
            .sanitize(true)
            .build();

    private HudClient() {
    }

    public static void init() {
        config.refresh();
        HudClientConfig value = config.value;
        value.max_badges = Math.max(1, Math.min(10, value.max_badges));
        value.badge_duration_ticks = Math.max(0, value.badge_duration_ticks);
        value.fade_ticks = Math.max(1, value.fade_ticks);
        value.badge_scale = Math.max(0.25F, Math.min(4F, value.badge_scale));
        value.text_scale = Math.max(0.25F, Math.min(4F, value.text_scale));
        if (value.disabled_badge_sources == null) value.disabled_badge_sources = new String[]{};
        if (value.disabled_text_sources == null) value.disabled_text_sources = new String[]{};
        config.save();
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

    public static void clear() {
        BadgeHud.clear();
        TextHud.clear();
    }

    public static void clear(Identifier source) {
        BadgeHud.clear(source);
        TextHud.clear(source);
    }

    public static boolean isAllowed(Identifier source, HudKind kind) {
        HudClientConfig value = config.value;
        boolean enabled = kind == HudKind.BADGE ? value.badges_enabled : value.hud_text_enabled;
        if (!enabled) return false;
        String[] disabled = kind == HudKind.BADGE ? value.disabled_badge_sources : value.disabled_text_sources;
        if (Arrays.asList(disabled).contains(source.toString())) return false;
        HudSource registered = RpgHud.source(source);
        if (registered == null) return true;
        return kind == HudKind.BADGE ? registered.badgesWhen().getAsBoolean() : registered.textWhen().getAsBoolean();
    }

    public static void render(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.options.hudHidden || client.player == null || client.currentScreen instanceof HudLayoutScreen) return;
        if (!client.getDebugHud().shouldShowDebugHud()) {
            BadgeHud.render(context, client.textRenderer);
        }
        TextHud.render(context, client.textRenderer);
    }
}
