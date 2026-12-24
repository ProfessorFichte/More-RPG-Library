package com.mrpg_lib.api.hud;

import net.minecraft.item.ItemStack;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;

/**
 * Icon shown on the left of a badge or above a HUD text.
 * Use {@link #texture} for whole 16x16 textures (spell icons), {@link #sprite} for GUI atlas sprites
 * and {@link #effect} for status effects (drawn from the effect atlas, any resource pack size).
 */
public record BadgeIcon(Type type, ItemStack stack, @Nullable Identifier id) {
    public enum Type { NONE, ITEM, TEXTURE, SPRITE, EFFECT }

    public static final BadgeIcon NONE = new BadgeIcon(Type.NONE, ItemStack.EMPTY, null);

    public static BadgeIcon item(ItemStack stack) {
        return stack == null || stack.isEmpty() ? NONE : new BadgeIcon(Type.ITEM, stack.copy(), null);
    }

    public static BadgeIcon texture(Identifier texture) {
        return new BadgeIcon(Type.TEXTURE, ItemStack.EMPTY, texture);
    }

    public static BadgeIcon sprite(Identifier sprite) {
        return new BadgeIcon(Type.SPRITE, ItemStack.EMPTY, sprite);
    }

    public static BadgeIcon effect(Identifier effectId) {
        return new BadgeIcon(Type.EFFECT, ItemStack.EMPTY, effectId);
    }

    public static BadgeIcon none() {
        return NONE;
    }

    public boolean isNone() {
        return type == Type.NONE;
    }

    public void write(RegistryByteBuf buf) {
        buf.writeEnumConstant(type);
        switch (type) {
            case ITEM -> ItemStack.OPTIONAL_PACKET_CODEC.encode(buf, stack);
            case TEXTURE, SPRITE, EFFECT -> buf.writeIdentifier(id);
            default -> {
            }
        }
    }

    public static BadgeIcon read(RegistryByteBuf buf) {
        Type type = buf.readEnumConstant(Type.class);
        return switch (type) {
            case ITEM -> item(ItemStack.OPTIONAL_PACKET_CODEC.decode(buf));
            case TEXTURE -> texture(buf.readIdentifier());
            case SPRITE -> sprite(buf.readIdentifier());
            case EFFECT -> effect(buf.readIdentifier());
            default -> NONE;
        };
    }
}
