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

public class HudLayoutScreen extends Screen {
    private static final String KEY = "hud." + MRPGCMod.MOD_ID + ".layout.";
    private static final float[] SIZES = {0.75F, 1.0F, 1.25F, 1.5F, 2.0F};

    private enum Target { NONE, BADGES, TEXT }

    private final @Nullable Screen parent;
    private Target dragging = Target.NONE;
    private double grabX;
    private double grabY;
    private ButtonWidget badgeSize;
    private ButtonWidget textSize;

    public HudLayoutScreen(@Nullable Screen parent) {
        super(Text.translatable(KEY + "title"));
        this.parent = parent;
    }

    private static HudClientConfig config() {
        return HudClient.config.value;
    }

    @Override
    protected void init() {
        int x = width / 2 - 100;
        int y = height - 52;
        badgeSize = addDrawableChild(ButtonWidget.builder(sizeLabel("badge_size", config().badge_scale), b -> {
            config().badge_scale = next(config().badge_scale);
            b.setMessage(sizeLabel("badge_size", config().badge_scale));
        }).dimensions(x, y, 98, 20).build());
        textSize = addDrawableChild(ButtonWidget.builder(sizeLabel("text_size", config().text_scale), b -> {
            config().text_scale = next(config().text_scale);
            b.setMessage(sizeLabel("text_size", config().text_scale));
        }).dimensions(x + 102, y, 98, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.translatable(KEY + "reset"), b -> reset()).dimensions(x, y + 24, 98, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.translatable("gui.done"), b -> close()).dimensions(x + 102, y + 24, 98, 20).build());
    }

    private static Text sizeLabel(String key, float scale) {
        return Text.translatable(KEY + key, Math.round(scale * 100) + "%");
    }

    private static float next(float current) {
        for (float size : SIZES) {
            if (size > current + 0.01F) return size;
        }
        return SIZES[0];
    }

    private void reset() {
        HudClientConfig defaults = new HudClientConfig();
        HudClientConfig config = config();
        config.badge_anchor = defaults.badge_anchor;
        config.badge_offset_x = defaults.badge_offset_x;
        config.badge_offset_y = defaults.badge_offset_y;
        config.badge_scale = defaults.badge_scale;
        config.text_anchor = defaults.text_anchor;
        config.text_offset_x = defaults.text_offset_x;
        config.text_offset_y = defaults.text_offset_y;
        config.text_scale = defaults.text_scale;
        badgeSize.setMessage(sizeLabel("badge_size", config.badge_scale));
        textSize.setMessage(sizeLabel("text_size", config.text_scale));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 8, 0xFFFFFF);
        context.drawCenteredTextWithShadow(textRenderer, Text.translatable(KEY + "hint"), width / 2, height - 66, 0xB0B0B0);

        BadgeHud.Bounds badges = BadgeHud.sampleBounds(textRenderer);
        outline(context, badges.x(), badges.y(), badges.width(), badges.height(), dragging == Target.BADGES);
        BadgeHud.renderSamples(context, textRenderer);

        TextHud.Bounds text = TextHud.sampleBounds(textRenderer);
        outline(context, text.x(), text.y(), text.width(), text.height(), dragging == Target.TEXT);
        TextHud.renderSample(context, textRenderer);
    }

    private static void outline(DrawContext context, int x, int y, int width, int height, boolean active) {
        context.drawBorder(x - 2, y - 2, width + 4, height + 4, active ? 0xFFFFE060 : 0xFFFFFFFF);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (super.mouseClicked(mouseX, mouseY, button)) return true;
        if (button != 0) return false;
        BadgeHud.Bounds badges = BadgeHud.sampleBounds(textRenderer);
        TextHud.Bounds text = TextHud.sampleBounds(textRenderer);
        if (badges.contains(mouseX, mouseY)) {
            dragging = Target.BADGES;
            grabX = mouseX - badges.x();
            grabY = mouseY - badges.y();
            return true;
        }
        if (text.contains(mouseX, mouseY)) {
            dragging = Target.TEXT;
            grabX = mouseX - text.x();
            grabY = mouseY - text.y();
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (dragging == Target.NONE) return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
        int boxWidth;
        int boxHeight;
        if (dragging == Target.BADGES) {
            BadgeHud.Bounds bounds = BadgeHud.sampleBounds(textRenderer);
            boxWidth = bounds.width();
            boxHeight = bounds.height();
        } else {
            TextHud.Bounds bounds = TextHud.sampleBounds(textRenderer);
            boxWidth = bounds.width();
            boxHeight = bounds.height();
        }
        int x = MathHelper.clamp((int) Math.round(mouseX - grabX), 0, Math.max(0, width - boxWidth));
        int y = MathHelper.clamp((int) Math.round(mouseY - grabY), 0, Math.max(0, height - boxHeight));
        HudAnchor anchor = HudAnchor.of(third(x + boxWidth / 2f, width), third(y + boxHeight / 2f, height));
        int offsetX = anchor.offsetX(width, boxWidth, x);
        int offsetY = anchor.offsetY(height, boxHeight, y);
        if (dragging == Target.BADGES) {
            config().badge_anchor = anchor.name();
            config().badge_offset_x = offsetX;
            config().badge_offset_y = offsetY;
        } else {
            config().text_anchor = anchor.name();
            config().text_offset_x = offsetX;
            config().text_offset_y = offsetY;
        }
        return true;
    }

    private static float third(float center, int size) {
        if (center < size / 3f) return 0f;
        if (center > size * 2f / 3f) return 1f;
        return 0.5f;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        dragging = Target.NONE;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public void close() {
        HudClient.config.save();
        if (client != null) {
            client.setScreen(parent);
        }
    }
}
