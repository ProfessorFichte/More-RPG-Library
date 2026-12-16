package com.mrpg_lib.client.hud;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mrpg_lib.MRPGCMod;
import com.mrpg_lib.api.client.hud.TextAnimation;
import com.mrpg_lib.api.client.hud.TextAnimations;
import com.mrpg_lib.api.hud.BadgeIcon;
import com.mrpg_lib.api.hud.HudAnchor;
import com.mrpg_lib.api.hud.HudPresets;
import com.mrpg_lib.api.hud.HudText;
import com.mrpg_lib.config.HudClientConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvent;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;
import net.minecraft.util.math.MathHelper;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

final class TextHud {
    private static final int MAX_QUEUE = 8;
    private static final float MAX_SCREEN_WIDTH = 0.8f;
    private static final int ICON_GAP = 4;

    record Bounds(int x, int y, int width, int height) {
        boolean contains(double mouseX, double mouseY) {
            return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
        }
    }

    private static final class Active {
        final HudText text;
        final long startedAt;
        @Nullable GlyphText glyphs;
        int builtForWidth = -1;

        Active(HudText text, long startedAt) {
            this.text = text;
            this.startedAt = startedAt;
        }
    }

    private static final List<HudText> QUEUE = new ArrayList<>();
    private static @Nullable Active current;

    private TextHud() {
    }

    static void show(HudText text) {
        if (current == null || text.priority() > current.text.priority()) {
            start(text);
            return;
        }
        QUEUE.add(text);
        QUEUE.sort(Comparator.comparingInt(HudText::priority).reversed());
        while (QUEUE.size() > MAX_QUEUE) {
            QUEUE.remove(QUEUE.size() - 1);
        }
    }

    private static void start(HudText text) {
        current = new Active(text, Util.getMeasuringTimeMs());
        if (text.sound() != null) {
            MinecraftClient.getInstance().getSoundManager().play(
                    PositionedSoundInstance.master(SoundEvent.of(text.sound()), text.soundPitch(), text.soundVolume()));
        }
    }

    static void clear() {
        QUEUE.clear();
        current = null;
    }

    static void clear(Identifier source) {
        QUEUE.removeIf(text -> text.source().equals(source));
        if (current != null && current.text.source().equals(source)) {
            current = null;
        }
    }

    static void render(DrawContext context, TextRenderer font) {
        long now = Util.getMeasuringTimeMs();
        if (current != null && now - current.startedAt > current.text.totalTicks() * 50L) {
            current = null;
        }
        while (current == null && !QUEUE.isEmpty()) {
            start(QUEUE.remove(0));
        }
        if (current == null) return;
        draw(context, font, current, now - current.startedAt, HudClient.config.value.animations);
    }

    private static Active sample;

    static void renderSample(DrawContext context, TextRenderer font) {
        draw(context, font, sample(), 0, false);
    }

    static Bounds sampleBounds(TextRenderer font) {
        return layout(font, sample()).bounds;
    }

    private static Active sample() {
        if (sample == null) {
            HudText text = HudText.builder(Identifier.of(MRPGCMod.MOD_ID, "sample"),
                            Text.translatable("hud." + MRPGCMod.MOD_ID + ".text.sample"))
                    .gradient(0xA0E8FF, 0xFFFFFF)
                    .timing(0, 1, 0)
                    .build();
            sample = new Active(text, 0);
        }
        return sample;
    }

    private record Layout(Bounds bounds, float scale, int iconSize) {
    }

    private static GlyphText glyphs(TextRenderer font, Active active) {
        int wrap = active.text.wrapWidth();
        if (active.glyphs == null || active.builtForWidth != wrap) {
            List<OrderedText> lines = wrap > 0 ? font.wrapLines(active.text.message(), wrap) : List.of(active.text.message().asOrderedText());
            active.glyphs = new GlyphText(font, lines);
            active.builtForWidth = wrap;
        }
        return active.glyphs;
    }

    private static Layout layout(TextRenderer font, Active active) {
        HudClientConfig config = HudClient.config.value;
        MinecraftClient client = MinecraftClient.getInstance();
        int screenWidth = client.getWindow().getScaledWidth();
        int screenHeight = client.getWindow().getScaledHeight();
        HudText text = active.text;
        GlyphText glyphs = glyphs(font, active);

        float scale = text.scale() * config.text_scale;
        if (glyphs.width() * scale > screenWidth * MAX_SCREEN_WIDTH) {
            scale = screenWidth * MAX_SCREEN_WIDTH / Math.max(1, glyphs.width());
        }
        int iconSize = text.icon().isNone() ? 0 : text.iconSize();
        int width = Math.max(Math.round(glyphs.width() * scale), iconSize);
        int height = Math.round(glyphs.height() * scale) + (iconSize > 0 ? iconSize + ICON_GAP : 0);

        HudAnchor anchor;
        int offsetX;
        int offsetY;
        if (text.anchor() != null) {
            anchor = text.anchor();
            offsetX = text.offsetX();
            offsetY = text.offsetY();
        } else {
            anchor = HudAnchor.parse(config.text_anchor, HudAnchor.CENTER);
            offsetX = config.text_offset_x;
            offsetY = config.text_offset_y;
        }
        Bounds bounds = new Bounds(anchor.x(screenWidth, width, offsetX), anchor.y(screenHeight, height, offsetY), width, height);
        return new Layout(bounds, scale, iconSize);
    }

    private static void draw(DrawContext context, TextRenderer font, Active active, long ageMs, boolean animate) {
        HudText text = active.text;
        Layout layout = layout(font, active);
        long enterMs = text.enterTicks() * 50L;
        long holdMs = text.holdTicks() * 50L;
        long exitMs = text.exitTicks() * 50L;

        TextAnimation animation;
        float progress;
        float iconAlpha;
        if (ageMs < enterMs) {
            progress = ageMs / (float) enterMs;
            animation = animate ? TextAnimations.get(text.enter()) : TextAnimations.get(HudPresets.NONE);
            iconAlpha = progress;
        } else if (ageMs < enterMs + holdMs || exitMs == 0) {
            progress = 1f;
            // An enter animation that keeps moving at the end (level up) settles at progress 1
            animation = animate ? TextAnimations.get(text.enter()) : TextAnimations.get(HudPresets.NONE);
            iconAlpha = 1f;
        } else {
            progress = MathHelper.clamp((ageMs - enterMs - holdMs) / (float) exitMs, 0f, 1f);
            animation = animate ? TextAnimations.get(text.exit()) : TextAnimations.get(HudPresets.FADE_OUT);
            iconAlpha = 1f - progress;
        }

        Bounds bounds = layout.bounds();
        RenderSystem.enableBlend();
        int textTop = bounds.y();
        if (layout.iconSize() > 0) {
            int iconX = bounds.x() + (bounds.width() - layout.iconSize()) / 2;
            drawIcon(context, text.icon(), iconX, bounds.y(), layout.iconSize(), iconAlpha);
            textTop += layout.iconSize() + ICON_GAP;
        }
        GlyphText glyphs = glyphs(font, active);
        int textWidth = Math.round(glyphs.width() * layout.scale());
        int textX = switch (text.align()) {
            case LEFT -> bounds.x();
            case CENTER -> bounds.x() + (bounds.width() - textWidth) / 2;
            case RIGHT -> bounds.x() + bounds.width() - textWidth;
        };
        var matrices = context.getMatrices();
        matrices.push();
        matrices.translate(textX, textTop, 0f);
        matrices.scale(layout.scale(), layout.scale(), 1f);
        glyphs.draw(context, font, 0, 0, text.align(), animation, progress, text.color(), text.endColor(), 1f,
                text.shadow(), text.outline(), text.outlineColor());
        matrices.pop();
        RenderSystem.disableBlend();
    }

    private static void drawIcon(DrawContext context, BadgeIcon icon, int x, int y, int size, float alpha) {
        if (alpha < 0.03f) return;
        switch (icon.type()) {
            case ITEM -> {
                var matrices = context.getMatrices();
                matrices.push();
                matrices.translate(x, y, 0f);
                matrices.scale(size / 16f, size / 16f, 1f);
                context.drawItem(icon.stack(), 0, 0);
                matrices.pop();
            }
            case TEXTURE -> {
                context.setShaderColor(1f, 1f, 1f, alpha);
                context.drawTexture(icon.id(), x, y, size, size, 0f, 0f, 16, 16, 16, 16);
                context.setShaderColor(1f, 1f, 1f, 1f);
            }
            case SPRITE -> {
                context.setShaderColor(1f, 1f, 1f, alpha);
                context.drawGuiTexture(icon.id(), x, y, size, size);
                context.setShaderColor(1f, 1f, 1f, 1f);
            }
            default -> {
            }
        }
    }
}
