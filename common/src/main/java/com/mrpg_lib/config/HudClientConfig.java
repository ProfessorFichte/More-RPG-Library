package com.mrpg_lib.config;

public class HudClientConfig {
    public boolean badges_enabled = true;
    public boolean hud_text_enabled = true;
    public boolean animations = true;
    public int max_badges = 3;
    public int badge_duration_ticks = 60;
    public int fade_ticks = 20;
    public String badge_anchor = "TOP_LEFT";
    public int badge_offset_x = 4;
    public int badge_offset_y = 4;
    public float badge_scale = 1.0F;
    public String text_anchor = "CENTER";
    public int text_offset_x = 0;
    public int text_offset_y = -50;
    public float text_scale = 1.0F;
    public boolean tracker_enabled = true;
    public String tracker_anchor = "TOP_RIGHT";
    public int tracker_offset_x = 4;
    public int tracker_offset_y = 56;
    public float tracker_scale = 1.0F;
    public int tracker_width = 150;
    public int tracker_max_lines = 6;
    public int tracker_max = 1;
    public boolean tracker_hide_in_chat = false;
    public String[] disabled_badge_sources = new String[]{};
    public String[] disabled_text_sources = new String[]{};
    public String[] disabled_tracker_sources = new String[]{};
}
