package com.mrpg_lib.neoforge.compat.irons;

import com.mrpg_lib.compat.CompatHooks;
import io.redspace.ironsspellbooks.damage.SpellDamageSource;

public final class IronsSpellDamage {
    private IronsSpellDamage() {}

    public static void init() {
        CompatHooks.setSpellDamage(source -> source instanceof SpellDamageSource);
    }
}
