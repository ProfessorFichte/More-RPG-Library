package com.mrpg_lib.api.hud;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.text.Text;
import net.minecraft.text.TextCodecs;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;

/**
 * A small box in the badge stack: icon, title, a value on the right and an optional progress bar.
 * Pushing a badge with the same source and merge key updates the one already on screen.
 *
 * @param progress 0..1, or below 0 for no bar
 * @param durationTicks how long it stays fully visible, 0 uses the player's setting
 * @param texture own nine-slice sprite, null looks for {@code <source namespace>:hud/badge}
 */
public record Badge(
        Identifier source,
        String mergeKey,
        BadgeIcon icon,
        Text title,
        @Nullable Text value,
        float progress,
        int color,
        @Nullable Text effectLine,
        boolean levelUp,
        int priority,
        int durationTicks,
        @Nullable Identifier texture
) {
    public static final float NO_PROGRESS = -1f;

    public static Builder builder(Identifier source, String mergeKey) {
        return new Builder(source, mergeKey);
    }

    public boolean hasProgress() {
        return progress >= 0f;
    }

    public boolean sameSlot(Badge other) {
        return source.equals(other.source) && mergeKey.equals(other.mergeKey);
    }

    public void write(RegistryByteBuf buf) {
        buf.writeIdentifier(source);
        buf.writeString(mergeKey);
        icon.write(buf);
        TextCodecs.REGISTRY_PACKET_CODEC.encode(buf, title);
        writeOptional(buf, value);
        buf.writeFloat(progress);
        buf.writeInt(color);
        writeOptional(buf, effectLine);
        buf.writeBoolean(levelUp);
        buf.writeVarInt(priority);
        buf.writeVarInt(durationTicks);
        buf.writeBoolean(texture != null);
        if (texture != null) {
            buf.writeIdentifier(texture);
        }
    }

    public static Badge read(RegistryByteBuf buf) {
        Builder b = new Builder(buf.readIdentifier(), buf.readString());
        b.icon = BadgeIcon.read(buf);
        b.title = TextCodecs.REGISTRY_PACKET_CODEC.decode(buf);
        b.value = readOptional(buf);
        b.progress = buf.readFloat();
        b.color = buf.readInt();
        b.effectLine = readOptional(buf);
        b.levelUp = buf.readBoolean();
        b.priority = buf.readVarInt();
        b.durationTicks = buf.readVarInt();
        b.texture = buf.readBoolean() ? buf.readIdentifier() : null;
        return b.build();
    }

    private static void writeOptional(RegistryByteBuf buf, @Nullable Text text) {
        buf.writeBoolean(text != null);
        if (text != null) {
            TextCodecs.REGISTRY_PACKET_CODEC.encode(buf, text);
        }
    }

    private static @Nullable Text readOptional(RegistryByteBuf buf) {
        return buf.readBoolean() ? TextCodecs.REGISTRY_PACKET_CODEC.decode(buf) : null;
    }

    public static final class Builder {
        private final Identifier source;
        private final String mergeKey;
        private BadgeIcon icon = BadgeIcon.NONE;
        private Text title = Text.empty();
        private @Nullable Text value;
        private float progress = NO_PROGRESS;
        private int color = 0xFFFFFF;
        private @Nullable Text effectLine;
        private boolean levelUp;
        private int priority;
        private int durationTicks;
        private @Nullable Identifier texture;

        private Builder(Identifier source, String mergeKey) {
            this.source = source;
            this.mergeKey = mergeKey;
        }

        public Builder icon(BadgeIcon icon) {
            this.icon = icon == null ? BadgeIcon.NONE : icon;
            return this;
        }

        public Builder title(Text title) {
            this.title = title;
            return this;
        }

        /** Short text on the right, like "Lv 7". */
        public Builder value(@Nullable Text value) {
            this.value = value;
            return this;
        }

        public Builder progress(float progress) {
            this.progress = Math.max(0f, Math.min(1f, progress));
            return this;
        }

        /** Tint of the progress bar fill, white keeps the colors of your own {@code hud/bar_fill} sprite. */
        public Builder color(int rgb) {
            this.color = rgb & 0xFFFFFF;
            return this;
        }

        /** Extra line under the title, the badge grows to fit it. */
        public Builder effectLine(@Nullable Text line) {
            this.effectLine = line;
            return this;
        }

        /** Paints the value yellow and adds an animated "Level Up!" line. */
        public Builder levelUp(boolean levelUp) {
            this.levelUp = levelUp;
            return this;
        }

        /** When the stack is full, the badge with the lowest priority goes first. */
        public Builder priority(int priority) {
            this.priority = priority;
            return this;
        }

        public Builder duration(int ticks) {
            this.durationTicks = Math.max(0, ticks);
            return this;
        }

        public Builder texture(@Nullable Identifier sprite) {
            this.texture = sprite;
            return this;
        }

        public Badge build() {
            return new Badge(source, mergeKey, icon, title, value, progress, color, effectLine, levelUp,
                    priority, durationTicks, texture);
        }
    }
}
