package com.mrpg_lib.api.client.hud;

import com.mrpg_lib.api.hud.Tracker;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

/**
 * Draws the tracker panels of one source instead of the built-in box.
 * Anchor, offset, size and the panel count still come from the player's settings,
 * the width limit does not apply because you decide the width yourself.
 */
public interface TrackerRenderer {
    int width(Tracker tracker, TextRenderer font);

    /** @param maxLines the player's line limit, show fewer lines if your panel is made for less */
    int height(Tracker tracker, int maxLines);

    /** Draw inside width and height, starting at x and y. The context is already moved and scaled. */
    void render(DrawContext context, TextRenderer font, Tracker tracker, int x, int y, int maxLines);
}
