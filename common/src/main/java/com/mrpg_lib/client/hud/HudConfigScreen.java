package com.mrpg_lib.client.hud;

import com.mrpg_lib.MRPGCMod;
import com.mrpg_lib.client.hub.HubClient;
import com.mrpg_lib.client.hub.HubMenuButtonsConfig;
import com.mrpg_lib.config.HubClientConfig;
import com.mrpg_lib.config.HudClientConfig;
import me.shedaniel.clothconfig2.api.AbstractConfigListEntry;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.function.Consumer;

public final class HudConfigScreen {
    private static final String KEY = "hud." + MRPGCMod.MOD_ID + ".config.";

    private HudConfigScreen() {
    }

    public static Screen create(@Nullable Screen parent) {
        HudClientConfig config = HudClient.config.value;
        HudClientConfig defaults = new HudClientConfig();
        HubMenuButtonsConfig menuButtons = new HubMenuButtonsConfig();
        ConfigBuilder builder = ConfigBuilder.create()
                .setParentScreen(parent)
                .setTitle(Text.translatable(KEY + "title"))
                .setSavingRunnable(() -> {
                    HudClient.sanitize();
                    HudClient.config.save();
                    menuButtons.save();
                    HubClient.config.save();
                });
        ConfigEntryBuilder entries = builder.entryBuilder();
        ConfigCategory general = builder.getOrCreateCategory(Text.translatable(KEY + "category.hud"));

        general.addEntry(new HudLayoutEntry(name("move"), parent));
        general.addEntry(scale(entries, "badge_scale", config.badge_scale, value -> config.badge_scale = value));
        general.addEntry(scale(entries, "text_scale", config.text_scale, value -> config.text_scale = value));
        general.addEntry(scale(entries, "tracker_scale", config.tracker_scale, value -> config.tracker_scale = value));
        general.addEntry(entries.startBooleanToggle(name("badges_enabled"), config.badges_enabled)
                .setDefaultValue(defaults.badges_enabled).setSaveConsumer(value -> config.badges_enabled = value).build());
        general.addEntry(entries.startBooleanToggle(name("hud_text_enabled"), config.hud_text_enabled)
                .setDefaultValue(defaults.hud_text_enabled).setSaveConsumer(value -> config.hud_text_enabled = value).build());
        general.addEntry(entries.startBooleanToggle(name("animations"), config.animations)
                .setDefaultValue(defaults.animations).setSaveConsumer(value -> config.animations = value).build());
        general.addEntry(entries.startIntField(name("max_badges"), config.max_badges)
                .setDefaultValue(defaults.max_badges).setMin(1).setMax(10).setSaveConsumer(value -> config.max_badges = value).build());
        general.addEntry(entries.startIntField(name("badge_duration_ticks"), config.badge_duration_ticks)
                .setDefaultValue(defaults.badge_duration_ticks).setMin(0).setSaveConsumer(value -> config.badge_duration_ticks = value).build());
        general.addEntry(entries.startIntField(name("fade_ticks"), config.fade_ticks)
                .setDefaultValue(defaults.fade_ticks).setMin(1).setSaveConsumer(value -> config.fade_ticks = value).build());

        general.addEntry(entries.startStrList(name("disabled_badge_sources"), Arrays.asList(config.disabled_badge_sources))
                .setDefaultValue(Arrays.asList(defaults.disabled_badge_sources))
                .setSaveConsumer(value -> config.disabled_badge_sources = value.toArray(new String[0])).build());
        general.addEntry(entries.startStrList(name("disabled_text_sources"), Arrays.asList(config.disabled_text_sources))
                .setDefaultValue(Arrays.asList(defaults.disabled_text_sources))
                .setSaveConsumer(value -> config.disabled_text_sources = value.toArray(new String[0])).build());

        ConfigCategory tracker = builder.getOrCreateCategory(Text.translatable(KEY + "category.tracker"));
        tracker.addEntry(entries.startBooleanToggle(name("tracker_enabled"), config.tracker_enabled)
                .setDefaultValue(defaults.tracker_enabled).setSaveConsumer(value -> config.tracker_enabled = value).build());
        tracker.addEntry(entries.startIntField(name("tracker_width"), config.tracker_width)
                .setDefaultValue(defaults.tracker_width).setMin(80).setMax(300).setSaveConsumer(value -> config.tracker_width = value).build());
        tracker.addEntry(entries.startIntField(name("tracker_max_lines"), config.tracker_max_lines)
                .setDefaultValue(defaults.tracker_max_lines).setMin(1).setMax(12).setSaveConsumer(value -> config.tracker_max_lines = value).build());
        tracker.addEntry(entries.startIntField(name("tracker_max"), config.tracker_max)
                .setDefaultValue(defaults.tracker_max).setMin(1).setMax(4).setSaveConsumer(value -> config.tracker_max = value).build());
        tracker.addEntry(entries.startBooleanToggle(name("tracker_hide_in_chat"), config.tracker_hide_in_chat)
                .setDefaultValue(defaults.tracker_hide_in_chat).setSaveConsumer(value -> config.tracker_hide_in_chat = value).build());
        tracker.addEntry(entries.startStrList(name("disabled_tracker_sources"), Arrays.asList(config.disabled_tracker_sources))
                .setDefaultValue(Arrays.asList(defaults.disabled_tracker_sources))
                .setSaveConsumer(value -> config.disabled_tracker_sources = value.toArray(new String[0])).build());

        HubClientConfig hub = HubClient.config.value;
        HubClientConfig hubDefaults = new HubClientConfig();
        ConfigCategory hubCategory = builder.getOrCreateCategory(Text.translatable(KEY + "category.hub"));
        hubCategory.addEntry(entries.startBooleanToggle(name("hub_enabled"), hub.enabled)
                .setDefaultValue(hubDefaults.enabled).requireRestart().setSaveConsumer(value -> hub.enabled = value).build());
        hubCategory.addEntry(entries.startBooleanToggle(name("hub_pause_game"), hub.pause_game)
                .setDefaultValue(hubDefaults.pause_game).setSaveConsumer(value -> hub.pause_game = value).build());
        hubCategory.addEntry(entries.startBooleanToggle(name("hub_return_to_hub"), hub.return_to_hub)
                .setDefaultValue(hubDefaults.return_to_hub).setSaveConsumer(value -> hub.return_to_hub = value).build());
        hubCategory.addEntry(entries.startBooleanToggle(name("hub_number_keys"), hub.number_keys)
                .setDefaultValue(hubDefaults.number_keys).setSaveConsumer(value -> hub.number_keys = value).build());
        hubCategory.addEntry(entries.startBooleanToggle(name("hub_click_sound"), hub.click_sound)
                .setDefaultValue(hubDefaults.click_sound).setSaveConsumer(value -> hub.click_sound = value).build());
        hubCategory.addEntry(entries.startBooleanToggle(name("hub_animate"), hub.animate)
                .setDefaultValue(hubDefaults.animate).setSaveConsumer(value -> hub.animate = value).build());
        hubCategory.addEntry(entries.startBooleanToggle(name("hub_open_single_entry_directly"), hub.open_single_entry_directly)
                .setDefaultValue(hubDefaults.open_single_entry_directly).setSaveConsumer(value -> hub.open_single_entry_directly = value).build());
        hubCategory.addEntry(entries.startStrList(name("hub_hidden_entries"), Arrays.asList(hub.hidden_entries))
                .setDefaultValue(Arrays.asList(hubDefaults.hidden_entries))
                .setSaveConsumer(value -> hub.hidden_entries = value.toArray(new String[0])).build());
        menuButtons.addTo(hubCategory, entries, HudConfigScreen::name);
        return builder.build();
    }

    private static AbstractConfigListEntry<?> scale(ConfigEntryBuilder entries, String field, float current, Consumer<Float> save) {
        return entries.startIntSlider(name(field), Math.round(current * 100), Math.round(HudClient.MIN_SCALE * 100), Math.round(HudClient.MAX_SCALE * 100))
                .setDefaultValue(100).setTextGetter(value -> Text.literal(value + "%"))
                .setSaveConsumer(value -> save.accept(value / 100F)).build();
    }

    private static Text name(String field) {
        return Text.translatable(KEY + field);
    }
}
