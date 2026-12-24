# Spell Tooltips

Spell Engine applies spell modifiers when a spell hits, but its tooltip shows most values without them. With More RPG Library the tooltip shows what the spell really does.

These values include the modifiers of the player:

- damage and healing, with crit chance and crit damage
- range
- duration, strength and maximum stacks of status effects
- how long summons and clouds stay
- bonus damage of melee spells

Cooldown, teleport distance and the number of summons are already correct in Spell Engine.

## What you have to do

Nothing. There is no API to call. Every modifier that Spell Engine knows for a player counts, no matter if it comes from a skill tree, an item or a passive spell. If your mod changes the result of `SpellModifiers.of` with a mixin, its modifiers show up too, as long as the client knows them.

If your mod already changes these numbers in the tooltip itself, remove that part, or the bonus is counted twice.
