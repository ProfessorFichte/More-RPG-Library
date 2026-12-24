package com.mrpg_lib.client.hud;

import com.mrpg_lib.MRPGCMod;
import com.mrpg_lib.api.hud.HudAnchor;
import com.mrpg_lib.config.HudClientConfig;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

public class HudLayoutScreen extends Screen {
    private static final String KEY = "hud." + MRPGCMod.MOD_ID + ".layout.";
    private static final int BORDER = 2;
    private static final float SCALE_STEP = 0.05F;

    private enum Target {
        TRACKER("tracker"), BADGES("badges"), TEXT("text");

        final String key;

        Target(String key) {
            this.key = key;
        }
    }

    private final Supplier<Screen> back;
    private @Nullable Target dragging;
    private double grabX;
    private double grabY;

    public HudLayoutScreen(Supplier<Screen> back) {
        super(Text.translatable(KEY + "title"));
        this.back = back;
    }

    private static HudClientConfig config() {
        return HudClient.config.value;
    }

    @Override
    protected void init() {
        int x = width / 2 - 100;
        int y = height - 28;
        addDrawableChild(ButtonWidget.builder(Text.translatable(KEY + "reset"), b -> reset()).dimensions(x, y, 98, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.translatable("gui.done"), b -> close()).dimensions(x + 102, y, 98, 20).build());
    }

    private static void reset() {
        HudClientConfig defaults = new HudClientConfig();
        place(Target.BADGES, defaults.badge_anchor, defaults.badge_offset_x, defaults.badge_offset_y);
        place(Target.TEXT, defaults.text_anchor, defaults.text_offset_x, defaults.text_offset_y);
        place(Target.TRACKER, defaults.tracker_anchor, defaults.tracker_offset_x, defaults.tracker_offset_y);
        config().badge_scale = defaults.badge_scale;
        config().text_scale = defaults.text_scale;
        config().tracker_scale = defaults.tracker_scale;
    }

    private static void place(Target target, String anchor, int offsetX, int offsetY) {
        HudClientConfig config = config();
        switch (target) {
            case BADGES -> {
                config.badge_anchor = anchor;
                config.badge_offset_x = offsetX;
                config.badge_offset_y = offsetY;
            }
            case TEXT -> {
                config.text_anchor = anchor;
                config.text_offset_x = offsetX;
                config.text_offset_y = offsetY;
            }
            case TRACKER -> {
                config.tracker_anchor = anchor;
                config.tracker_offset_x = offsetX;
                config.tracker_offset_y = offsetY;
            }
        }
    }

    private static boolean enabled(Target target) {
        return switch (target) {
            case BADGES -> config().badges_enabled;
            case TEXT -> config().hud_text_enabled;
            case TRACKER -> config().tracker_enabled;
        };
    }

    private static float scale(Target target) {
        return switch (target) {
            case BADGES -> config().badge_scale;
            case TEXT -> config().text_scale;
            case TRACKER -> config().tracker_scale;
        };
    }

    private HudBounds bounds(Target target) {
        return switch (target) {
            case BADGES -> BadgeHud.sampleBounds(textRenderer);
            case TEXT -> TextHud.sampleBounds(textRenderer);
            case TRACKER -> TrackerHud.sampleBounds(textRenderer);
        };
    }

    private @Nullable Target targetAt(double mouseX, double mouseY) {
        Target[] targets = Target.values();
        for (int i = targets.length - 1; i >= 0; i--) {
            if (enabled(targets[i]) && bounds(targets[i]).contains(mouseX, mouseY)) return targets[i];
        }
        return null;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 8, 0xFFFFFF);
        context.drawCenteredTextWithShadow(textRenderer, Text.translatable(KEY + "hint"), width / 2, height - 42, 0xB0B0B0);

        Target active = dragging != null ? dragging : targetAt(mouseX, mouseY);
        for (Target target : Target.values()) {
            if (!enabled(target)) continue;
            HudBounds box = bounds(target);
            context.drawBorder(box.x() - BORDER, box.y() - BORDER, box.width() + BORDER * 2, box.height() + BORDER * 2,
                    target == active ? 0xFFFFE060 : 0xFFFFFFFF);
            switch (target) {
                case BADGES -> BadgeHud.renderSamples(context, textRenderer);
                case TEXT -> TextHud.renderSample(context, textRenderer);
                case TRACKER -> TrackerHud.renderSample(context, textRenderer);
            }
        }
        if (active != null) {
            drawLabel(context, active);
        }
    }

    private void drawLabel(DrawContext context, Target target) {
        HudBounds box = bounds(target);
        Text label = Text.translatable(KEY + target.key, Math.round(scale(target) * 100) + "%");
        int labelWidth = textRenderer.getWidth(label);
        int x = MathHelper.clamp(box.x() + (box.width() - labelWidth) / 2, 2, Math.max(2, width - labelWidth - 2));
        int below = box.y() + box.height() + BORDER + 3;
        int y = below + textRenderer.fontHeight <= height ? below : box.y() - BORDER - 3 - textRenderer.fontHeight;
        var matrices = context.getMatrices();
        matrices.push();
        matrices.translate(0f, 0f, 400f);
        context.fill(x - 2, y - 2, x + labelWidth + 2, y + textRenderer.fontHeight, 0xC0000000);
        context.drawText(textRenderer, label, x, y, 0xFFFFE060, true);
        matrices.pop();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (super.mouseClicked(mouseX, mouseY, button)) return true;
        if (button != 0) return false;
        dragging = targetAt(mouseX, mouseY);
        if (dragging == null) return false;
        HudBounds box = bounds(dragging);
        grabX = mouseX - box.x();
        grabY = mouseY - box.y();
        return true;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (dragging == null) return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
        moveTo(dragging, (int) Math.round(mouseX - grabX), (int) Math.round(mouseY - grabY));
        return true;
    }

    private void moveTo(Target target, int left, int top) {
        HudBounds box = bounds(target);
        int x = MathHelper.clamp(left, 0, Math.max(0, width - box.width()));
        int y = MathHelper.clamp(top, 0, Math.max(0, height - box.height()));
        HudAnchor anchor = HudAnchor.of(third(x + box.width() / 2f, width), third(y + box.height() / 2f, height));
        place(target, anchor.name(), anchor.offsetX(width, box.width(), x), anchor.offsetY(height, box.height(), y));
    }

    private static float third(float center, int size) {
        if (center < size / 3f) return 0f;
        if (center > size * 2f / 3f) return 1f;
        return 0.5f;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        dragging = null;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        Target target = dragging != null ? dragging : targetAt(mouseX, mouseY);
        if (target == null || verticalAmount == 0) return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
        float step = verticalAmount > 0 ? SCALE_STEP : -SCALE_STEP;
        float scale = MathHelper.clamp(Math.round((scale(target) + step) * 20f) / 20f, HudClient.MIN_SCALE, HudClient.MAX_SCALE);
        switch (target) {
            case BADGES -> config().badge_scale = scale;
            case TEXT -> config().text_scale = scale;
            case TRACKER -> config().tracker_scale = scale;
        }
        HudBounds box = bounds(target);
        moveTo(target, box.x(), box.y());
        return true;
    }

    @Override
    public void removed() {
        HudClient.config.save();
    }

    @Override
    public void close() {
        if (client != null) {
            client.setScreen(back.get());
        }
    }
}
