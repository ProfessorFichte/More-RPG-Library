package com.mrpg_lib.api.hud;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.text.Text;
import net.minecraft.text.TextCodecs;
import org.jetbrains.annotations.Nullable;

/**
 * One row of a {@link Tracker}. With max above 0 the right side shows "current/max" on its own,
 * otherwise it shows value. A done row is dimmed green and gets a check mark.
 *
 * @param value free text for the right side when max is 0
 */
public record TrackerLine(BadgeIcon icon, Text text, int current, int max, boolean done, @Nullable Text value) {
    public static TrackerLine of(BadgeIcon icon, Text text) {
        return new TrackerLine(icon == null ? BadgeIcon.NONE : icon, text, 0, 0, false, null);
    }

    public static TrackerLine counted(BadgeIcon icon, Text text, int current, int max) {
        return new TrackerLine(icon == null ? BadgeIcon.NONE : icon, text, current, max, max > 0 && current >= max, null);
    }

    public TrackerLine withDone(boolean done) {
        return new TrackerLine(icon, text, current, max, done, value);
    }

    public TrackerLine withValue(@Nullable Text value) {
        return new TrackerLine(icon, text, current, max, done, value);
    }

    public void write(RegistryByteBuf buf) {
        icon.write(buf);
        TextCodecs.REGISTRY_PACKET_CODEC.encode(buf, text);
        buf.writeVarInt(current);
        buf.writeVarInt(max);
        buf.writeBoolean(done);
        buf.writeBoolean(value != null);
        if (value != null) {
            TextCodecs.REGISTRY_PACKET_CODEC.encode(buf, value);
        }
    }

    public static TrackerLine read(RegistryByteBuf buf) {
        BadgeIcon icon = BadgeIcon.read(buf);
        Text text = TextCodecs.REGISTRY_PACKET_CODEC.decode(buf);
        int current = buf.readVarInt();
        int max = buf.readVarInt();
        boolean done = buf.readBoolean();
        Text value = buf.readBoolean() ? TextCodecs.REGISTRY_PACKET_CODEC.decode(buf) : null;
        return new TrackerLine(icon, text, current, max, done, value);
    }
}
