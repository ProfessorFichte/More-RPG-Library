package com.mrpg_lib.client.hud;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mrpg_lib.MRPGCMod;
import com.mrpg_lib.api.client.hud.TextAnimations;
import com.mrpg_lib.api.hud.Badge;
import com.mrpg_lib.api.hud.BadgeIcon;
import com.mrpg_lib.api.hud.HudAnchor;
import com.mrpg_lib.api.hud.HudPresets;
import com.mrpg_lib.api.hud.HudText;
import com.mrpg_lib.config.HudClientConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.texture.MissingSprite;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;
import net.minecraft.util.math.MathHelper;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

final class BadgeHud {
    static final int MIN_WIDTH = 78;
    static final int ROW_HEIGHT = 24;
    static final int EXTRA_LINE = 10;
    private static final int SPACING = 2;
    private static final int PADDING = 6;
    private static final int ICON_INSET = 4;
    private static final int ICON_TEXT_X = ICON_INSET + 16 + 4;
    private static final int PLAIN_TEXT_X = 6;
    private static final int FRAME = 3;
    private static final int VALUE_GAP = 6;
    private static final int MAX_TITLE_WIDTH = 120;
    private static final int MAX_LINE_WIDTH = 160;
    private static final int BAR_Y = 15;
    private static final int BAR_HEIGHT = 5;
    private static final long LEVEL_UP_MS = 2500;
    private static final long LEVEL_UP_ANIMATION_MS = 1200;
    private static final int LEVEL_UP_COLOR = 0xFFE060;
    private static final Text LEVEL_UP = Text.translatable("hud." + MRPGCMod.MOD_ID + ".badge.level_up");

    private static final class Entry {
        Badge badge;
        long shownAt;
        long levelUpAt;
        @Nullable GlyphText levelUpText;

        Entry(Badge badge, long now) {
            this.badge = badge;
            this.shownAt = now;
            this.levelUpAt = badge.levelUp() ? now : -1;
        }

        boolean showsLevelUp(long now) {
            return levelUpAt >= 0 && now - levelUpAt < LEVEL_UP_MS;
        }
    }

    private static final List<Entry> ENTRIES = new ArrayList<>();

    private BadgeHud() {
    }

    static void push(Badge badge) {
        long now = Util.getMeasuringTimeMs();
        Entry entry = null;
        for (int i = 0; i < ENTRIES.size(); i++) {
            if (ENTRIES.get(i).badge.sameSlot(badge)) {
                entry = ENTRIES.remove(i);
                break;
            }
        }
        if (entry == null) {
            entry = new Entry(badge, now);
        } else {
            entry.badge = badge;
            entry.shownAt = now;
            if (badge.levelUp()) {
                entry.levelUpAt = now;
            }
        }
        ENTRIES.add(0, entry);
        int limit = Math.max(1, HudClient.config.value.max_badges);
        while (ENTRIES.size() > limit) {
            ENTRIES.remove(lowestPriority());
        }
    }

    private static int lowestPriority() {
        int index = ENTRIES.size() - 1;
        for (int i = ENTRIES.size() - 1; i >= 0; i--) {
            if (ENTRIES.get(i).badge.priority() < ENTRIES.get(index).badge.priority()) {
                index = i;
            }
        }
        return index;
    }

    static void clear() {
        ENTRIES.clear();
    }

    static void clear(Identifier source) {
        ENTRIES.removeIf(entry -> entry.badge.source().equals(source));
    }

    static void render(DrawContext context, TextRenderer font) {
        if (ENTRIES.isEmpty()) return;
        HudClientConfig config = HudClient.config.value;
        long now = Util.getMeasuringTimeMs();
        long fade = Math.max(1, config.fade_ticks) * 50L;
        ENTRIES.removeIf(entry -> now - entry.shownAt > visibleMs(entry, config) + fade);
        if (ENTRIES.isEmpty()) return;

        List<Entry> shown = new ArrayList<>(ENTRIES);
        List<Float> alphas = new ArrayList<>();
        for (Entry entry : shown) {
            long age = now - entry.shownAt;
            long visible = visibleMs(entry, config);
            alphas.add(age <= visible ? 1f : 1f - (age - visible) / (float) fade);
        }
        draw(context, font, config, shown, alphas, now);
    }

    private static long visibleMs(Entry entry, HudClientConfig config) {
        int ticks = entry.badge.durationTicks() > 0 ? entry.badge.durationTicks() : config.badge_duration_ticks;
        return Math.max(0, ticks) * 50L;
    }

    static void renderSamples(DrawContext context, TextRenderer font) {
        List<Entry> samples = samples();
        List<Float> alphas = new ArrayList<>();
        samples.forEach(entry -> alphas.add(1f));
        draw(context, font, HudClient.config.value, samples, alphas, Util.getMeasuringTimeMs());
    }

    static HudBounds sampleBounds(TextRenderer font) {
        return bounds(HudClient.config.value, font, samples(), Util.getMeasuringTimeMs());
    }

    private static List<Entry> samples() {
        int count = Math.max(1, HudClient.config.value.max_badges);
        String[] keys = {"short", "medium", "long"};
        ItemStack[] icons = {new ItemStack(Items.BLAZE_POWDER), new ItemStack(Items.SNOWBALL), new ItemStack(Items.ENCHANTED_BOOK)};
        List<Entry> samples = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            Badge badge = Badge.builder(Identifier.of(MRPGCMod.MOD_ID, "sample"), "sample_" + i)
                    .icon(BadgeIcon.item(icons[i % icons.length]))
                    .title(Text.translatable("hud." + MRPGCMod.MOD_ID + ".badge.sample." + keys[i % keys.length]))
                    .value(Text.translatable("hud." + MRPGCMod.MOD_ID + ".badge.sample.value", 7 + i * 5))
                    .progress((0.25f + 0.3f * i) % 1f)
                    .color(i % 2 == 0 ? 0xFF8020 : 0x80C8F0)
                    .build();
            samples.add(new Entry(badge, 0));
        }
        return samples;
    }

    private static HudAnchor anchor(HudClientConfig config) {
        return HudAnchor.parse(config.badge_anchor, HudAnchor.TOP_LEFT);
    }

    private static HudBounds bounds(HudClientConfig config, TextRenderer font, List<Entry> entries, long now) {
        MinecraftClient client = MinecraftClient.getInstance();
        float scale = config.badge_scale;
        int maxWidth = MIN_WIDTH;
        int height = 0;
        for (Entry entry : entries) {
            maxWidth = Math.max(maxWidth, widthOf(font, entry.badge));
            height += heightOf(entry, now);
        }
        height += Math.max(0, entries.size() - 1) * SPACING;
        int width = Math.round(maxWidth * scale);
        int scaledHeight = Math.round(height * scale);
        HudAnchor anchor = anchor(config);
        int screenWidth = client.getWindow().getScaledWidth();
        int screenHeight = client.getWindow().getScaledHeight();
        return new HudBounds(anchor.x(screenWidth, width, config.badge_offset_x),
                anchor.y(screenHeight, scaledHeight, config.badge_offset_y), width, scaledHeight);
    }

    private static int textX(Badge badge) {
        return badge.icon().isNone() ? PLAIN_TEXT_X : ICON_TEXT_X;
    }

    private static int widthOf(TextRenderer font, Badge badge) {
        int width = textX(badge) + Math.min(font.getWidth(badge.title()), MAX_TITLE_WIDTH) + PADDING;
        if (badge.value() != null) {
            width += VALUE_GAP + font.getWidth(badge.value());
        }
        if (badge.effectLine() != null) {
            width = Math.max(width, textX(badge) + Math.min(font.getWidth(badge.effectLine()), MAX_LINE_WIDTH) + PADDING);
        }
        return Math.max(MIN_WIDTH, width);
    }

    private static int heightOf(Entry entry, long now) {
        int height = ROW_HEIGHT;
        if (entry.badge.effectLine() != null) height += EXTRA_LINE;
        if (entry.showsLevelUp(now)) height += EXTRA_LINE;
        return height;
    }

    private static void draw(DrawContext context, TextRenderer font, HudClientConfig config, List<Entry> entries,
                             List<Float> alphas, long now) {
        HudBounds bounds = bounds(config, font, entries, now);
        HudAnchor anchor = anchor(config);
        int maxWidth = MIN_WIDTH;
        for (Entry entry : entries) {
            maxWidth = Math.max(maxWidth, widthOf(font, entry.badge));
        }
        var matrices = context.getMatrices();
        matrices.push();
        matrices.translate(bounds.x(), bounds.y(), 0);
        matrices.scale(config.badge_scale, config.badge_scale, 1f);
        RenderSystem.enableBlend();
        int y = 0;
        for (int n = 0; n < entries.size(); n++) {
            // Bottom anchors stack upwards, so the newest badge sits next to the screen edge
            int i = anchor.bottom() ? entries.size() - 1 - n : n;
            Entry entry = entries.get(i);
            int width = widthOf(font, entry.badge);
            int x = anchor.left() ? 0 : anchor.right() ? maxWidth - width : (maxWidth - width) / 2;
            drawBadge(context, font, entry, x, y, width, alphas.get(i), now);
            y += heightOf(entry, now) + SPACING;
        }
        RenderSystem.disableBlend();
        matrices.pop();
    }

    private static void drawBadge(DrawContext context, TextRenderer font, Entry entry, int x, int y, int width,
                                  float alpha, long now) {
        int a = Math.round(MathHelper.clamp(alpha, 0f, 1f) * 255f);
        if (a < 8) return;
        Badge badge = entry.badge;
        boolean levelUp = entry.showsLevelUp(now);
        int height = heightOf(entry, now);
        drawBackground(context, badge, x, y, width, height, a);
        drawIcon(context, badge.icon(), x + ICON_INSET, y + ICON_INSET, a);

        int textX = x + textX(badge);
        int titleY = badge.hasProgress() ? y + 5 : y + 8;
        drawClipped(context, font, badge.title(), textX, titleY, MAX_TITLE_WIDTH, a << 24 | 0xFFFFFF);
        if (badge.value() != null) {
            int valueX = x + width - PADDING - font.getWidth(badge.value());
            context.drawText(font, badge.value(), valueX, titleY, a << 24 | (levelUp ? LEVEL_UP_COLOR : 0xFFFFFF), true);
        }
        if (badge.hasProgress()) {
            int right = x + width - PADDING;
            drawBar(context, badge, textX, y + BAR_Y, right - textX, a / 255f);
        }
        int lineY = y + ROW_HEIGHT - FRAME;
        if (badge.effectLine() != null) {
            drawClipped(context, font, badge.effectLine(), textX, lineY, MAX_LINE_WIDTH, a << 24 | 0xE8ECEB);
            lineY += EXTRA_LINE;
        }
        if (levelUp) {
            if (entry.levelUpText == null) {
                entry.levelUpText = new GlyphText(font, List.of(LEVEL_UP.asOrderedText()));
            }
            float progress = MathHelper.clamp((now - entry.levelUpAt) / (float) LEVEL_UP_ANIMATION_MS, 0f, 1f);
            var animation = HudClient.config.value.animations ? TextAnimations.get(HudPresets.LEVEL_UP) : TextAnimations.get(HudPresets.NONE);
            entry.levelUpText.draw(context, font, textX, lineY - 1, HudText.Align.LEFT, animation, progress,
                    LEVEL_UP_COLOR, HudText.NO_COLOR, a / 255f, true, false, 0);
        }
    }

    static void drawClipped(DrawContext context, TextRenderer font, Text text, int x, int y, int maxWidth, int argb) {
        if (font.getWidth(text) <= maxWidth) {
            context.drawText(font, text, x, y, argb, true);
            return;
        }
        String ellipsis = "...";
        String cut = font.trimToWidth(text.getString(), maxWidth - font.getWidth(ellipsis)) + ellipsis;
        context.drawText(font, cut, x, y, argb, true);
    }

    static void drawEffect(DrawContext context, Identifier effectId, int x, int y, int size, float alpha) {
        var client = MinecraftClient.getInstance();
        var entry = Registries.STATUS_EFFECT.getEntry(effectId).orElse(null);
        if (entry == null) return;
        var sprite = client.getStatusEffectSpriteManager().getSprite(entry);
        context.setShaderColor(1f, 1f, 1f, alpha);
        context.drawSprite(x, y, 0, size, size, sprite);
        context.setShaderColor(1f, 1f, 1f, 1f);
    }

    static void drawIcon(DrawContext context, BadgeIcon icon, int x, int y, int a) {
        switch (icon.type()) {
            case ITEM -> context.drawItem(icon.stack(), x, y);
            case TEXTURE -> {
                context.setShaderColor(1f, 1f, 1f, a / 255f);
                context.drawTexture(icon.id(), x, y, 0f, 0f, 16, 16, 16, 16);
                context.setShaderColor(1f, 1f, 1f, 1f);
            }
            case SPRITE -> {
                context.setShaderColor(1f, 1f, 1f, a / 255f);
                context.drawGuiTexture(icon.id(), x, y, 16, 16);
                context.setShaderColor(1f, 1f, 1f, 1f);
            }
            case EFFECT -> drawEffect(context, icon.id(), x, y, 16, a / 255f);
            default -> {
            }
        }
    }

    private static void drawBackground(DrawContext context, Badge badge, int x, int y, int width, int height, int a) {
        context.setShaderColor(1f, 1f, 1f, a / 255f);
        Identifier own = badge.texture();
        context.drawGuiTexture(own != null && hasSprite(own) ? own : spriteFor(badge.source(), "hud/badge"), x, y, width, height);
        context.setShaderColor(1f, 1f, 1f, 1f);
    }

    private static void drawBar(DrawContext context, Badge badge, int x, int y, int width, float alpha) {
        context.setShaderColor(1f, 1f, 1f, alpha);
        context.drawGuiTexture(spriteFor(badge.source(), "hud/bar"), x, y, width, BAR_HEIGHT);
        int filled = MathHelper.ceil((width - 2) * badge.progress());
        if (filled > 0) {
            int color = badge.color();
            context.setShaderColor((color >> 16 & 0xFF) / 255f, (color >> 8 & 0xFF) / 255f, (color & 0xFF) / 255f, alpha);
            context.drawGuiTexture(spriteFor(badge.source(), "hud/bar_fill"), x + 1, y + 1, filled, BAR_HEIGHT - 2);
        }
        context.setShaderColor(1f, 1f, 1f, 1f);
    }

    static Identifier spriteFor(Identifier source, String path) {
        Identifier own = Identifier.of(source.getNamespace(), path);
        return hasSprite(own) ? own : Identifier.of(MRPGCMod.MOD_ID, path);
    }

    static boolean hasSprite(Identifier id) {
        var sprite = MinecraftClient.getInstance().getGuiAtlasManager().getSprite(id);
        return !sprite.getContents().getId().equals(MissingSprite.getMissingSpriteId());
    }
}
