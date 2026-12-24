package com.mrpg_lib.compat.spell_engine.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mrpg_lib.compat.spell_engine.client.SpellTooltipModifiers;
import net.minecraft.entity.player.PlayerEntity;
import net.spell_engine.api.spell.Spell;
import net.spell_engine.internals.impact.SpellEstimation;
import net.spell_power.api.SpellPower;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = SpellEstimation.class, remap = false)
public class SpellEstimationModifiersMixin {
    @WrapOperation(method = "estimate", at = @At(value = "INVOKE", target = "Lnet/spell_engine/internals/SpellExecution$Power;clamped(Lnet/spell_power/api/SpellPower$Result;Lnet/spell_engine/api/spell/Spell$Impact$Action;)Lnet/spell_power/api/SpellPower$Result;"), require = 0)
    private static SpellPower.Result mrpg$applyPowerModifiers(SpellPower.Result result, Spell.Impact.Action action, Operation<SpellPower.Result> original,
                                                              @Local(argsOnly = true) Spell spell, @Local(argsOnly = true) PlayerEntity player, @Local Spell.Impact impact) {
        return original.call(SpellTooltipModifiers.applyPower(player, spell, impact, result), action);
    }
}
