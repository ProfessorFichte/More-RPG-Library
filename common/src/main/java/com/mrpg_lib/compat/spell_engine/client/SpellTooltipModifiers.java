package com.mrpg_lib.compat.spell_engine.client;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.Registry;
import net.minecraft.registry.entry.RegistryEntry;
import net.spell_engine.api.spell.Spell;
import net.spell_engine.api.spell.registry.SpellRegistry;
import net.spell_engine.internals.SpellModifiers;
import net.spell_power.api.SpellPower;

import java.util.List;
import java.util.function.ToDoubleFunction;

public final class SpellTooltipModifiers {
    private SpellTooltipModifiers() {
    }

    public static float sum(PlayerEntity player, RegistryEntry<Spell> spell, ToDoubleFunction<Spell.Modifier> value) {
        return canResolve(player, spell) ? sum(SpellModifiers.of(player, spell), value) : 0;
    }

    public static float sumForImpact(PlayerEntity player, RegistryEntry<Spell> spell, Spell.Impact impact, ToDoubleFunction<Spell.Modifier> value) {
        return canResolve(player, spell) ? sum(SpellModifiers.ofImpact(player, spell, impact), value) : 0;
    }

    public static SpellPower.Result applyPower(PlayerEntity player, Spell spell, Spell.Impact impact, SpellPower.Result result) {
        if (player == null) {
            return result;
        }
        Registry<Spell> registry = SpellRegistry.from(player.getWorld());
        RegistryEntry<Spell> entry = registry.getEntry(spell);
        if (!canResolve(player, entry)) {
            return result;
        }
        float power = 1;
        float criticalChance = 0;
        float criticalDamage = 0;
        for (Spell.Modifier modifier : SpellModifiers.ofImpact(player, entry, impact)) {
            if (modifier.power_modifier != null) {
                power += modifier.power_modifier.power_multiplier;
                criticalChance += modifier.power_modifier.critical_chance_bonus;
                criticalDamage += modifier.power_modifier.critical_damage_bonus;
            }
        }
        return new SpellPower.Result(result.school(), result.baseValue() * power,
                result.criticalChance() + criticalChance, result.criticalDamage() + criticalDamage);
    }

    private static boolean canResolve(PlayerEntity player, RegistryEntry<Spell> spell) {
        return player != null && spell != null && spell.getKey().isPresent();
    }

    private static float sum(List<Spell.Modifier> modifiers, ToDoubleFunction<Spell.Modifier> value) {
        return (float) modifiers.stream().mapToDouble(value).sum();
    }
}
