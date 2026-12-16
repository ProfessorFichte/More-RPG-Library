# RPG Hub

The hub is one menu for all RPG mods that have their own window. Players press **K** (rebindable under Controls → More RPG Library) and get a row of tiles over the blurred game. The game keeps running.

- Click a tile or press 1–9 to open it.
- Esc in an opened window goes back to the hub, Esc in the hub closes it.
- K closes everything at once, unless you're typing in a text field.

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
- For windows that open later, like after a server reply, use `opener((client, parent) -> ...)` instead of `screen`. `RpgHub.currentHubScreen()` tells you if the hub is still open when the reply arrives.

If your mod had its own key before, set its default to unbound, so it doesn't clash with K.

## Dependency

Add More RPG Library 2.9.0 or newer as a required dependency (`mrpg_lib` in `fabric.mod.json` and `neoforge.mods.toml`).

## Config

`config/mrpg_lib/hub_client.json`

| Option | Default | What it does |
| --- | --- | --- |
| `enabled` | true | Turns the hub key off completely |
| `pause_game` | false | Pause singleplayer while the hub is open |
| `return_to_hub` | true | Esc in an opened window goes back to the hub |
| `number_keys` | true | Keys 1–9 open the tiles |
| `click_sound` | true | Button click when a tile opens |
| `animate` | true | Tiles slide in when the hub opens |
| `hidden_entries` | [] | Tile ids to hide, e.g. `"lore_api:journal"` |
| `open_single_entry_directly` | false | With only one tile, skip the hub and open it |

## Textures

Resource packs can replace the tiles with `assets/mrpg_lib/textures/gui/sprites/hub/tile.png` and `tile_highlighted.png` (24x24). Without them the hub draws its own simple tiles.
