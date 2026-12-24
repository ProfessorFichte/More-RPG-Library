package com.mrpg_lib.client.hud;

import me.shedaniel.clothconfig2.gui.entries.TooltipListEntry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.Selectable;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

final class HudLayoutEntry extends TooltipListEntry<Object> {
    private static final int BUTTON_WIDTH = 150;

    private final ButtonWidget button;

    HudLayoutEntry(Text label, @Nullable Screen parent) {
        super(label, null);
        button = ButtonWidget.builder(label, b -> open(parent)).size(BUTTON_WIDTH, 20).build();
    }

    private void open(@Nullable Screen parent) {
        // Rebuilds the config screen afterwards, its entries would otherwise save the old positions and sizes again.
        getConfigScreen().saveAll(false);
        MinecraftClient.getInstance().setScreen(new HudLayoutScreen(() -> HudConfigScreen.create(parent)));
    }

    @Override
    public void render(DrawContext context, int index, int y, int x, int entryWidth, int entryHeight, int mouseX, int mouseY,
                       boolean isHovered, float delta) {
        super.render(context, index, y, x, entryWidth, entryHeight, mouseX, mouseY, isHovered, delta);
        button.setPosition(x + (entryWidth - BUTTON_WIDTH) / 2, y);
        button.render(context, mouseX, mouseY, delta);
    }

    @Override
    public Object getValue() {
        return null;
    }

    @Override
    public Optional<Object> getDefaultValue() {
        return Optional.empty();
    }

    @Override
    public List<? extends Element> children() {
        return List.of(button);
    }

    @Override
    public List<? extends Selectable> narratables() {
        return List.of(button);
    }
}
