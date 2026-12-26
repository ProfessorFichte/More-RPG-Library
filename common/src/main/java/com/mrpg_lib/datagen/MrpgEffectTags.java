package com.mrpg_lib.datagen;

import com.mrpg_lib.util.tags.MRPGCEffectTags;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.util.Identifier;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public class MrpgEffectTags extends FabricTagProvider<StatusEffect> {
    private static final List<String> FROST = List.of(
            "mrpg_lib:frosted",
            "loot_n_explore:freezing",
            "wizards:frost_slowness",
            "wizards:frozen",
            "skill_tree_rpgs:blizzard_slow",
            "archers_expansion:frozen_fusillade_slow",
            "archers_expansion:frozen_pact",
            "archers_expansion:enchanted_crystal_arrow",
            "more_relics:greater_frozen_heart",
            "irons_spellbooks:chilled"
    );

    public MrpgEffectTags(FabricDataOutput output, CompletableFuture<RegistryWrapper.WrapperLookup> registriesFuture) {
        super(output, RegistryKeys.STATUS_EFFECT, registriesFuture);
    }

    @Override
    protected void configure(RegistryWrapper.WrapperLookup lookup) {
        var frost = getOrCreateTagBuilder(MRPGCEffectTags.FROST);
        FROST.forEach(id -> frost.addOptional(Identifier.of(id)));
    }
}
