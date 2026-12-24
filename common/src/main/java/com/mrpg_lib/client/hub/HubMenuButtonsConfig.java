package com.mrpg_lib.client.hub;

import com.mrpg_lib.config.HubClientConfig.MenuButton;
import me.shedaniel.clothconfig2.api.AbstractConfigListEntry;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.Function;

public final class HubMenuButtonsConfig {
    private static final Set<String> VANILLA_CATEGORIES = Set.of(KeyBinding.MOVEMENT_CATEGORY, KeyBinding.MISC_CATEGORY,
            KeyBinding.MULTIPLAYER_CATEGORY, KeyBinding.GAMEPLAY_CATEGORY, KeyBinding.INVENTORY_CATEGORY,
            KeyBinding.UI_CATEGORY, KeyBinding.CREATIVE_CATEGORY);
    private static final Set<String> VANILLA_MENUS = Set.of("key.advancements", "key.socialInteractions");

    private final Map<String, MenuButton> buttons = new LinkedHashMap<>();

    public HubMenuButtonsConfig() {
        for (MenuButton button : HubClient.config.value.menu_buttons) {
            if (button != null && button.key != null) {
                buttons.put(button.key, new MenuButton(button.key, button.name, button.description, button.icon));
            }
        }
    }

    public void addTo(ConfigCategory category, ConfigEntryBuilder entries, Function<String, Text> names) {
        category.addEntry(entries.startTextDescription(names.apply("hub_menu_buttons")).build());
        for (MenuButton button : List.copyOf(buttons.values())) {
            if (HubKeyPresser.find(button.key) == null) continue;
            List<AbstractConfigListEntry> fields = new ArrayList<>();
            fields.add(entries.startStrField(names.apply("hub_button_name"), orEmpty(button.name))
                    .setDefaultValue("").setSaveConsumer(value -> button.name = value).build());
            fields.add(entries.startStrField(names.apply("hub_button_description"), orEmpty(button.description))
                    .setDefaultValue("").setSaveConsumer(value -> button.description = value).build());
            fields.add(entries.startStrField(names.apply("hub_button_icon"), orEmpty(button.icon))
                    .setDefaultValue("").setTooltip(names.apply("hub_button_icon.tooltip"))
                    .setSaveConsumer(value -> button.icon = value).build());
            category.addEntry(entries.startSubCategory(Text.translatable(button.key), fields).build());
        }
        category.addEntry(entries.startTextDescription(names.apply("hub_add_buttons")).build());
        for (List<KeyBinding> bindings : bindingsByCategory().values()) {
            List<AbstractConfigListEntry> toggles = new ArrayList<>();
            for (KeyBinding binding : bindings) {
                String key = binding.getTranslationKey();
                toggles.add(entries.startBooleanToggle(Text.translatable(key), buttons.containsKey(key))
                        .setSaveConsumer(value -> toggle(key, value)).build());
            }
            category.addEntry(entries.startSubCategory(Text.translatable(bindings.get(0).getCategory()), toggles).build());
        }
    }

    public void save() {
        HubClient.config.value.menu_buttons = buttons.values().toArray(new MenuButton[0]);
    }

    private void toggle(String key, boolean shown) {
        if (shown) {
            buttons.putIfAbsent(key, new MenuButton(key, "", "", ""));
        } else {
            buttons.remove(key);
        }
    }

    private static Map<String, List<KeyBinding>> bindingsByCategory() {
        Map<String, List<KeyBinding>> result = new TreeMap<>();
        for (KeyBinding binding : MinecraftClient.getInstance().options.allKeys) {
            String key = binding.getTranslationKey();
            boolean vanilla = VANILLA_CATEGORIES.contains(binding.getCategory());
            if (key.equals(HubClient.KEY_OPEN) || vanilla && !VANILLA_MENUS.contains(key)) continue;
            result.computeIfAbsent(Text.translatable(binding.getCategory()).getString() + binding.getCategory(),
                    category -> new ArrayList<>()).add(binding);
        }
        return result;
    }

    private static String orEmpty(String text) {
        return text == null ? "" : text;
    }
}
