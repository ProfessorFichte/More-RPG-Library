package com.mrpg_lib.api.hud;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.sound.SoundEvent;
import net.minecraft.text.Text;
import net.minecraft.text.TextCodecs;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;

/**
 * A big animated message on the HUD, like a boss name or a "Level Up!".
 * Build it with {@link #builder}, show it with RpgHud.showText on the client
 * or {@link RpgHudServer#sendText} from the server.
 *
 * @param anchor null uses the position the player picked in the layout screen
 */
public record HudText(
        Identifier source,
        Text message,
        Identifier enter,
        Identifier exit,
        int color,
        int endColor,
        boolean shadow,
        boolean outline,
        int outlineColor,
        @Nullable HudAnchor anchor,
        int offsetX,
        int offsetY,
        float scale,
        Align align,
        int wrapWidth,
        int enterTicks,
        int holdTicks,
        int exitTicks,
        int priority,
        BadgeIcon icon,
        int iconSize,
        @Nullable Identifier sound,
        float soundVolume,
        float soundPitch
) {
    public enum Align { LEFT, CENTER, RIGHT }

    /** No gradient. */
    public static final int NO_COLOR = -1;

    public static Builder builder(Identifier source, Text message) {
        return new Builder(source, message);
    }

    public int totalTicks() {
        return enterTicks + holdTicks + exitTicks;
    }

    public Builder toBuilder() {
        Builder b = new Builder(source, message);
        b.enter = enter;
        b.exit = exit;
        b.color = color;
        b.endColor = endColor;
        b.shadow = shadow;
        b.outline = outline;
        b.outlineColor = outlineColor;
        b.anchor = anchor;
        b.offsetX = offsetX;
        b.offsetY = offsetY;
        b.scale = scale;
        b.align = align;
        b.wrapWidth = wrapWidth;
        b.enterTicks = enterTicks;
        b.holdTicks = holdTicks;
        b.exitTicks = exitTicks;
        b.priority = priority;
        b.icon = icon;
        b.iconSize = iconSize;
        b.sound = sound;
        b.soundVolume = soundVolume;
        b.soundPitch = soundPitch;
        return b;
    }

    public void write(RegistryByteBuf buf) {
        buf.writeIdentifier(source);
        TextCodecs.REGISTRY_PACKET_CODEC.encode(buf, message);
        buf.writeIdentifier(enter);
        buf.writeIdentifier(exit);
        buf.writeInt(color);
        buf.writeInt(endColor);
        buf.writeBoolean(shadow);
        buf.writeBoolean(outline);
        buf.writeInt(outlineColor);
        buf.writeBoolean(anchor != null);
        if (anchor != null) {
            buf.writeEnumConstant(anchor);
        }
        buf.writeVarInt(offsetX);
        buf.writeVarInt(offsetY);
        buf.writeFloat(scale);
        buf.writeEnumConstant(align);
        buf.writeVarInt(wrapWidth);
        buf.writeVarInt(enterTicks);
        buf.writeVarInt(holdTicks);
        buf.writeVarInt(exitTicks);
        buf.writeVarInt(priority);
        icon.write(buf);
        buf.writeVarInt(iconSize);
        buf.writeBoolean(sound != null);
        if (sound != null) {
            buf.writeIdentifier(sound);
        }
        buf.writeFloat(soundVolume);
        buf.writeFloat(soundPitch);
    }

    public static HudText read(RegistryByteBuf buf) {
        Builder b = new Builder(buf.readIdentifier(), TextCodecs.REGISTRY_PACKET_CODEC.decode(buf));
        b.enter = buf.readIdentifier();
        b.exit = buf.readIdentifier();
        b.color = buf.readInt();
        b.endColor = buf.readInt();
        b.shadow = buf.readBoolean();
        b.outline = buf.readBoolean();
        b.outlineColor = buf.readInt();
        b.anchor = buf.readBoolean() ? buf.readEnumConstant(HudAnchor.class) : null;
        b.offsetX = buf.readVarInt();
        b.offsetY = buf.readVarInt();
        b.scale = buf.readFloat();
        b.align = buf.readEnumConstant(Align.class);
        b.wrapWidth = buf.readVarInt();
        b.enterTicks = buf.readVarInt();
        b.holdTicks = buf.readVarInt();
        b.exitTicks = buf.readVarInt();
        b.priority = buf.readVarInt();
        b.icon = BadgeIcon.read(buf);
        b.iconSize = buf.readVarInt();
        b.sound = buf.readBoolean() ? buf.readIdentifier() : null;
        b.soundVolume = buf.readFloat();
        b.soundPitch = buf.readFloat();
        return b.build();
    }

    public static final class Builder {
        private final Identifier source;
        private final Text message;
        private Identifier enter = HudPresets.FADE;
        private Identifier exit = HudPresets.FADE_OUT;
        private int color = 0xFFFFFF;
        private int endColor = NO_COLOR;
        private boolean shadow = true;
        private boolean outline = false;
        private int outlineColor = 0x000000;
        private @Nullable HudAnchor anchor;
        private int offsetX;
        private int offsetY;
        private float scale = 2f;
        private Align align = Align.CENTER;
        private int wrapWidth;
        private int enterTicks = 10;
        private int holdTicks = 50;
        private int exitTicks = 10;
        private int priority;
        private BadgeIcon icon = BadgeIcon.NONE;
        private int iconSize = 32;
        private @Nullable Identifier sound;
        private float soundVolume = 1f;
        private float soundPitch = 1f;

        private Builder(Identifier source, Text message) {
            this.source = source;
            this.message = message;
        }

        /** Enter and exit animation, see {@link HudPresets}. */
        public Builder animation(Identifier enter, Identifier exit) {
            this.enter = enter;
            this.exit = exit;
            return this;
        }

        public Builder enter(Identifier enter) {
            this.enter = enter;
            return this;
        }

        public Builder exit(Identifier exit) {
            this.exit = exit;
            return this;
        }

        /** RGB color for parts of the message without an own color. */
        public Builder color(int rgb) {
            this.color = rgb & 0xFFFFFF;
            return this;
        }

        /** Fades the color from {@link #color} to this one over the letters. */
        public Builder gradient(int startRgb, int endRgb) {
            this.color = startRgb & 0xFFFFFF;
            this.endColor = endRgb & 0xFFFFFF;
            return this;
        }

        public Builder shadow(boolean shadow) {
            this.shadow = shadow;
            return this;
        }

        public Builder outline(int rgb) {
            this.outline = true;
            this.outlineColor = rgb & 0xFFFFFF;
            return this;
        }

        /** Fixed position. Without it the text goes where the player placed the text area. */
        public Builder position(HudAnchor anchor, int offsetX, int offsetY) {
            this.anchor = anchor;
            this.offsetX = offsetX;
            this.offsetY = offsetY;
            return this;
        }

        public Builder scale(float scale) {
            this.scale = Math.max(0.25f, scale);
            return this;
        }

        public Builder align(Align align) {
            this.align = align;
            return this;
        }

        /** Wraps lines longer than this many pixels (before scaling). 0 keeps one line. */
        public Builder wrap(int width) {
            this.wrapWidth = Math.max(0, width);
            return this;
        }

        public Builder timing(int enterTicks, int holdTicks, int exitTicks) {
            this.enterTicks = Math.max(0, enterTicks);
            this.holdTicks = Math.max(0, holdTicks);
            this.exitTicks = Math.max(0, exitTicks);
            return this;
        }

        /** Higher priority replaces a running text right away, lower waits in line. */
        public Builder priority(int priority) {
            this.priority = priority;
            return this;
        }

        public Builder icon(BadgeIcon icon, int size) {
            this.icon = icon == null ? BadgeIcon.NONE : icon;
            this.iconSize = Math.max(8, size);
            return this;
        }

        public Builder sound(SoundEvent sound) {
            return sound(sound, 1f, 1f);
        }

        public Builder sound(SoundEvent sound, float volume, float pitch) {
            this.sound = sound == null ? null : sound.getId();
            this.soundVolume = volume;
            this.soundPitch = pitch;
            return this;
        }

        public HudText build() {
            return new HudText(source, message, enter, exit, color, endColor, shadow, outline, outlineColor,
                    anchor, offsetX, offsetY, scale, align, wrapWidth, enterTicks, holdTicks, exitTicks,
                    priority, icon, iconSize, sound, soundVolume, soundPitch);
        }
    }
}
