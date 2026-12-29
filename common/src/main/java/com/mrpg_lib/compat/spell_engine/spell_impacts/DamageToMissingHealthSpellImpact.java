package com.mrpg_lib.compat.spell_engine.spell_impacts;

import com.mrpg_lib.compat.spell_engine.CustomImpactModifiers;
import com.mrpg_lib.MRPGCMod;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.registry.entry.RegistryEntry;
import net.spell_engine.api.spell.Spell;
import net.spell_engine.api.spell.event.SpellHandlers;
import net.spell_engine.internals.SpellExecution;
import net.spell_power.api.SpellDamageSource;
import net.spell_power.api.SpellPower;

public class DamageToMissingHealthSpellImpact implements SpellHandlers.CustomImpact {

    @Override
    public SpellHandlers.ImpactResult onSpellImpact(
            RegistryEntry<Spell> spell,
            SpellPower.Result powerResult,
            LivingEntity caster,
            Entity target,
            SpellExecution.ImpactContext context
    ) {
        if (target instanceof  LivingEntity livingEntity) {
            float healthRatio = livingEntity.getHealth() / livingEntity.getMaxHealth();
            float damageMultiplier = MRPGCMod.tweaksConfig.value.custom_spell_impact_damage_to_missing_health_above_50;
            if(healthRatio < 0.25F){
                damageMultiplier = MRPGCMod.tweaksConfig.value.custom_spell_impact_damage_to_missing_health_under_25;
            } else if(healthRatio < 0.5F){
                damageMultiplier = MRPGCMod.tweaksConfig.value.custom_spell_impact_damage_to_missing_health_under_50;
            }
            float schoolAttributeValue = (float) caster.getAttributeValue(spell.value().school.attributeEntry);
            livingEntity.timeUntilRegen = 0;
            livingEntity.damage(SpellDamageSource.create(spell.value().school, caster), schoolAttributeValue * damageMultiplier
                    * CustomImpactModifiers.powerMultiplier(caster, spell, context));
        }
        return new SpellHandlers.ImpactResult(true, false);
    }
}

