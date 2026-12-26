package com.mrpg_lib.util.tags;

import com.mrpg_lib.MRPGCMod;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;

public class MRPGCEffectTags {
    /** Frost debuffs. Their levels add up until the target turns into Frozen Solid, which then blocks all of them. */
    public static final TagKey<StatusEffect> FROST = TagKey.of(RegistryKeys.STATUS_EFFECT, MRPGCMod.id("frost"));

    private MRPGCEffectTags() {
    }
}
