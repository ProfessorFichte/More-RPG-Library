package com.mrpg_lib.fabric.client;

import com.mrpg_lib.client.hud.HudConfigScreen;
import com.mrpg_lib.client.hud.HudLayoutScreen;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import net.fabricmc.loader.api.FabricLoader;

public final class FabricModMenu implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        if (!FabricLoader.getInstance().isModLoaded("cloth-config")) {
            return parent -> new HudLayoutScreen(() -> parent);
        }
        return HudConfigScreen::create;
    }
}