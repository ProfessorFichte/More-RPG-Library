package com.mrpg_lib.api.client.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import java.util.List;

/** Part names of the vanilla illager model, for {@link PoseCopyingFeatureRenderer.Builder#parts}. */
@Environment(EnvType.CLIENT)
public final class IllagerOverlayParts {
    public static final String HEAD = "head";
    public static final String BODY = "body";
    public static final String ARMS = "arms";
    public static final String RIGHT_ARM = "right_arm";
    public static final String LEFT_ARM = "left_arm";
    public static final String RIGHT_LEG = "right_leg";
    public static final String LEFT_LEG = "left_leg";

    public static final List<String> NAMES = List.of(HEAD, BODY, ARMS, RIGHT_ARM, LEFT_ARM, RIGHT_LEG, LEFT_LEG);

    private IllagerOverlayParts() {
    }
}
