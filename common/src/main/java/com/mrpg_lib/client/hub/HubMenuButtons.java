package com.mrpg_lib.client.hub;

import com.mrpg_lib.MRPGCMod;
import com.mrpg_lib.api.client.hub.HubEntry;
import com.mrpg_lib.config.HubClientConfig.MenuButton;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;

final class HubMenuButtons {
    private HubMenuButtons() {
    }

    static List<HubEntry> entries() {
        List<HubEntry> entries = new ArrayList<>();
        for (MenuButton button : HubClient.config.value.menu_buttons) {
            if (button == null || button.key == null) continue;
            KeyBinding binding = HubKeyPresser.find(button.key);
            if (binding != null) entries.add(entry(button, binding));
        }
        return entries;
    }

    private static HubEntry entry(MenuButton button, KeyBinding binding) {
        var id = Identifier.of(MRPGCMod.MOD_ID, "key/" + button.key.toLowerCase().replaceAll("[^a-z0-9_.-]", "_"));
        var builder = HubEntry.builder(id)
                .name(Text.translatable(isBlank(button.name) ? button.key : button.name))
                .description(Text.translatable(isBlank(button.description) ? binding.getCategory() : button.description))
                .keyBinding(button.key);
        Identifier icon = isBlank(button.icon) ? null : Identifier.tryParse(button.icon);
        if (icon != null && icon.getPath().endsWith(".png")) return builder.iconTexture(icon).build();
        Item item = icon == null ? Items.AIR : Registries.ITEM.get(icon);
        return builder.icon(() -> new ItemStack(item == Items.AIR ? Items.COMPASS : item)).build();
    }

    private static boolean isBlank(String text) {
        return text == null || text.isBlank();
    }
}
