package com.mrpg_lib.compat.spell_engine.client;

import com.mrpg_lib.MRPGCMod;
import net.spell_engine.api.spell.Spell;
import net.spell_engine.api.spell.summon.SummonBehaviour;
import net.spell_engine.client.gui.SpellTooltip;
import net.spell_engine.internals.impact.SpellEstimation;

import java.util.Arrays;

// The tooltip mixins are optional, so a renamed Spell Engine method or field would only show up as wrong numbers.
final class SpellTooltipCheck {
    private SpellTooltipCheck() {
    }

    static void run() {
        hasMethod(SpellTooltip.class, "createDescription");
        hasMethod(SpellTooltip.class, "addSpellDetails");
        hasMethod(SpellEstimation.class, "estimate");
        hasField(Spell.class, "range");
        hasField(Spell.Impact.Action.StatusEffect.class, "duration");
        hasField(Spell.Impact.Action.StatusEffect.class, "amplifier");
        hasField(Spell.Impact.Action.StatusEffect.class, "amplifier_cap");
        hasField(Spell.Delivery.Cloud.class, "time_to_live_seconds");
        hasField(Spell.Delivery.Melee.Attack.class, "damage_bonus");
        hasField(SummonBehaviour.Lifespan.class, "active_seconds");
    }

    private static void hasMethod(Class<?> type, String name) {
        if (Arrays.stream(type.getDeclaredMethods()).noneMatch(method -> method.getName().equals(name))) {
            warn(type, name);
        }
    }

    private static void hasField(Class<?> type, String name) {
        try {
            type.getField(name);
        } catch (NoSuchFieldException e) {
            warn(type, name);
        }
    }

    private static void warn(Class<?> type, String name) {
        MRPGCMod.LOGGER.warn("Spell Engine no longer has {}.{}, spell tooltips may show values without spell modifiers", type.getSimpleName(), name);
    }
}
