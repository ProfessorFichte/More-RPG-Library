package com.mrpg_lib.client.hub;

import com.mrpg_lib.MRPGCMod;
import com.mrpg_lib.api.client.hub.HubEntry;
import com.mrpg_lib.api.client.hub.RpgHub;
import com.mrpg_lib.config.HubClientConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.ParentElement;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.tiny_config.ConfigManager;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Stream;

public final class HubClient {
    public static final String KEY_OPEN = "key." + MRPGCMod.MOD_ID + ".open_hub";
    public static final String KEY_CATEGORY = "key.categories." + MRPGCMod.MOD_ID;

    public static final ConfigManager<HubClientConfig> config = new ConfigManager<>("hub_client", new HubClientConfig())
            .builder()
            .setDirectory(MRPGCMod.MOD_ID)
            .sanitize(true)
            .build();

    private static @Nullable KeyBinding openKey;
    private static boolean sessionActive;

    private HubClient() {
    }

    public static void init() {
        config.refresh();
        config.save();
    }

    /** The key only exists while the hub is on, because even an unregistered binding would block K for other mods. */
    public static void registerKey(Consumer<KeyBinding> registrar) {
        config.refresh();
        if (!config.value.enabled) return;
        openKey = new KeyBinding(KEY_OPEN, InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_K, KEY_CATEGORY);
        registrar.accept(openKey);
    }

    static boolean isOpenKey(int keyCode, int scanCode) {
        return openKey != null && !openKey.isUnbound() && openKey.matchesKey(keyCode, scanCode);
    }

    public static void pressKey(MinecraftClient client, String translationKey, boolean returnToHub) {
        KeyBinding binding = HubKeyPresser.find(translationKey);
        if (binding != null) HubKeyPresser.press(client, binding, returnToHub);
    }

    public static void tick(MinecraftClient client) {
        if (HubKeyPresser.tick(client)) {
            sessionActive = true;
        } else if (client.currentScreen == null) {
            sessionActive = false;
        }
        while (openKey != null && openKey.wasPressed()) {
            if (client.currentScreen == null && client.player != null) {
                openHub();
            }
        }
    }

    public static void openHub() {
        var client = MinecraftClient.getInstance();
        if (!config.value.enabled || client.player == null) return;
        var entries = visibleEntries();
        sessionActive = true;
        if (config.value.open_single_entry_directly && entries.size() == 1) {
            entries.get(0).opener().open(client, null);
            return;
        }
        client.setScreen(new HubScreen(entries));
    }

    public static List<HubEntry> visibleEntries() {
        var hidden = Arrays.asList(config.value.hidden_entries);
        return Stream.concat(RpgHub.entries().stream(), HubMenuButtons.entries().stream())
                .filter(entry -> !hidden.contains(entry.id().toString()))
                .filter(HubEntry::isVisible)
                .sorted(Comparator.comparing((HubEntry entry) -> entry.sortKey().toLowerCase())
                        .thenComparing(entry -> entry.id().toString()))
                .toList();
    }

    public static boolean isSessionActive() {
        return sessionActive;
    }

    public static @Nullable Screen currentHubScreen() {
        var screen = MinecraftClient.getInstance().currentScreen;
        return screen instanceof HubScreen ? screen : null;
    }

    /**
     * Called before a screen handles a key press. Returns true if the key was used to
     * close the whole hub session, so the screen itself should not see it.
     */
    public static boolean onScreenKey(Screen screen, int keyCode, int scanCode) {
        if (!sessionActive || !isOpenKey(keyCode, scanCode)) return false;
        if (isTyping(screen.getFocused())) return false;
        sessionActive = false;
        HubKeyPresser.forget();
        MinecraftClient.getInstance().setScreen(null);
        return true;
    }

    private static boolean isTyping(@Nullable Element focused) {
        for (int depth = 0; focused != null && depth < 8; depth++) {
            if (focused instanceof TextFieldWidget field) return field.isActive();
            if (!(focused instanceof ParentElement parent)) return false;
            focused = parent.getFocused();
        }
        return false;
    }
}
