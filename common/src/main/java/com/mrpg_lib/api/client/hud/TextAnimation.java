package com.mrpg_lib.api.client.hud;

/**
 * Moves, fades or scales single letters of a HUD text.
 * Register your own with {@link TextAnimations#register} and use the id in HudText.
 */
@FunctionalInterface
public interface TextAnimation {
    /**
     * @param index    letter index over all lines
     * @param count    number of letters
     * @param progress 0..1 through the enter or exit phase
     */
    void apply(int index, int count, float progress, GlyphTransform out);

    /**
     * Local progress of one letter when the letters start one after another.
     * spread is the part of the phase used for the delay, 0.5 means the last letter starts halfway.
     */
    static float stagger(float progress, int index, int count, float spread) {
        if (count <= 1) return clamp(progress);
        float start = index / (float) (count - 1) * spread;
        return clamp((progress - start) / (1f - spread));
    }

    static float clamp(float value) {
        return Math.max(0f, Math.min(1f, value));
    }

    static float easeOut(float t) {
        float inv = 1f - t;
        return 1f - inv * inv * inv;
    }
}
