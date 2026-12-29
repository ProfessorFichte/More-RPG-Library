package com.mrpg_lib.api.client.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.model.BipedEntityModel;

import java.util.List;
import java.util.Map;

/** Part names of humanoid models like zombies, skeletons, piglins and players. */
@Environment(EnvType.CLIENT)
public final class HumanoidOverlayParts {
    public static final String HEAD = "head";
    public static final String HAT = "hat";
    public static final String BODY = "body";
    public static final String RIGHT_ARM = "right_arm";
    public static final String LEFT_ARM = "left_arm";
    public static final String RIGHT_LEG = "right_leg";
    public static final String LEFT_LEG = "left_leg";

    public static final List<String> NAMES = List.of(HEAD, HAT, BODY, RIGHT_ARM, LEFT_ARM, RIGHT_LEG, LEFT_LEG);

    private HumanoidOverlayParts() {
    }

    static ModelPart rootOf(BipedEntityModel<?> model) {
        return new ModelPart(List.of(), Map.of(
                HEAD, model.head,
                HAT, model.hat,
                BODY, model.body,
                RIGHT_ARM, model.rightArm,
                LEFT_ARM, model.leftArm,
                RIGHT_LEG, model.rightLeg,
                LEFT_LEG, model.leftLeg));
    }
}
