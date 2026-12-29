package com.mrpg_lib.neoforge.mixin;

import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntity.class)
public abstract class PlayerDamageMixin extends LivingEntity {
    protected PlayerDamageMixin(EntityType<? extends LivingEntity> type, World world) {
        super(type, world);
    }

    // Player overrides applyDamage without calling super, so LivingEntityDamageMixin never sees it.
    @Inject(method = "applyDamage", at = @At("HEAD"))
    private void mrpg_lib$passChangedDamage(DamageSource source, float amount, CallbackInfo ci) {
        if (damageContainers.isEmpty()) return;
        var container = damageContainers.peek();
        if (container.getNewDamage() != amount) {
            container.setNewDamage(amount);
        }
    }
}
