package com.mrpg_lib.api.client.hud;

/** What an animation does to one letter. Reset before every letter. */
public final class GlyphTransform {
    public float dx;
    public float dy;
    public float alpha;
    public float scale;

    public GlyphTransform() {
        reset();
    }

    public void reset() {
        dx = 0f;
        dy = 0f;
        alpha = 1f;
        scale = 1f;
    }
}
