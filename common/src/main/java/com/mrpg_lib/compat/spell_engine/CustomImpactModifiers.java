package com.mrpg_lib.compat.spell_engine;

import net.minecraft.entity.LivingEntity;
import net.minecraft.registry.entry.RegistryEntry;
import net.spell_engine.api.spell.Spell;
import net.spell_engine.internals.SpellExecution;
import net.spell_engine.internals.SpellModifiers;

import java.util.List;

/** Spell modifiers for custom impacts that deal their own damage or knockback instead of using the given spell power. */
public final class CustomImpactModifiers {
    private CustomImpactModifiers() {
    }

    public static float powerMultiplier(LivingEntity caster, RegistryEntry<Spell> spell, SpellExecution.ImpactContext context) {
        var multiplier = 1F;
        for (var modifier : damageModifiers(caster, spell, context)) {
            if (modifier.power_modifier != null) {
                multiplier += modifier.power_modifier.power_multiplier;
            }
        }
        return Math.max(0F, multiplier);
    }

    public static float knockbackMultiplier(LivingEntity caster, RegistryEntry<Spell> spell, SpellExecution.ImpactContext context) {
        var multiplier = 1F;
        for (var modifier : damageModifiers(caster, spell, context)) {
            multiplier += modifier.knockback_multiply_base;
        }
        return Math.max(0F, multiplier);
    }

    private static List<Spell.Modifier> damageModifiers(LivingEntity caster, RegistryEntry<Spell> spell, SpellExecution.ImpactContext context) {
        var damage = new Spell.Impact();
        damage.action = new Spell.Impact.Action();
        damage.action.type = Spell.Impact.Action.Type.DAMAGE;
        return SpellModifiers.ofImpact(caster, spell, damage, context.chargeModifier());
    }
}
