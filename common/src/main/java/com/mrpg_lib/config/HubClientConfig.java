package com.mrpg_lib.config;

public class HubClientConfig {
    public boolean enabled = false;
    public boolean pause_game = false;
    public boolean return_to_hub = true;
    public boolean number_keys = true;
    public boolean click_sound = true;
    public boolean animate = true;
    public String[] hidden_entries = new String[]{};
    public boolean open_single_entry_directly = false;
    public MenuButton[] menu_buttons = new MenuButton[]{
            new MenuButton("key.puffish_skills.open", "", "", "minecraft:experience_bottle")
    };

    /** A hub tile that presses the key of another mod. Empty texts fall back to the names from the controls menu. */
    public static class MenuButton {
        public String key = "";
        public String name = "";
        public String description = "";
        public String icon = "";

        public MenuButton() {
        }

        public MenuButton(String key, String name, String description, String icon) {
            this.key = key;
            this.name = name;
            this.description = description;
            this.icon = icon;
        }
    }
}
