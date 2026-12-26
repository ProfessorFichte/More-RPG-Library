package com.mrpg_lib.util.tags;

import com.mrpg_lib.MRPGCMod;
import net.minecraft.entity.EntityType;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;

public class MRPGCEntityTags {

    public static final TagKey<EntityType<?>> STUN_IMMUNE = register("stun_immune");
    public static final TagKey<EntityType<?>> BLEEDING_IMMUNE = register("bleeding_immune");
    public static final TagKey<EntityType<?>> POISON_IMMUNE = register("poison_immune");
    public static final TagKey<EntityType<?>> IMMUNE_TO_FROST = register("immune_to_frost");

    public static final TagKey<EntityType<?>> WEAK_TO_WATER = register("weak_to_water");
    public static final TagKey<EntityType<?>> WEAK_TO_EARTH = register("weak_to_earth");
    public static final TagKey<EntityType<?>> RESISTANT_TO_WATER = register("resistant_to_water");

    private static TagKey<EntityType<?>> register(String id) {
        return TagKey.of(RegistryKeys.ENTITY_TYPE, MRPGCMod.id(id));

    }
}
