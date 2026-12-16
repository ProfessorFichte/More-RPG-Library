# HUD API

More RPG Library has one shared HUD for all RPG mods. It shows two things:

- **HUD texts**: a big animated message, like a boss name or "Level Up!". One at a time, the rest waits in line.
- **Badges**: small boxes in a stack with an icon, a title, a value on the right and an optional progress bar. Spell Leveling uses them for spell XP.

Players move both in the hub (**K → Move HUD**) and can turn things off in `config/mrpg_lib/hud_client.json`.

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

## Your own switch

Register a source in your client init, so your own config option is respected:

```java
RpgHud.registerSource(HudSource.builder(Identifier.of("mymod", "skills"))
        .name(Text.translatable("hud.mymod.source"))
        .badgesWhen(() -> MyConfig.showBadges)
        .build());
```

A badge or text only shows when the library config, the player's list of turned off sources and your own switch all allow it. `RpgHud.isAllowed(source, HudKind.BADGE)` checks that for you.

## Badge texture

Badges look for a nine-slice GUI sprite in this order:

1. the `texture(...)` of the badge
2. `<source namespace>:hud/badge`, so `assets/mymod/textures/gui/sprites/hud/badge.png`
3. `mrpg_lib:hud/badge`
4. a drawn dark box with a colored stripe

Add a `badge.png.mcmeta` with `nine_slice` scaling. In 1.21.1 the edges and the middle are tiled, not stretched, so keep them plain or make the pattern repeat cleanly. A badge is 18 pixels high, plus 10 for each extra line.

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

`/mrpg_hud test badge|text|levelup` shows examples to yourself.
`/mrpg_hud text <players> <animation> <message>` sends a text, handy for datapacks. Both need OP level 2.

## Dependency

More RPG Library 2.9.0 or newer, required on client and server.
