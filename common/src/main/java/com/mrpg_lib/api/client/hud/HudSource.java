package com.mrpg_lib.api.client.hud;

import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;

import java.util.function.BooleanSupplier;

/**
 * A mod that shows HUD texts, badges or tracker panels. Registering one is optional,
 * but it lets the player see your mod in the settings and lets you hook your own on/off switches in.
 */
public record HudSource(Identifier id, Text name, BooleanSupplier badgesWhen, BooleanSupplier textWhen,
                        BooleanSupplier trackerWhen, @Nullable TrackerRenderer trackerRenderer) {
    public static Builder builder(Identifier id) {
        return new Builder(id);
    }

    public static final class Builder {
        private final Identifier id;
        private Text name;
        private BooleanSupplier badgesWhen = () -> true;
        private BooleanSupplier textWhen = () -> true;
        private BooleanSupplier trackerWhen = () -> true;
        private @Nullable TrackerRenderer trackerRenderer;

        private Builder(Identifier id) {
            this.id = id;
            this.name = Text.literal(id.getNamespace());
        }

        public Builder name(Text name) {
            this.name = name;
            return this;
        }

        /** Your own config switch for badges. Checked every time a badge is shown. */
        public Builder badgesWhen(BooleanSupplier enabled) {
            this.badgesWhen = enabled;
            return this;
        }

        /** Your own config switch for HUD texts. */
        public Builder textWhen(BooleanSupplier enabled) {
            this.textWhen = enabled;
            return this;
        }

        public Builder trackerWhen(BooleanSupplier enabled) {
            this.trackerWhen = enabled;
            return this;
        }

        /** Draws your tracker panels yourself, null keeps the built-in box. */
        public Builder trackerRenderer(@Nullable TrackerRenderer renderer) {
            this.trackerRenderer = renderer;
            return this;
        }

        public HudSource build() {
            return new HudSource(id, name, badgesWhen, textWhen, trackerWhen, trackerRenderer);
        }
    }
}
