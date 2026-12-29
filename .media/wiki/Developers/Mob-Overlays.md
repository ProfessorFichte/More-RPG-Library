# Mob Overlays

Puts a second model on top of a mob, for example a hat, a robe or a cape, without replacing the mob's own model.
Every frame the overlay takes over the pose of the mob, so it also follows [mob animations](Mob-Animations).

Everything is client only and lives in `com.mrpg_lib.api.client.render`.

**Illagers and other models:**
```java
this.addFeature(PoseCopyingFeatureRenderer.builder(this, context.getPart(MyLayers.WIZARD_OVERLAY), IllagerEntityModel::getPart)
        .parts(IllagerOverlayParts.NAMES)
        .texture(Identifier.of("my_mod", "textures/entity/wizard_overlay.png"))
        .extraPose(OverlayPose.followLegs("skirt"))
        .glow(Identifier.of("my_mod", "textures/entity/wizard_overlay_glow.png"))
        .glowStrength(0.25F)
        .build());
```
- `parts`: names of the parts to copy. Your overlay model needs parts with the same names directly under its root, names missing in one of the models are skipped. `IllagerOverlayParts.NAMES` has the names of the illager model, for other models pass your own list.
- `texture`: one texture, or a function if it depends on the entity.
- `extraPose` (optional): poses parts the mob does not have. `OverlayPose.followLegs("skirt")` keeps the part named `skirt` between both legs, so a robe does not swing through them.
- `glow` (optional): a second texture with the same layout that glows in the dark, like runes on a robe. Everything that should not glow has to be transparent.
- `glowStrength` (optional): how bright it glows, from `0` to `1`. The default `0.25` is a soft glow, `1` is as bright as the eyes of an enderman.

**Humanoid mobs** (zombies, skeletons, piglins, players and your own human-like entities, everything with a `BipedEntityModel`) have a shorter version:
```java
this.addFeature(PoseCopyingFeatureRenderer.humanoid(this, context.getPart(MyLayers.MAGE_OVERLAY))
        .texture(Identifier.of("my_mod", "textures/entity/mage_overlay.png"))
        .extraPose(OverlayPose.followLegs("skirt"))
        .build());
```
- The parts are already set: `head`, `hat`, `body`, `right_arm`, `left_arm`, `right_leg` and `left_leg` (constants in `HumanoidOverlayParts`). Your overlay only needs the ones it uses.
- All other options work the same way.
- Babies work without extra steps. `head` and `hat` get the bigger baby head size, every other part the body size.
- A brim or a feather belongs inside `head` as a child part, so it turns with the head and has the right size on babies.

**The overlay model** is a normal `TexturedModelData`. Register its `EntityModelLayer` like any other one, with `EntityModelLayerRegistry` on Fabric and `EntityRenderersEvent.RegisterLayerDefinitions` on NeoForge.
Make its boxes slightly bigger than the mob (`Dilation`), otherwise both textures flicker.

**Limits.** Overlays are hidden while the mob is invisible.
