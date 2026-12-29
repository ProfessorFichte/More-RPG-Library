package com.mrpg_lib.api.client.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.model.EntityModelPartNames;

/** Poses overlay parts that have no counterpart in the mob's own model. */
@Environment(EnvType.CLIENT)
@FunctionalInterface
public interface OverlayPose {
    void apply(ModelPart source, ModelPart overlay);

    /** Keeps a part, like the skirt of a robe, centered between both legs. */
    static OverlayPose followLegs(String partName) {
        return (source, overlay) -> {
            if (!overlay.hasChild(partName) || !source.hasChild(EntityModelPartNames.RIGHT_LEG)
                    || !source.hasChild(EntityModelPartNames.LEFT_LEG)) return;
            ModelPart right = source.getChild(EntityModelPartNames.RIGHT_LEG);
            ModelPart left = source.getChild(EntityModelPartNames.LEFT_LEG);
            ModelPart part = overlay.getChild(partName);
            part.pivotX = (right.pivotX + left.pivotX) * 0.5F;
            part.pivotY = (right.pivotY + left.pivotY) * 0.5F;
            part.pivotZ = (right.pivotZ + left.pivotZ) * 0.5F;
            part.pitch = (right.pitch + left.pitch) * 0.5F;
            part.yaw = (right.yaw + left.yaw) * 0.5F;
            part.roll = (right.roll + left.roll) * 0.5F;
        };
    }
}
