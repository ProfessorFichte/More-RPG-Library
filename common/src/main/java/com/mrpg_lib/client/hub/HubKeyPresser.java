package com.mrpg_lib.client.hub;

import com.mrpg_lib.mixin.KeyBindingAccessor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.DeathScreen;
import net.minecraft.client.option.KeyBinding;
import org.jetbrains.annotations.Nullable;

final class HubKeyPresser {
    private static final int HOLD_TICKS = 2;
    private static final int SCREEN_WAIT_TICKS = 20;

    private static @Nullable KeyBinding held;
    private static int holdTicks;
    private static int waitTicks;
    private static boolean windowOpen;
    private static boolean returnToHub;

    private HubKeyPresser() {
    }

    static @Nullable KeyBinding find(String translationKey) {
        for (KeyBinding binding : MinecraftClient.getInstance().options.allKeys) {
            if (binding.getTranslationKey().equals(translationKey)) return binding;
        }
        return null;
    }

    static void press(MinecraftClient client, KeyBinding binding, boolean returnAfterwards) {
        release();
        // Closing a screen resets all key presses, so this has to come first.
        client.setScreen(null);
        var accessor = (KeyBindingAccessor) binding;
        accessor.mrpg$setTimesPressed(accessor.mrpg$getTimesPressed() + 1);
        binding.setPressed(true);
        held = binding;
        holdTicks = HOLD_TICKS;
        waitTicks = SCREEN_WAIT_TICKS;
        windowOpen = false;
        returnToHub = returnAfterwards;
    }

    /** Returns true while a window opened by a pressed key is on screen. */
    static boolean tick(MinecraftClient client) {
        if (held != null && --holdTicks <= 0) release();
        if (client.player == null || client.currentScreen instanceof DeathScreen) {
            forget();
            return false;
        }
        if (client.currentScreen != null) {
            if (waitTicks > 0) {
                waitTicks = 0;
                windowOpen = true;
            }
            return windowOpen;
        }
        if (waitTicks > 0) waitTicks--;
        if (windowOpen) {
            windowOpen = false;
            if (returnToHub) HubClient.openHub();
        }
        return false;
    }

    static void forget() {
        waitTicks = 0;
        windowOpen = false;
    }

    private static void release() {
        if (held != null) held.setPressed(false);
        held = null;
    }
}
