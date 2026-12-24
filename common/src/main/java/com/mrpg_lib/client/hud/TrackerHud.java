package com.mrpg_lib.client.hud;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mrpg_lib.MRPGCMod;
import com.mrpg_lib.api.client.hud.HudSource;
import com.mrpg_lib.api.client.hud.RpgHud;
import com.mrpg_lib.api.client.hud.TrackerRenderer;
import com.mrpg_lib.api.hud.BadgeIcon;
import com.mrpg_lib.api.hud.HudAnchor;
import com.mrpg_lib.api.hud.Tracker;
import com.mrpg_lib.api.hud.TrackerLine;
import com.mrpg_lib.config.HudClientConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

final class TrackerHud {
    private static final int MIN_WIDTH = 60;
    private static final int PADDING = 6;
    private static final int STRIPE_X = 3;
    private static final int SPACING = 3;
    private static final int TITLE_HEIGHT = 11;
    private static final int SUBTITLE_HEIGHT = 10;
    private static final int ICON_LINE = 18;
    private static final int PLAIN_LINE = 10;
    private static final int ICON_TEXT_X = PADDING + 16 + 3;
    private static final int VALUE_GAP = 6;
    private static final int DONE_COLOR = 0xA8FF9C;
    private static final String CHECK = "✔";

    private record Entry(Tracker tracker, long order) {
    }

    private static final Map<String, Entry> ENTRIES = new LinkedHashMap<>();
    private static long counter;

    private TrackerHud() {
    }

    private static String slot(Identifier source, String key) {
        return source + "|" + key;
    }

    static void show(Tracker tracker) {
        String slot = slot(tracker.source(), tracker.key());
        Entry old = ENTRIES.get(slot);
        ENTRIES.put(slot, new Entry(tracker, old != null ? old.order() : counter++));
    }

    static void clear() {
        ENTRIES.clear();
    }

    static void clear(Identifier source) {
        ENTRIES.values().removeIf(entry -> entry.tracker().source().equals(source));
    }

    static void clear(Identifier source, String key) {
        ENTRIES.remove(slot(source, key));
    }

    static void render(DrawContext context, TextRenderer font) {
        if (ENTRIES.isEmpty() || !HudClient.config.value.tracker_enabled) return;
        draw(context, font, layout(font, shown()));
    }

    static void renderSample(DrawContext context, TextRenderer font) {
        draw(context, font, layout(font, sample()));
    }

    static HudBounds sampleBounds(TextRenderer font) {
        return layout(font, sample()).bounds();
    }

    private static List<Tracker> sample() {
        if (!ENTRIES.isEmpty()) return shown();
        String key = "hud." + MRPGCMod.MOD_ID + ".test.tracker";
        return List.of(Tracker.builder(Identifier.of(MRPGCMod.MOD_ID, "sample"), "sample")
                .title(Text.translatable(key))
                .subtitle(Text.translatable(key + ".subtitle"))
                .color(0x55AAFF)
                .line(TrackerLine.counted(BadgeIcon.item(new ItemStack(Items.IRON_SWORD)), Text.translatable(key + ".kill"), 2, 10))
                .line(TrackerLine.counted(BadgeIcon.item(new ItemStack(Items.DIAMOND)), Text.translatable(key + ".collect"), 1, 3))
                .build());
    }

    private static List<Tracker> shown() {
        return ENTRIES.values().stream()
                .sorted(Comparator.comparingInt((Entry e) -> -e.tracker().priority()).thenComparingLong(Entry::order))
                .limit(HudClient.config.value.tracker_max)
                .map(Entry::tracker)
                .toList();
    }

    private record Layout(List<Tracker> trackers, List<Integer> widths, List<Integer> heights, int maxWidth, HudBounds bounds) {
    }

    private static HudAnchor anchor(HudClientConfig config) {
        return HudAnchor.parse(config.tracker_anchor, HudAnchor.TOP_RIGHT);
    }

    private static Layout layout(TextRenderer font, List<Tracker> trackers) {
        HudClientConfig config = HudClient.config.value;
        int maxWidth = 0;
        int totalHeight = (trackers.size() - 1) * SPACING;
        List<Integer> widths = new ArrayList<>();
        List<Integer> heights = new ArrayList<>();
        for (Tracker tracker : trackers) {
            TrackerRenderer renderer = rendererFor(tracker);
            int width = renderer != null ? renderer.width(tracker, font)
                    : Math.min(config.tracker_width, widthOf(font, tracker, config.tracker_max_lines));
            int height = renderer != null ? renderer.height(tracker, config.tracker_max_lines)
                    : heightOf(tracker, config.tracker_max_lines);
            widths.add(width);
            heights.add(height);
            maxWidth = Math.max(maxWidth, width);
            totalHeight += height;
        }

        MinecraftClient client = MinecraftClient.getInstance();
        HudAnchor anchor = anchor(config);
        int boxWidth = Math.round(maxWidth * config.tracker_scale);
        int boxHeight = Math.round(totalHeight * config.tracker_scale);
        HudBounds bounds = new HudBounds(anchor.x(client.getWindow().getScaledWidth(), boxWidth, config.tracker_offset_x),
                anchor.y(client.getWindow().getScaledHeight(), boxHeight, config.tracker_offset_y), boxWidth, boxHeight);
        return new Layout(trackers, widths, heights, maxWidth, bounds);
    }

    private static void draw(DrawContext context, TextRenderer font, Layout layout) {
        HudClientConfig config = HudClient.config.value;
        HudAnchor anchor = anchor(config);
        List<Tracker> trackers = layout.trackers();
        var matrices = context.getMatrices();
        matrices.push();
        matrices.translate(layout.bounds().x(), layout.bounds().y(), 0);
        matrices.scale(config.tracker_scale, config.tracker_scale, 1f);
        RenderSystem.enableBlend();
        int y = 0;
        for (int n = 0; n < trackers.size(); n++) {
            int i = anchor.bottom() ? trackers.size() - 1 - n : n;
            int width = layout.widths().get(i);
            int height = layout.heights().get(i);
            int x = anchor.left() ? 0 : anchor.right() ? layout.maxWidth() - width : (layout.maxWidth() - width) / 2;
            Tracker tracker = trackers.get(i);
            TrackerRenderer renderer = rendererFor(tracker);
            if (renderer != null) {
                renderer.render(context, font, tracker, x, y, config.tracker_max_lines);
            } else {
                drawPanel(context, font, tracker, x, y, width, height, config);
            }
            y += height + SPACING;
        }
        RenderSystem.disableBlend();
        matrices.pop();
    }

    private static @Nullable TrackerRenderer rendererFor(Tracker tracker) {
        HudSource source = RpgHud.source(tracker.source());
        return source == null ? null : source.trackerRenderer();
    }

    private static int shownLines(Tracker tracker, int maxLines) {
        return Math.min(tracker.lines().size(), maxLines);
    }

    private static int lineHeight(TrackerLine line) {
        return line.icon().isNone() ? PLAIN_LINE : ICON_LINE;
    }

    private static int headerHeight(Tracker tracker) {
        return PADDING + TITLE_HEIGHT + (tracker.subtitle() != null ? SUBTITLE_HEIGHT : 0) + 1;
    }

    private static int heightOf(Tracker tracker, int maxLines) {
        int height = headerHeight(tracker) + PADDING;
        int shown = shownLines(tracker, maxLines);
        for (int i = 0; i < shown; i++) {
            height += lineHeight(tracker.lines().get(i));
        }
        if (tracker.lines().size() > shown) height += PLAIN_LINE;
        return height;
    }

    private static @Nullable String valueText(TrackerLine line) {
        String value = null;
        if (line.max() > 0) {
            value = line.current() + "/" + line.max();
        } else if (line.value() != null) {
            value = line.value().getString();
        }
        if (line.done()) {
            value = value == null ? CHECK : value + " " + CHECK;
        }
        return value;
    }

    private static int textX(TrackerLine line) {
        return line.icon().isNone() ? PADDING + 2 : ICON_TEXT_X;
    }

    private static int widthOf(TextRenderer font, Tracker tracker, int maxLines) {
        int width = PADDING * 2 + 2 + font.getWidth(tracker.title());
        if (tracker.subtitle() != null) {
            width = Math.max(width, PADDING * 2 + 2 + font.getWidth(tracker.subtitle()));
        }
        int shown = shownLines(tracker, maxLines);
        for (int i = 0; i < shown; i++) {
            TrackerLine line = tracker.lines().get(i);
            String value = valueText(line);
            int lineWidth = textX(line) + font.getWidth(line.text()) + PADDING;
            if (value != null) lineWidth += VALUE_GAP + font.getWidth(value);
            width = Math.max(width, lineWidth);
        }
        return Math.max(MIN_WIDTH, width);
    }

    private static void drawPanel(DrawContext context, TextRenderer font, Tracker tracker, int x, int y, int width,
                                  int height, HudClientConfig config) {
        context.drawGuiTexture(spriteFor(tracker), x, y, width, height);
        context.fill(x + STRIPE_X, y + STRIPE_X, x + STRIPE_X + 2, y + height - STRIPE_X, 0xFF000000 | tracker.color());

        int textX = x + PADDING + 2;
        BadgeHud.drawClipped(context, font, tracker.title(), textX, y + PADDING, width - PADDING * 2 - 2, 0xFFFFFFFF);
        int lineY = y + PADDING + TITLE_HEIGHT + 1;
        if (tracker.subtitle() != null) {
            BadgeHud.drawClipped(context, font, tracker.subtitle(), textX, lineY - 2, width - PADDING * 2 - 2, 0xFFE8ECEB);
            lineY += SUBTITLE_HEIGHT;
        }
        int shown = shownLines(tracker, config.tracker_max_lines);
        for (int i = 0; i < shown; i++) {
            TrackerLine line = tracker.lines().get(i);
            int rowHeight = lineHeight(line);
            int textY = lineY + (rowHeight - 8) / 2;
            if (!line.icon().isNone()) {
                BadgeHud.drawIcon(context, line.icon(), x + PADDING, lineY + 1, line.done() ? 150 : 255);
            }
            int color = 0xFF000000 | (line.done() ? DONE_COLOR : 0xFFFFFF);
            String value = valueText(line);
            int valueWidth = value == null ? 0 : font.getWidth(value) + VALUE_GAP;
            int lineTextX = x + textX(line);
            BadgeHud.drawClipped(context, font, line.text(), lineTextX, textY, width - textX(line) - PADDING - valueWidth, color);
            if (value != null) {
                context.drawText(font, value, x + width - PADDING - font.getWidth(value), textY, color, true);
            }
            lineY += rowHeight;
        }
        if (tracker.lines().size() > shown) {
            context.drawText(font, "+" + (tracker.lines().size() - shown), textX, lineY + 1, 0xFFE8ECEB, true);
        }
    }

    private static Identifier spriteFor(Tracker tracker) {
        if (tracker.texture() != null && BadgeHud.hasSprite(tracker.texture())) return tracker.texture();
        return BadgeHud.spriteFor(tracker.source(), "hud/tracker");
    }
}
