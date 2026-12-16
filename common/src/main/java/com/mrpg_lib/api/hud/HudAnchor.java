package com.mrpg_lib.api.hud;

import java.util.Locale;

/** Screen point a HUD element is placed from. Offsets always point into the screen. */
public enum HudAnchor {
    TOP_LEFT(0f, 0f), TOP_CENTER(0.5f, 0f), TOP_RIGHT(1f, 0f),
    CENTER_LEFT(0f, 0.5f), CENTER(0.5f, 0.5f), CENTER_RIGHT(1f, 0.5f),
    BOTTOM_LEFT(0f, 1f), BOTTOM_CENTER(0.5f, 1f), BOTTOM_RIGHT(1f, 1f);

    public final float fx;
    public final float fy;

    HudAnchor(float fx, float fy) {
        this.fx = fx;
        this.fy = fy;
    }

    public boolean top() {
        return fy == 0f;
    }

    public boolean bottom() {
        return fy == 1f;
    }

    public boolean left() {
        return fx == 0f;
    }

    public boolean right() {
        return fx == 1f;
    }

    /** Left edge of a box of the given width, offset pushed away from the anchored edge. */
    public int x(int screenWidth, int boxWidth, int offset) {
        int base = Math.round(fx * (screenWidth - boxWidth));
        return right() ? base - offset : base + offset;
    }

    public int y(int screenHeight, int boxHeight, int offset) {
        int base = Math.round(fy * (screenHeight - boxHeight));
        return bottom() ? base - offset : base + offset;
    }

    /** Offset that puts a box at x when anchored this way, the inverse of {@link #x}. */
    public int offsetX(int screenWidth, int boxWidth, int x) {
        int base = Math.round(fx * (screenWidth - boxWidth));
        return right() ? base - x : x - base;
    }

    public int offsetY(int screenHeight, int boxHeight, int y) {
        int base = Math.round(fy * (screenHeight - boxHeight));
        return bottom() ? base - y : y - base;
    }

    public static HudAnchor of(float fx, float fy) {
        for (HudAnchor anchor : values()) {
            if (anchor.fx == fx && anchor.fy == fy) return anchor;
        }
        return CENTER;
    }

    public static HudAnchor parse(String name, HudAnchor fallback) {
        if (name == null) return fallback;
        try {
            return valueOf(name.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            return fallback;
        }
    }
}
