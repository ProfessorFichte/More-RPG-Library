package com.mrpg_lib.neoforge.compat.irons;

import com.mrpg_lib.compat.irons.MobIronsSpells;
import com.mrpg_lib.util.AllyHelper;
import io.redspace.ironsspellbooks.api.events.SpellDamageEvent;
import net.minecraft.entity.mob.MobEntity;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;

public final class IronsMobCasting {
    private IronsMobCasting() {}

    public static void init() {
        MobIronsSpells.install(IronsSpellCastGoal::new, IronsSpellCastGoal::cancel);
        NeoForge.EVENT_BUS.addListener(SpellDamageEvent.class, IronsMobCasting::onSpellDamage);
        NeoForge.EVENT_BUS.addListener(EntityLeaveLevelEvent.class, event -> {
            if (event.getEntity() instanceof MobEntity mob) IronsSpellCastGoal.cancel(mob);
        });
    }

    private static void onSpellDamage(SpellDamageEvent event) {
        var attacker = event.getSpellDamageSource().getAttacker();
        if (attacker != null && MobIronsSpells.isCaster(attacker) && !AllyHelper.canHurt(attacker, event.getEntity())) {
            event.setCanceled(true);
        }
    }
}
