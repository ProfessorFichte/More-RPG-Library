package com.mrpg_lib.effect;

import com.mrpg_lib.MRPGCMod;
import com.mrpg_lib.util.tags.MRPGCEffectTags;
import com.mrpg_lib.util.tags.MRPGCEntityTags;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.registry.entry.RegistryEntry;

import java.util.List;

public class FrozenSolidEffect extends StatusEffect {

    public FrozenSolidEffect(StatusEffectCategory statusEffectCategory, int color) {
        super(statusEffectCategory, color);
    }

    public static boolean handleUpdate(LivingEntity livingEntity) {
        if(livingEntity.isOnFire() || livingEntity.isInLava()){
           return livingEntity.removeStatusEffect(MRPGCEffects.FROZEN_SOLID.entry);
        }
        return true;
    }

    public static void convertFrost(LivingEntity entity) {
        List<StatusEffectInstance> frost = entity.getStatusEffects().stream()
                .filter(instance -> instance.getEffectType().isIn(MRPGCEffectTags.FROST))
                .toList();
        int levels = frost.stream().mapToInt(instance -> instance.getAmplifier() + 1).sum();
        if (levels >= MRPGCMod.tweaksConfig.value.frost_levels_for_frozen_solid
                && entity.addStatusEffect(new StatusEffectInstance(MRPGCEffects.FROZEN_SOLID.entry, 100, 0, false, false, true))) {
            frost.forEach(instance -> entity.removeStatusEffect(instance.getEffectType()));
        }
    }

    public static boolean blocks(LivingEntity entity, RegistryEntry<StatusEffect> effect) {
        if (effect.isIn(MRPGCEffectTags.FROST) && entity.hasStatusEffect(MRPGCEffects.FROZEN_SOLID.entry)) {
            return true;
        }
        return (effect.matchesId(MRPGCEffects.FROSTED.id) || effect.matchesId(MRPGCEffects.FROZEN_SOLID.id))
                && entity.getType().isIn(MRPGCEntityTags.IMMUNE_TO_FROST);
    }

    @Override
    public boolean applyUpdateEffect(LivingEntity livingEntity, int pAmplifier) {
        return handleUpdate(livingEntity);
    }

    @Override
    public boolean canApplyUpdateEffect(int duration, int amplifier) {
        return true;
    }

}
