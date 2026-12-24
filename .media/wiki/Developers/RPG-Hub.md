# RPG Hub

The hub is one menu for all mods that have their own window. Players press **K** and get a row of tiles over the blurred game. The game keeps running.

It's **off by default**. Turn it on in the Mod Menu config screen (category Hub, needs Cloth Config) or set `enabled` to `true` in `config/mrpg_lib/hub_client.json`, then restart the game. The key shows up under Controls → More RPG Library only while the hub is on, so K stays free otherwise.

- Click a tile or press 1–9 to open it.
- Esc in an opened window goes back to the hub, Esc in the hub closes it.
- K closes everything at once, unless you're typing in a text field.

## Adding menus of other mods

Any mod that opens its menu with a key can get a tile, no code needed. The tile presses that key for the player, so it even works if the key is unbound.

**In game:** open the config screen, category Hub. All keys of your installed mods are listed at the bottom, grouped like in the controls menu. Set a key to Yes and save. When you open the screen again you can change its name, description and icon.

**In the file**, for example for a modpack:
```json
"menu_buttons": [
  {
    "key": "key.puffish_skills.open",
    "name": "Skill Tree",
    "description": "Spend your skill points",
    "icon": "minecraft:experience_bottle"
  }
]
```
- `key` is the translation key of the key binding. It's the part before the colon in the `options.txt` line, without the `key_` in front.
- `name` and `description` can be plain text or a translation key. Left empty, the tile uses the names from the controls menu.
- `icon` is an item id, or a texture like `mymod:textures/gui/icon.png`.
- If the mod isn't installed, there's no tile.

The skill tree of [Pufferfish's Skills](https://modrinth.com/mod/skills) is already in the list. It uses K too, so unbind one of the two keys when you turn the hub on.

A few mods read the keyboard directly instead of using a normal key binding check. Those can't be opened this way.

## Adding your mod

Register a tile in your client init. It's thread safe, so a NeoForge client constructor works too.
```java
RpgHub.register(HubEntry.builder(Identifier.of("mymod", "journal"))
        .name(Text.translatable("hub.mymod.name"))
        .description(Text.translatable("hub.mymod.description"))
        .icon(() -> new ItemStack(Items.WRITABLE_BOOK))
        .screen(parent -> new MyJournalScreen(parent))
        .build());
```
- `screen` gets the hub as parent (or `null` if the player turned off "return to hub"). Your screen should go back to it in `close()`/`onClose()`.
- `icon` is a supplier and only called while rendering. `iconSprite(id)` takes a 16x16 GUI sprite instead.
- `visibleWhen(() -> ...)` hides the tile, for example when the server doesn't have your mod.
- `sortKey("...")` changes the order. By default tiles are sorted by their translated name.
- `iconTexture(id)` takes a whole texture file, like `mymod:textures/gui/icon.png`.
- `keyBinding("key.mymod.open")` instead of `screen` presses an existing key binding, handy for addons and compat mods.
- For windows that open later, like after a server reply, use `opener((client, parent) -> ...)` instead of `screen`. `RpgHub.currentHubScreen()` tells you if the hub is still open when the reply arrives.

The hub is off by default, so keep a key of your own for your window. Don't use K as its default.

## Dependency

Add More RPG Library 2.9.0 or newer as a required dependency (`mrpg_lib` in `fabric.mod.json` and `neoforge.mods.toml`).

## Config

`config/mrpg_lib/hub_client.json`, also editable in the Mod Menu config screen (category Hub, needs Cloth Config).

| Option | Default | What it does |
| --- | --- | --- |
| `enabled` | false | Turns the hub and its key on, needs a restart |
| `pause_game` | false | Pause singleplayer while the hub is open |
| `return_to_hub` | true | Esc in an opened window goes back to the hub |
| `number_keys` | true | Keys 1–9 open the tiles |
| `click_sound` | true | Button click when a tile opens |
| `animate` | true | Tiles slide in when the hub opens |
| `hidden_entries` | [] | Tile ids to hide, e.g. `"lore_api:journal"` |
| `menu_buttons` | Pufferfish's Skills | Tiles for menus of other mods, see above |
| `open_single_entry_directly` | false | With only one tile, skip the hub and open it |

## Textures

Resource packs can replace the window and the tiles in `assets/mrpg_lib/textures/gui/sprites/hub/`: `panel.png` behind the grid, `tile.png` and `tile_highlighted.png` for the tiles. All three are 32x32 nine-slices with an 8 pixel border, set in the `.png.mcmeta` next to them. Tiles are drawn at 24x24.
