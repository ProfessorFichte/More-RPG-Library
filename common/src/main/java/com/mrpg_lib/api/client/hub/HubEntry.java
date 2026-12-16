package com.mrpg_lib.api.client.hub;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * One tile in the RPG Hub. Build it with {@link #builder(Identifier)}
 * and hand it to {@link RpgHub#register(HubEntry)} during client init.
 */
public final class HubEntry {
    private final Identifier id;
    private final Text name;
    private final Text description;
    private final @Nullable Supplier<ItemStack> icon;
    private final @Nullable Identifier iconSprite;
    private final @Nullable String sortKey;
    private final BooleanSupplier visibleWhen;
    private final HubOpener opener;

    private HubEntry(Builder builder) {
        this.id = builder.id;
        this.name = builder.name != null ? builder.name : Text.literal(builder.id.toString());
        this.description = builder.description;
        this.icon = builder.icon;
        this.iconSprite = builder.iconSprite;
        this.sortKey = builder.sortKey;
        this.visibleWhen = builder.visibleWhen;
        this.opener = Objects.requireNonNull(builder.opener, "Hub entry " + builder.id + " needs a screen or an opener");
    }

    public static Builder builder(Identifier id) {
        return new Builder(id);
    }

    public Identifier id() {
        return id;
    }

    public Text name() {
        return name;
    }

    public @Nullable Text description() {
        return description;
    }

    public @Nullable Supplier<ItemStack> icon() {
        return icon;
    }

    public @Nullable Identifier iconSprite() {
        return iconSprite;
    }

    /** Sorting uses this key if set, otherwise the localized name. */
    public String sortKey() {
        return sortKey != null ? sortKey : name.getString();
    }

    public boolean isVisible() {
        return visibleWhen.getAsBoolean();
    }

    public HubOpener opener() {
        return opener;
    }

    public static final class Builder {
        private final Identifier id;
        private Text name;
        private Text description;
        private Supplier<ItemStack> icon;
        private Identifier iconSprite;
        private String sortKey;
        private BooleanSupplier visibleWhen = () -> true;
        private HubOpener opener;

        private Builder(Identifier id) {
            this.id = Objects.requireNonNull(id);
        }

        public Builder name(Text name) {
            this.name = name;
            return this;
        }

        public Builder description(Text description) {
            this.description = description;
            return this;
        }

        /** Called lazily on render, so items can be looked up safely. */
        public Builder icon(Supplier<ItemStack> icon) {
            this.icon = icon;
            return this;
        }

        /** A 16x16 sprite from the GUI atlas, used instead of an item. */
        public Builder iconSprite(Identifier sprite) {
            this.iconSprite = sprite;
            return this;
        }

        public Builder sortKey(String sortKey) {
            this.sortKey = sortKey;
            return this;
        }

        public Builder visibleWhen(BooleanSupplier visibleWhen) {
            this.visibleWhen = Objects.requireNonNull(visibleWhen);
            return this;
        }

        /** The factory gets the parent screen (the hub or null) and returns the window to open. */
        public Builder screen(Function<Screen, Screen> factory) {
            Objects.requireNonNull(factory);
            this.opener = (client, parent) -> client.setScreen(factory.apply(parent));
            return this;
        }

        public Builder opener(HubOpener opener) {
            this.opener = opener;
            return this;
        }

        public HubEntry build() {
            return new HubEntry(this);
        }
    }
}
