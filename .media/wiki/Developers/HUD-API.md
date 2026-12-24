# HUD API

More RPG Library has one shared HUD for all RPG mods. It shows three things:

- **HUD texts**: a big animated message, like a boss name or "Level Up!". One at a time, the rest waits in line.
- **Badges**: small boxes in a stack with an icon, a title, a value on the right and an optional progress bar. Spell Leveling uses them for spell XP.
- **Tracker panels**: a box that stays on screen until you clear it, with a title and a list of rows. Quest API uses one for the tracked quest.

Players set the sizes in the Mod Menu config screen (needs Cloth Config). The "Move HUD" button there opens an editor where they drag badges, texts and the tracker around with the mouse. Scrolling over one resizes it, "Reset" puts everything back.
Without Cloth Config the config button opens this editor directly. Everything is saved in `config/mrpg_lib/hud_client.json`.

## From the server

```java
RpgHudServer.sendText(player, HudText.builder(Identifier.of("mymod", "bosses"), Text.translatable("boss.mymod.frost_monarch"))
        .animation(HudPresets.ICICLE_FALL, HudPresets.FALL_OUT)
        .gradient(0xA0E8FF, 0xFFFFFF)
        .outline(0x10305A)
        .timing(20, 60, 15)
        .priority(10)
        .build());

RpgHudServer.sendTextAround(boss, 48, text); // everyone near the boss
```

Translatable texts are translated on the client, so every player sees their own language.

## From the client

```java
RpgHud.pushBadge(Badge.builder(Identifier.of("mymod", "skills"), "mining")
        .icon(BadgeIcon.item(new ItemStack(Items.IRON_PICKAXE)))
        .title(Text.translatable("skill.mymod.mining"))
        .value(Text.literal("Lv 7"))
        .progress(0.4f)
        .color(0xFF8020)
        .levelUp(justLeveledUp)
        .build());
```

- A badge with the same source and merge key replaces the one already shown, so XP updates don't stack up.
- `levelUp(true)` paints the value yellow and adds an animated "Level Up!" line.
- `effectLine(text)` adds a second line, the badge grows to fit it.
- `BadgeIcon.texture(id)` takes a whole 16x16 texture (spell icons), `BadgeIcon.sprite(id)` a GUI atlas sprite, `BadgeIcon.item(stack)` an item.
- All calls are thread safe, work is moved to the client thread.

## Tracker panels

```java
// server
RpgHudServer.sendTracker(player, Tracker.builder(Identifier.of("mymod", "tracker"), "quest")
        .title(Text.literal("Zombie Hunt"))
        .color(0xFFD060)
        .line(TrackerLine.counted(BadgeIcon.item(new ItemStack(Items.IRON_SWORD)), Text.literal("Defeat Zombies"), 2, 10))
        .build());
RpgHudServer.clearTracker(player, Identifier.of("mymod", "tracker"), "quest");
```

On the client the same works with `RpgHud.showTracker(tracker)` and `RpgHud.clearTracker(source, key)`. The source and key are one slot, sending the same slot again replaces the panel.

- A row with `max` above 0 shows `current/max` on the right by itself, otherwise it shows `value`. `done` rows turn green and get a check mark.
- Rows without an icon are 10 pixels high, rows with an icon 18. Rows past the player's line limit are cut and replaced by a `+N`.
- `priority` decides which panels are shown when there are more than the player allows, equal priority shows the older one first.
- Panels hide with F1 and the debug screen, and optionally while the chat is open.
- Players move and resize it with "Move HUD". Width, line limit and panel count are in the "Tracker" category of the config screen or in `hud_client.json` (`tracker_*`).
- With a tracker on screen the editor shows your real panel, also one drawn by your own `TrackerRenderer`.
- Texture lookup like badges: `texture(...)` of the tracker, `<source namespace>:hud/tracker`, `mrpg_lib:hud/tracker`. The accent stripe is drawn on top, inside the frame. The library sprite is a 32x32 nine-slice with an 8 pixel border.
- For mob effect icons use `BadgeIcon.effect(effectId)`. It draws the effect from the vanilla effect atlas, so resource pack sizes work too.

### Your own panel

If the plain box is not enough, draw the panel yourself. Implement `TrackerRenderer` and add it to your source:

```java
RpgHud.registerSource(HudSource.builder(Identifier.of("mymod", "tracker"))
        .trackerRenderer(new MyTrackerRenderer())
        .build());
```

You return the width and height and draw into that area. Anchor, offset, size and the panel count still follow the settings of the player, the width limit does not. `RpgHud.drawIcon` draws a `BadgeIcon` for you.

## Your own switch

Register a source in your client init, so your own config option is respected:

```java
RpgHud.registerSource(HudSource.builder(Identifier.of("mymod", "skills"))
        .name(Text.translatable("hud.mymod.source"))
        .badgesWhen(() -> MyConfig.showBadges)
        .trackerWhen(() -> MyConfig.showTracker)
        .build());
```

A badge, text or tracker only shows when the library config, the player's list of turned off sources and your own switch all allow it. `RpgHud.isAllowed(source, HudKind.BADGE)` checks that for you.

## Badge texture

Badges look for a nine-slice GUI sprite in this order:

1. the `texture(...)` of the badge
2. `<source namespace>:hud/badge`, so `assets/mymod/textures/gui/sprites/hud/badge.png`
3. `mrpg_lib:hud/badge`

Add a `badge.png.mcmeta` with `nine_slice` scaling. In 1.21.1 the edges and the middle are tiled, not stretched, so keep them plain or make the pattern repeat cleanly. The library sprite is 32x32 with an 8 pixel border. A badge is 24 pixels high, plus 10 for each extra line.

### Progress bar

The bar uses two sprites, each looked up as `<source namespace>:hud/...` first and then `mrpg_lib:hud/...`:

- `hud/bar`: the empty bar with its frame, 16x5 nine-slice with a 1 pixel border.
- `hud/bar_fill`: the filled part inside the frame, 16x3 with `tile` scaling. The library one is grayscale and gets tinted with the `color(...)` of the badge.

To give your mod its own look, put the files into `assets/mymod/textures/gui/sprites/hud/`. You can replace only one of them, the rest stays on the library version. If your fill already has its own colors, use `.color(0xFFFFFF)`, so they are not tinted.

## Animations

Built in, see `HudPresets`: `fade`, `typewriter`, `slide`, `bounce`, `icicle_fall`, `level_up` for entering, `fade_out`, `fly_out`, `fall_out` for leaving, and `none`.

Add your own on the client:

```java
TextAnimations.register(Identifier.of("mymod", "shake"), (index, count, progress, out) -> {
    out.dx = (float) Math.sin(progress * 40 + index) * (1 - progress) * 3;
    out.alpha = Math.min(1, progress * 4);
});
```

`out` can move (`dx`, `dy`), fade (`alpha`) and scale (`scale`) each letter. `TextAnimation.stagger(...)` lets the letters start one after another. Unknown ids fall back to no animation, so a missing add-on never breaks a message.

## Command

`/mrpg_hud test badge|text|levelup|tracker` shows examples to yourself, `/mrpg_hud test tracker_clear` removes the tracker again.
`/mrpg_hud text <players> <animation> <message>` sends a text, handy for datapacks. Both need OP level 2.

## Dependency

More RPG Library 2.9.0 or newer, required on client and server.
