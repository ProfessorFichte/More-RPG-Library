package com.mrpg_lib.client.hud;

import com.mrpg_lib.api.client.hud.GlyphTransform;
import com.mrpg_lib.api.client.hud.TextAnimation;
import com.mrpg_lib.api.hud.HudText;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Style;
import net.minecraft.text.TextColor;

import java.util.ArrayList;
import java.util.List;

/** Draws text letter by letter so animations can move each one. */
final class GlyphText {
    static final int LINE_HEIGHT = 10;

    private record Glyph(int codePoint, Style style, int line, int x, int width) {
    }

    private final List<Glyph> glyphs = new ArrayList<>();
    private final int[] lineWidths;
    private final int width;
    private final GlyphTransform transform = new GlyphTransform();

    GlyphText(TextRenderer font, List<OrderedText> lines) {
        lineWidths = new int[lines.size()];
        int max = 0;
        for (int line = 0; line < lines.size(); line++) {
            int lineIndex = line;
            int[] cursor = {0};
            lines.get(line).accept((index, style, codePoint) -> {
                int w = font.getWidth(OrderedText.styled(codePoint, style));
                glyphs.add(new Glyph(codePoint, style, lineIndex, cursor[0], w));
                cursor[0] += w;
                return true;
            });
            lineWidths[line] = cursor[0];
            max = Math.max(max, cursor[0]);
        }
        width = max;
    }

    int width() {
        return width;
    }

    int height() {
        return lineWidths.length * LINE_HEIGHT;
    }

    void draw(DrawContext context, TextRenderer font, int x, int y, HudText.Align align, TextAnimation animation,
              float progress, int color, int endColor, float alpha, boolean shadow, boolean outline, int outlineColor) {
        int count = glyphs.size();
        for (int i = 0; i < count; i++) {
            Glyph glyph = glyphs.get(i);
            transform.reset();
            animation.apply(i, count, progress, transform);
            float a = alpha * transform.alpha;
            int alphaByte = Math.round(Math.max(0f, Math.min(1f, a)) * 255f);
            // TextRenderer treats an almost transparent color as opaque, so skip those
            if (alphaByte < 8 || glyph.codePoint() == ' ') continue;

            int rgb = colorOf(glyph, i, count, color, endColor);
            int lineOffset = switch (align) {
                case LEFT -> 0;
                case CENTER -> (width - lineWidths[glyph.line()]) / 2;
                case RIGHT -> width - lineWidths[glyph.line()];
            };
            float gx = x + lineOffset + glyph.x() + transform.dx;
            float gy = y + glyph.line() * LINE_HEIGHT + transform.dy;
            OrderedText single = OrderedText.styled(glyph.codePoint(), glyph.style().withColor((TextColor) null));

            var matrices = context.getMatrices();
            matrices.push();
            matrices.translate(gx + glyph.width() / 2f, gy + 4.5f, 0f);
            matrices.scale(transform.scale, transform.scale, 1f);
            matrices.translate(-glyph.width() / 2f, -4.5f, 0f);
            if (outline) {
                int outlineArgb = alphaByte << 24 | outlineColor;
                context.drawText(font, single, -1, 0, outlineArgb, false);
                context.drawText(font, single, 1, 0, outlineArgb, false);
                context.drawText(font, single, 0, -1, outlineArgb, false);
                context.drawText(font, single, 0, 1, outlineArgb, false);
            }
            context.drawText(font, single, 0, 0, alphaByte << 24 | rgb, shadow && !outline);
            matrices.pop();
        }
    }

    private static int colorOf(Glyph glyph, int index, int count, int color, int endColor) {
        TextColor own = glyph.style().getColor();
        if (own != null) return own.getRgb() & 0xFFFFFF;
        if (endColor == HudText.NO_COLOR || count <= 1) return color;
        float t = index / (float) (count - 1);
        int r = lerp((color >> 16) & 0xFF, (endColor >> 16) & 0xFF, t);
        int g = lerp((color >> 8) & 0xFF, (endColor >> 8) & 0xFF, t);
        int b = lerp(color & 0xFF, endColor & 0xFF, t);
        return r << 16 | g << 8 | b;
    }

    private static int lerp(int from, int to, float t) {
        return Math.round(from + (to - from) * t);
    }
}
