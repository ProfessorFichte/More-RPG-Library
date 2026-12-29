package com.mrpg_lib.compat.spell_power.mixin;

import net.minecraft.potion.Potions;
import net.spell_power.SpellPowerMod;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Potions.class)
public class PotionsMixin {
    // Spell Power leaves its potions unregistered by default, and only the first call registers them.
    @Inject(method = "<clinit>", at = @At("TAIL"))
    private static void registerSchoolPotions(CallbackInfo ci) {
        SpellPowerMod.registerPotions();
    }
}
