package com.mrpg_lib.api.client.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.ColorHelper;
import net.minecraft.util.math.MathHelper;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Objects;
import java.util.function.Function;

/**
 * Renders a second model, like a hat or a robe, on top of a mob.
 * Every frame the overlay parts take over pose and visibility of the parts with the same name in the mob's model,
 * so they also follow mob animations.
 */
@Environment(EnvType.CLIENT)
public class PoseCopyingFeatureRenderer<T extends LivingEntity, M extends EntityModel<T>> extends FeatureRenderer<T, M> {
    private static final List<String> BABY_HEAD_PARTS = List.of(HumanoidOverlayParts.HEAD, HumanoidOverlayParts.HAT);
    private static final float BABY_HEAD_SCALE = 0.75F;
    private static final float BABY_HEAD_OFFSET = 1.0F;
    private static final float BABY_BODY_SCALE = 0.5F;
    private static final float BABY_BODY_OFFSET = 1.5F;

    private final ModelPart overlayRoot;
    private final Function<M, ModelPart> sourceRoot;
    private final List<String> parts;
    private final Function<T, Identifier> texture;
    private final Function<T, @Nullable Identifier> glowTexture;
    private final int glowColor;
    private final OverlayPose extraPose;

    protected PoseCopyingFeatureRenderer(Builder<T, M> builder) {
        super(builder.context);
        this.overlayRoot = builder.overlayRoot;
        this.sourceRoot = builder.sourceRoot;
        this.parts = List.copyOf(builder.parts);
        this.texture = Objects.requireNonNull(builder.texture, "Overlay texture is missing");
        this.glowTexture = builder.glowTexture;
        this.glowColor = ColorHelper.Argb.fromFloats(1.0F, builder.glowStrength, builder.glowStrength, builder.glowStrength);
        this.extraPose = builder.extraPose;
    }

    /**
     * @param overlayRoot root of the overlay model
     * @param sourceRoot  gets the root of the mob's own model, for example {@code IllagerEntityModel::getPart}
     */
    public static <T extends LivingEntity, M extends EntityModel<T>> Builder<T, M> builder(
            FeatureRendererContext<T, M> context, ModelPart overlayRoot, Function<M, ModelPart> sourceRoot) {
        return new Builder<>(context, overlayRoot, sourceRoot);
    }

    /** For mobs with a {@link BipedEntityModel}. Copies all {@link HumanoidOverlayParts#NAMES} and fits babies as well. */
    public static <T extends LivingEntity, M extends BipedEntityModel<T>> Builder<T, M> humanoid(
            FeatureRendererContext<T, M> context, ModelPart overlayRoot) {
        return new Builder<>(context, overlayRoot, new HumanoidRoot<M>()).parts(HumanoidOverlayParts.NAMES);
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, T entity,
                       float limbAngle, float limbDistance, float tickDelta, float animationProgress,
                       float headYaw, float headPitch) {
        if (entity.isInvisible()) return;

        ModelPart source = sourceRoot.apply(getContextModel());
        for (String name : parts) {
            if (!source.hasChild(name) || !overlayRoot.hasChild(name)) continue;
            ModelPart from = source.getChild(name);
            ModelPart to = overlayRoot.getChild(name);
            to.copyTransform(from);
            to.visible = from.visible;
        }
        extraPose.apply(source, overlayRoot);

        renderOverlay(matrices, vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(texture.apply(entity))),
                light, LivingEntityRenderer.getOverlay(entity, 0.0F), -1);

        Identifier glow = glowTexture.apply(entity);
        if (glow != null) {
            renderOverlay(matrices, vertexConsumers.getBuffer(RenderLayer.getEyes(glow)),
                    LightmapTextureManager.MAX_LIGHT_COORDINATE, OverlayTexture.DEFAULT_UV, glowColor);
        }
    }

    private void renderOverlay(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, int color) {
        if (getContextModel().child && getContextModel() instanceof BipedEntityModel<?>) {
            renderBabyOverlay(matrices, vertices, light, overlay, color);
        } else {
            overlayRoot.render(matrices, vertices, light, overlay, color);
        }
    }

    private void renderBabyOverlay(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, int color) {
        matrices.push();
        matrices.scale(BABY_HEAD_SCALE, BABY_HEAD_SCALE, BABY_HEAD_SCALE);
        matrices.translate(0.0F, BABY_HEAD_OFFSET, 0.0F);
        overlayRoot.rotate(matrices);
        for (String name : BABY_HEAD_PARTS) {
            if (overlayRoot.hasChild(name)) {
                overlayRoot.getChild(name).render(matrices, vertices, light, overlay, color);
            }
        }
        matrices.pop();

        boolean[] visible = new boolean[BABY_HEAD_PARTS.size()];
        for (int i = 0; i < visible.length; i++) {
            if (!overlayRoot.hasChild(BABY_HEAD_PARTS.get(i))) continue;
            ModelPart part = overlayRoot.getChild(BABY_HEAD_PARTS.get(i));
            visible[i] = part.visible;
            part.visible = false;
        }
        matrices.push();
        matrices.scale(BABY_BODY_SCALE, BABY_BODY_SCALE, BABY_BODY_SCALE);
        matrices.translate(0.0F, BABY_BODY_OFFSET, 0.0F);
        overlayRoot.render(matrices, vertices, light, overlay, color);
        matrices.pop();
        for (int i = 0; i < visible.length; i++) {
            if (overlayRoot.hasChild(BABY_HEAD_PARTS.get(i))) {
                overlayRoot.getChild(BABY_HEAD_PARTS.get(i)).visible = visible[i];
            }
        }
    }

    private static final class HumanoidRoot<M extends BipedEntityModel<?>> implements Function<M, ModelPart> {
        private M model;
        private ModelPart root;

        @Override
        public ModelPart apply(M current) {
            if (current != model) {
                model = current;
                root = HumanoidOverlayParts.rootOf(current);
            }
            return root;
        }
    }

    public static final class Builder<T extends LivingEntity, M extends EntityModel<T>> {
        private final FeatureRendererContext<T, M> context;
        private final ModelPart overlayRoot;
        private final Function<M, ModelPart> sourceRoot;
        private List<String> parts = List.of();
        private Function<T, Identifier> texture;
        private Function<T, @Nullable Identifier> glowTexture = entity -> null;
        private float glowStrength = 0.25F;
        private OverlayPose extraPose = (source, overlay) -> {};

        private Builder(FeatureRendererContext<T, M> context, ModelPart overlayRoot, Function<M, ModelPart> sourceRoot) {
            this.context = context;
            this.overlayRoot = overlayRoot;
            this.sourceRoot = sourceRoot;
        }

        /** Names of the parts to copy. Names missing in one of the models are skipped. */
        public Builder<T, M> parts(List<String> parts) {
            this.parts = parts;
            return this;
        }

        public Builder<T, M> texture(Identifier texture) {
            return texture(entity -> texture);
        }

        public Builder<T, M> texture(Function<T, Identifier> texture) {
            this.texture = texture;
            return this;
        }

        /** Optional second texture that glows in the dark. It uses the same UVs, everything else has to be transparent. */
        public Builder<T, M> glow(Identifier texture) {
            return glow(entity -> texture);
        }

        /** Return null for entities that should not glow. */
        public Builder<T, M> glow(Function<T, @Nullable Identifier> texture) {
            this.glowTexture = texture;
            return this;
        }

        /** From 0 (off) to 1 (full brightness), 0.25 by default. */
        public Builder<T, M> glowStrength(float strength) {
            this.glowStrength = MathHelper.clamp(strength, 0.0F, 1.0F);
            return this;
        }

        /** Runs after the parts were copied. */
        public Builder<T, M> extraPose(OverlayPose extraPose) {
            this.extraPose = extraPose;
            return this;
        }

        public PoseCopyingFeatureRenderer<T, M> build() {
            return new PoseCopyingFeatureRenderer<>(this);
        }
    }
}
