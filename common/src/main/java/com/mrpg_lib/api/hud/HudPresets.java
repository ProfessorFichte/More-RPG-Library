package com.mrpg_lib.api.hud;

import com.mrpg_lib.MRPGCMod;
import net.minecraft.util.Identifier;

/**
 * Ids of the built-in text animations. Safe to use on the server.
 * Own animations are registered on the client through TextAnimations.
 */
public final class HudPresets {
    public static final Identifier NONE = id("none");

    public static final Identifier FADE = id("fade");
    public static final Identifier TYPEWRITER = id("typewriter");
    public static final Identifier SLIDE = id("slide");
    public static final Identifier BOUNCE = id("bounce");
    public static final Identifier ICICLE_FALL = id("icicle_fall");
    public static final Identifier LEVEL_UP = id("level_up");

    public static final Identifier FADE_OUT = id("fade_out");
    public static final Identifier FLY_OUT = id("fly_out");
    public static final Identifier FALL_OUT = id("fall_out");

    private HudPresets() {
    }

    private static Identifier id(String path) {
        return Identifier.of(MRPGCMod.MOD_ID, path);
    }
}
