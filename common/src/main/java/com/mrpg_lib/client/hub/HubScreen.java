package com.mrpg_lib.client.hub;

import com.mrpg_lib.MRPGCMod;
import com.mrpg_lib.api.client.hub.HubEntry;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

public class HubScreen extends Screen {
    public static final Text TITLE = Text.translatable("hub." + MRPGCMod.MOD_ID + ".title");
    public static final Text EMPTY = Text.translatable("hub." + MRPGCMod.MOD_ID + ".empty");

    private static final Identifier PANEL = Identifier.of(MRPGCMod.MOD_ID, "hub/panel");
    private static final Identifier TILE = Identifier.of(MRPGCMod.MOD_ID, "hub/tile");
    private static final Identifier TILE_HIGHLIGHTED = Identifier.of(MRPGCMod.MOD_ID, "hub/tile_highlighted");

    private static final int TILE_SIZE = 24;
    private static final int GAP = 4;
    private static final int PANEL_PADDING = 10;
    private static final int TITLE_HEIGHT = 18;
    private static final int PER_ROW = 9;
    private static final int HOVER_LIFT = 2;
    private static final long ANIMATION_MS = 160;

    private final List<HubEntry> entries;
    private long openedAt;

    public HubScreen(List<HubEntry> entries) {
        super(TITLE);
        this.entries = new ArrayList<>(entries);
    }

    @Override
    protected void init() {
        openedAt = Util.getMeasuringTimeMs();
    }

    @Override
    public boolean shouldPause() {
        return HubClient.config.value.pause_game;
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        applyBlur(delta);
        context.fill(0, 0, width, height, 0x50101018);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        float progress = progress();
        int slide = Math.round((1f - progress) * 8f);
        int titleY = gridTop() - TITLE_HEIGHT + slide;
        drawPanel(context, slide);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, titleY, 0xFFFFFF);

        if (entries.isEmpty()) {
            context.drawCenteredTextWithShadow(textRenderer, EMPTY, width / 2, gridTop() + (TILE_SIZE - 8) / 2 + slide, 0xE8ECEB);
            return;
        }

        HubEntry hovered = null;
        for (int i = 0; i < entries.size(); i++) {
            int x = tileX(i);
            int y = tileY(i) + slide;
            boolean hover = isOver(i, mouseX, mouseY);
            if (hover) {
                hovered = entries.get(i);
                y -= HOVER_LIFT;
            }
            drawTile(context, entries.get(i), x, y, hover);
        }
        if (hovered != null) {
            context.drawTooltip(textRenderer, tooltip(hovered), mouseX, mouseY);
        }
    }

    private void drawPanel(DrawContext context, int slide) {
        int content = entries.isEmpty() ? textRenderer.getWidth(EMPTY) : rowWidth(0);
        int panelWidth = Math.max(content, textRenderer.getWidth(title)) + PANEL_PADDING * 2;
        int top = gridTop() - TITLE_HEIGHT - PANEL_PADDING;
        int panelHeight = TITLE_HEIGHT + gridHeight() + PANEL_PADDING * 2;
        context.drawGuiTexture(PANEL, (width - panelWidth) / 2, top + slide, panelWidth, panelHeight);
    }

    private void drawTile(DrawContext context, HubEntry entry, int x, int y, boolean hover) {
        context.drawGuiTexture(hover ? TILE_HIGHLIGHTED : TILE, x, y, TILE_SIZE, TILE_SIZE);

        int iconX = x + (TILE_SIZE - 16) / 2;
        int iconY = y + (TILE_SIZE - 16) / 2;
        if (entry.iconTexture() != null) {
            context.drawTexture(entry.iconTexture(), iconX, iconY, 0f, 0f, 16, 16, 16, 16);
        } else if (entry.iconSprite() != null) {
            context.drawGuiTexture(entry.iconSprite(), iconX, iconY, 16, 16);
        } else if (entry.icon() != null) {
            ItemStack stack = entry.icon().get();
            if (stack != null && !stack.isEmpty()) {
                context.drawItem(stack, iconX, iconY);
            }
        }
    }

    private List<Text> tooltip(HubEntry entry) {
        var lines = new ArrayList<Text>();
        lines.add(entry.name());
        if (entry.description() != null) {
            lines.add(entry.description().copy().formatted(Formatting.GRAY));
        }
        return lines;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            for (int i = 0; i < entries.size(); i++) {
                if (isOver(i, (int) mouseX, (int) mouseY)) {
                    openEntry(i);
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (HubClient.config.value.number_keys && keyCode >= GLFW.GLFW_KEY_1 && keyCode <= GLFW.GLFW_KEY_9) {
            int index = keyCode - GLFW.GLFW_KEY_1;
            if (index < entries.size()) {
                openEntry(index);
                return true;
            }
        }
        if (HubClient.isOpenKey(keyCode, scanCode)) {
            close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private void openEntry(int index) {
        if (client == null) return;
        if (HubClient.config.value.click_sound) {
            client.getSoundManager().play(PositionedSoundInstance.master(SoundEvents.UI_BUTTON_CLICK, 1.0f));
        }
        Screen parent = HubClient.config.value.return_to_hub ? this : null;
        entries.get(index).opener().open(client, parent);
    }

    private float progress() {
        if (!HubClient.config.value.animate) return 1f;
        float t = (Util.getMeasuringTimeMs() - openedAt) / (float) ANIMATION_MS;
        t = MathHelper.clamp(t, 0f, 1f);
        return 1f - (1f - t) * (1f - t);
    }

    private int rows() {
        return Math.max(1, (entries.size() + PER_ROW - 1) / PER_ROW);
    }

    private int gridHeight() {
        return rows() * TILE_SIZE + (rows() - 1) * GAP;
    }

    private int gridTop() {
        return (height - gridHeight()) / 2;
    }

    private int rowWidth(int row) {
        int inRow = Math.min(PER_ROW, entries.size() - row * PER_ROW);
        return inRow * TILE_SIZE + (inRow - 1) * GAP;
    }

    private int tileX(int index) {
        int row = index / PER_ROW;
        return (width - rowWidth(row)) / 2 + (index % PER_ROW) * (TILE_SIZE + GAP);
    }

    private int tileY(int index) {
        return gridTop() + (index / PER_ROW) * (TILE_SIZE + GAP);
    }

    private boolean isOver(int index, int mouseX, int mouseY) {
        int x = tileX(index);
        int y = tileY(index) - HOVER_LIFT;
        return mouseX >= x && mouseX < x + TILE_SIZE && mouseY >= y && mouseY < y + TILE_SIZE + HOVER_LIFT;
    }
}
