package com.mrpg_lib.api.client.hud;

import com.mrpg_lib.api.hud.HudPresets;
import net.minecraft.util.Identifier;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/** Registry of HUD text animations. Safe to register from any thread. */
public final class TextAnimations {
    private static final Map<Identifier, TextAnimation> ANIMATIONS = new ConcurrentHashMap<>();
    private static final TextAnimation NONE = (index, count, progress, out) -> {
    };

    static {
        register(HudPresets.NONE, NONE);
        register(HudPresets.FADE, (index, count, progress, out) -> out.alpha = progress);
        register(HudPresets.FADE_OUT, (index, count, progress, out) -> out.alpha = 1f - progress);
        register(HudPresets.TYPEWRITER, (index, count, progress, out) -> {
            float shown = progress * count;
            out.alpha = TextAnimation.clamp(shown - index);
        });
        register(HudPresets.SLIDE, (index, count, progress, out) -> {
            float t = TextAnimation.stagger(progress, index, count, 0.5f);
            out.dx = (1f - TextAnimation.easeOut(t)) * -24f;
            out.alpha = t;
        });
        register(HudPresets.BOUNCE, (index, count, progress, out) -> {
            float t = TextAnimation.stagger(progress, index, count, 0.6f);
            out.dy = -(1f - t) * 14f * Math.abs((float) Math.cos(t * Math.PI * 2.5));
            out.alpha = Math.min(1f, t * 3f);
        });
        register(HudPresets.ICICLE_FALL, (index, count, progress, out) -> {
            float t = TextAnimation.stagger(progress, index, count, 0.6f);
            out.dy = -(1f - bounceOut(t)) * 32f;
            out.alpha = Math.min(1f, t * 2f);
        });
        register(HudPresets.LEVEL_UP, (index, count, progress, out) -> {
            float decay = (1f - progress) * (1f - progress);
            double angle = index * 2.39996;
            float wave = (float) Math.sin(progress * Math.PI * 6 + index * 0.9);
            out.dx = (float) Math.cos(angle) * 5f * decay * wave;
            out.dy = (float) Math.sin(angle) * 7f * decay * wave - 3f * decay;
            out.scale = 1f + 0.35f * decay;
            out.alpha = Math.min(1f, progress * 5f);
        });
        register(HudPresets.FLY_OUT, (index, count, progress, out) -> {
            float t = TextAnimation.stagger(progress, index, count, 0.5f);
            out.dy = -t * t * 30f;
            out.alpha = 1f - t;
        });
        register(HudPresets.FALL_OUT, (index, count, progress, out) -> {
            float t = TextAnimation.stagger(progress, index, count, 0.5f);
            out.dy = t * t * 40f;
            out.alpha = 1f - t;
        });
    }

    private TextAnimations() {
    }

    /** Registering an id again replaces the animation. */
    public static void register(Identifier id, TextAnimation animation) {
        ANIMATIONS.put(id, animation);
    }

    /** Unknown ids fall back to no animation, so a missing add-on never breaks a message. */
    public static TextAnimation get(Identifier id) {
        return id == null ? NONE : ANIMATIONS.getOrDefault(id, NONE);
    }

    public static Set<Identifier> ids() {
        return Set.copyOf(ANIMATIONS.keySet());
    }

    private static float bounceOut(float t) {
        if (t < 1f / 2.75f) return 7.5625f * t * t;
        if (t < 2f / 2.75f) {
            t -= 1.5f / 2.75f;
            return 7.5625f * t * t + 0.75f;
        }
        if (t < 2.5f / 2.75f) {
            t -= 2.25f / 2.75f;
            return 7.5625f * t * t + 0.9375f;
        }
        t -= 2.625f / 2.75f;
        return 7.5625f * t * t + 0.984375f;
    }
}
