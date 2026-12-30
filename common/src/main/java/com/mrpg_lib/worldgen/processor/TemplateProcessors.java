package com.mrpg_lib.worldgen.processor;

import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.structure.StructurePlacementData;
import net.minecraft.structure.processor.StructureProcessorList;
import net.minecraft.util.Identifier;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Adds a processor list to a jigsaw template no matter which pool places it. Useful for pieces that Structure Pool API
 * puts into other pools, because those can't have a processor list of their own.
 */
public final class TemplateProcessors {

    private static final Map<Identifier, RegistryKey<StructureProcessorList>> LISTS = new ConcurrentHashMap<>();

    public static void add(Identifier template, Identifier processorList) {
        LISTS.put(template, RegistryKey.of(RegistryKeys.PROCESSOR_LIST, processorList));
    }

    public static void apply(Identifier template, DynamicRegistryManager registries, StructurePlacementData data) {
        RegistryKey<StructureProcessorList> key = LISTS.get(template);
        if (key == null) return;
        registries.get(RegistryKeys.PROCESSOR_LIST).getOrEmpty(key).ifPresent(list -> list.getList().forEach(data::addProcessor));
    }
}
