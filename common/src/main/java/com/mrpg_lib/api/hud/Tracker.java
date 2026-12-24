package com.mrpg_lib.api.hud;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.text.Text;
import net.minecraft.text.TextCodecs;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * A panel that stays on screen until it is cleared, for example a tracked quest with its tasks.
 * Pushing a tracker with the same source and key replaces the one already shown.
 *
 * @param key the slot inside your source, one panel per source and key
 * @param color accent color of the stripe on the left
 * @param priority higher priority is shown first when more panels exist than the player allows
 * @param texture own nine-slice sprite, null looks for {@code <source namespace>:hud/tracker}
 */
public record Tracker(
        Identifier source,
        String key,
        Text title,
        @Nullable Text subtitle,
        List<TrackerLine> lines,
        int color,
        int priority,
        @Nullable Identifier texture
) {
    public static Builder builder(Identifier source, String key) {
        return new Builder(source, key);
    }

    public boolean sameSlot(Tracker other) {
        return source.equals(other.source) && key.equals(other.key);
    }

    public void write(RegistryByteBuf buf) {
        buf.writeIdentifier(source);
        buf.writeString(key);
        TextCodecs.REGISTRY_PACKET_CODEC.encode(buf, title);
        buf.writeBoolean(subtitle != null);
        if (subtitle != null) {
            TextCodecs.REGISTRY_PACKET_CODEC.encode(buf, subtitle);
        }
        buf.writeVarInt(lines.size());
        for (TrackerLine line : lines) {
            line.write(buf);
        }
        buf.writeInt(color);
        buf.writeVarInt(priority);
        buf.writeBoolean(texture != null);
        if (texture != null) {
            buf.writeIdentifier(texture);
        }
    }

    public static Tracker read(RegistryByteBuf buf) {
        Builder b = new Builder(buf.readIdentifier(), buf.readString());
        b.title = TextCodecs.REGISTRY_PACKET_CODEC.decode(buf);
        b.subtitle = buf.readBoolean() ? TextCodecs.REGISTRY_PACKET_CODEC.decode(buf) : null;
        int count = buf.readVarInt();
        for (int i = 0; i < count; i++) {
            b.lines.add(TrackerLine.read(buf));
        }
        b.color = buf.readInt();
        b.priority = buf.readVarInt();
        b.texture = buf.readBoolean() ? buf.readIdentifier() : null;
        return b.build();
    }

    public static final class Builder {
        private final Identifier source;
        private final String key;
        private Text title = Text.empty();
        private @Nullable Text subtitle;
        private final List<TrackerLine> lines = new ArrayList<>();
        private int color = 0xFFFFFF;
        private int priority;
        private @Nullable Identifier texture;

        private Builder(Identifier source, String key) {
            this.source = source;
            this.key = key;
        }

        public Builder title(Text title) {
            this.title = title;
            return this;
        }

        public Builder subtitle(@Nullable Text subtitle) {
            this.subtitle = subtitle;
            return this;
        }

        public Builder line(TrackerLine line) {
            this.lines.add(line);
            return this;
        }

        public Builder lines(List<TrackerLine> lines) {
            this.lines.addAll(lines);
            return this;
        }

        public Builder color(int rgb) {
            this.color = rgb & 0xFFFFFF;
            return this;
        }

        public Builder priority(int priority) {
            this.priority = priority;
            return this;
        }

        public Builder texture(@Nullable Identifier sprite) {
            this.texture = sprite;
            return this;
        }

        public Tracker build() {
            return new Tracker(source, key, title, subtitle, List.copyOf(lines), color, priority, texture);
        }
    }
}
