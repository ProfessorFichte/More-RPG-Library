package com.mrpg_lib.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.datafixers.util.Either;
import com.mrpg_lib.worldgen.processor.TemplateProcessors;
import net.minecraft.structure.StructurePlacementData;
import net.minecraft.structure.StructureTemplate;
import net.minecraft.structure.pool.SinglePoolElement;
import net.minecraft.util.Identifier;
import net.minecraft.world.StructureWorldAccess;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(SinglePoolElement.class)
public class SinglePoolElementMixin {

    @Shadow @Final protected Either<Identifier, StructureTemplate> location;

    @ModifyExpressionValue(method = "generate", at = @At(value = "INVOKE", target = "Lnet/minecraft/structure/pool/SinglePoolElement;createPlacementData(Lnet/minecraft/util/BlockRotation;Lnet/minecraft/util/math/BlockBox;Lnet/minecraft/structure/StructureLiquidSettings;Z)Lnet/minecraft/structure/StructurePlacementData;"))
    private StructurePlacementData mrpg$addTemplateProcessors(StructurePlacementData data, @Local(argsOnly = true) StructureWorldAccess world) {
        location.ifLeft(id -> TemplateProcessors.apply(id, world.getRegistryManager(), data));
        return data;
    }
}
