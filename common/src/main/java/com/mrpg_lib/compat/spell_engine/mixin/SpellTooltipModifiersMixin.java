package com.mrpg_lib.compat.spell_engine.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mrpg_lib.compat.spell_engine.client.SpellTooltipModifiers;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.entry.RegistryEntry;
import net.spell_engine.api.spell.Spell;
import net.spell_engine.api.spell.summon.SummonBehaviour;
import net.spell_engine.client.gui.SpellTooltip;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = SpellTooltip.class, remap = false)
public class SpellTooltipModifiersMixin {
    @WrapOperation(method = "addSpellDetails", at = @At(value = "FIELD", target = "Lnet/spell_engine/api/spell/Spell;range:F", opcode = Opcodes.GETFIELD), require = 0)
    private static float mrpg$range(Spell instance, Operation<Float> original,
                                    @Local(argsOnly = true) RegistryEntry<Spell> spell, @Local(argsOnly = true) PlayerEntity player) {
        return original.call(instance) + SpellTooltipModifiers.sum(player, spell, modifier -> modifier.range_add);
    }

    @WrapOperation(method = "createDescription", at = @At(value = "FIELD", target = "Lnet/spell_engine/api/spell/Spell$Impact$Action$StatusEffect;duration:F", opcode = Opcodes.GETFIELD), require = 0)
    private static float mrpg$effectDuration(Spell.Impact.Action.StatusEffect effect, Operation<Float> original,
                                             @Local(argsOnly = true) RegistryEntry<Spell> spell, @Local(argsOnly = true) PlayerEntity player, @Local Spell.Impact impact) {
        return original.call(effect) + SpellTooltipModifiers.sumForImpact(player, spell, impact, modifier -> modifier.effect_duration_add);
    }

    @WrapOperation(method = "createDescription", at = @At(value = "FIELD", target = "Lnet/spell_engine/api/spell/Spell$Impact$Action$StatusEffect;amplifier:I", opcode = Opcodes.GETFIELD), require = 0)
    private static int mrpg$effectAmplifier(Spell.Impact.Action.StatusEffect effect, Operation<Integer> original,
                                            @Local(argsOnly = true) RegistryEntry<Spell> spell, @Local(argsOnly = true) PlayerEntity player, @Local Spell.Impact impact) {
        return original.call(effect) + (int) SpellTooltipModifiers.sumForImpact(player, spell, impact, modifier -> modifier.effect_amplifier_add);
    }

    @WrapOperation(method = "createDescription", at = @At(value = "FIELD", target = "Lnet/spell_engine/api/spell/Spell$Impact$Action$StatusEffect;amplifier_cap:I", opcode = Opcodes.GETFIELD), require = 0)
    private static int mrpg$effectAmplifierCap(Spell.Impact.Action.StatusEffect effect, Operation<Integer> original,
                                               @Local(argsOnly = true) RegistryEntry<Spell> spell, @Local(argsOnly = true) PlayerEntity player, @Local Spell.Impact impact) {
        return original.call(effect) + (int) SpellTooltipModifiers.sumForImpact(player, spell, impact, modifier -> modifier.effect_amplifier_cap_add);
    }

    @WrapOperation(method = "createDescription", at = @At(value = "FIELD", target = "Lnet/spell_engine/api/spell/summon/SummonBehaviour$Lifespan;active_seconds:I", opcode = Opcodes.GETFIELD), require = 0)
    private static int mrpg$summonDuration(SummonBehaviour.Lifespan lifespan, Operation<Integer> original,
                                           @Local(argsOnly = true) RegistryEntry<Spell> spell, @Local(argsOnly = true) PlayerEntity player, @Local Spell.Impact impact) {
        return original.call(lifespan) + (int) SpellTooltipModifiers.sumForImpact(player, spell, impact, modifier -> modifier.summon_behaviour.lifespan.active_seconds_add);
    }

    @WrapOperation(method = "createDescription", at = @At(value = "FIELD", target = "Lnet/spell_engine/api/spell/Spell$Delivery$Cloud;time_to_live_seconds:F", opcode = Opcodes.GETFIELD), require = 0)
    private static float mrpg$cloudDuration(Spell.Delivery.Cloud cloud, Operation<Float> original,
                                            @Local(argsOnly = true) RegistryEntry<Spell> spell, @Local(argsOnly = true) PlayerEntity player) {
        return original.call(cloud) + SpellTooltipModifiers.sum(player, spell, modifier -> modifier.spawn_duration_add);
    }

    @WrapOperation(method = "createDescription", at = @At(value = "FIELD", target = "Lnet/spell_engine/api/spell/Spell$Delivery$Melee$Attack;damage_bonus:F", opcode = Opcodes.GETFIELD), require = 0)
    private static float mrpg$meleeDamage(Spell.Delivery.Melee.Attack attack, Operation<Float> original,
                                          @Local(argsOnly = true) RegistryEntry<Spell> spell, @Local(argsOnly = true) PlayerEntity player) {
        return original.call(attack) + SpellTooltipModifiers.sum(player, spell, modifier -> modifier.melee_damage_multiplier);
    }
}
