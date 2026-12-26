package com.mrpg_lib.mixin;

import com.mrpg_lib.MRPGCMod;
import com.mrpg_lib.compat.CompatHooks;
import com.mrpg_lib.effect.FrozenSolidEffect;
import com.mrpg_lib.effect.MRPGCEffects;
import com.mrpg_lib.entity.attribute.MRPGCEntityAttributes;
import com.mrpg_lib.util.tags.MRPGCEffectTags;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Identifier;
import net.minecraft.registry.tag.DamageTypeTags;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.Random;
import java.util.WeakHashMap;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    @Shadow public abstract boolean hasStatusEffect(RegistryEntry<StatusEffect> effect);

    @Unique private float actualDamageDealt = 0;
    @Unique private float healthBeforeDamage = 0;

    @Unique private static final Map<Entity, Long> SPELL_VAMPIRE_COOLDOWN = new WeakHashMap<>();
    @Unique private static final Map<Entity, Long> LIFESTEAL_COOLDOWN = new WeakHashMap<>();
    @Unique private static final Map<Entity, Long> RAGE_COOLDOWN = new WeakHashMap<>();
    @Unique private static final Map<Entity, Long> FUSE_COOLDOWN = new WeakHashMap<>();
    @Unique private static final Map<Entity, Long> STRONG_EFFECT_COOLDOWN = new WeakHashMap<>();
    @Unique private static final Map<Entity, Long> WEAK_EFFECT_COOLDOWN = new WeakHashMap<>();

    @Unique
    private LivingEntity getLivingAttackerFromDamageSource(DamageSource damageSource) {
        if (damageSource.getAttacker() instanceof LivingEntity living) {
            return living;
        }
        if (damageSource.getSource() instanceof PersistentProjectileEntity projectile) {
            if (projectile.getOwner() instanceof LivingEntity living) {
                return living;
            }
        }
        return null;
    }

    @Inject(method = "createLivingAttributes", at = @At("RETURN"))
    private static void mrpgc_lib$createLivingAttributes(CallbackInfoReturnable<DefaultAttributeContainer.Builder> cir) {
        cir.getReturnValue()
                .add(MRPGCEntityAttributes.AIR_FUSE_MODIFIER)
                .add(MRPGCEntityAttributes.ARCANE_FUSE_MODIFIER)
                .add(MRPGCEntityAttributes.EARTH_FUSE_MODIFIER)
                .add(MRPGCEntityAttributes.FIRE_FUSE_MODIFIER)
                .add(MRPGCEntityAttributes.FROST_FUSE_MODIFIER)
                .add(MRPGCEntityAttributes.HEALING_FUSE_MODIFIER)
                .add(MRPGCEntityAttributes.WATER_FUSE_MODIFIER)
                .add(MRPGCEntityAttributes.DAMAGE_REFLECT_MODIFIER)
                .add(MRPGCEntityAttributes.LIFESTEAL_MODIFIER)
                .add(MRPGCEntityAttributes.RAGE_MODIFIER)
                .add(MRPGCEntityAttributes.SPELL_VAMPIRE)
                .add(MRPGCEntityAttributes.BURNING_CHANCE)
                .add(MRPGCEntityAttributes.STAGGER_CHANCE)
                .add(MRPGCEntityAttributes.ARMOR_PIERCING)
                .add(MRPGCEntityAttributes.STUN_CHANCE)
                .add(MRPGCEntityAttributes.POISON_CHANCE)
                .add(MRPGCEntityAttributes.FREEZE_CHANCE)
                .add(MRPGCEntityAttributes.BLEEDING_CHANCE)
                .add(MRPGCEntityAttributes.TENACITY)
        ;
    }

    @Unique
    private static final ThreadLocal<Boolean> REFLECTING = ThreadLocal.withInitial(() -> false);

    @Inject(method = "damage", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/LivingEntity;applyDamage(Lnet/minecraft/entity/damage/DamageSource;F)V"))
    private void damageReflect$damage(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        if (REFLECTING.get()) return;
        if (!source.isOf(DamageTypes.THORNS) && !source.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            if (source.isDirect()) {
                LivingEntity attackedEntity = (LivingEntity)(Object)this;
                Entity attacker = source.getAttacker();
                EntityAttributeInstance dmgReflect = attackedEntity.getAttributeInstance(MRPGCEntityAttributes.DAMAGE_REFLECT_MODIFIER);
                if (dmgReflect == null) return;
                int value1 = (int) dmgReflect.getValue();
                if (value1 != 100 && attacker instanceof LivingEntity livingAttacker && !attacker.getWorld().isClient) {
                    float reflectMultiplier = (float)(value1 - 100) / 100;
                    float reflectDamage = amount * reflectMultiplier;
                    if (reflectDamage != 0) {
                        livingAttacker.timeUntilRegen = 0;
                        REFLECTING.set(true);
                        try {
                            livingAttacker.damage(attackedEntity.getDamageSources().thorns(attackedEntity), reflectDamage);
                        } finally {
                            REFLECTING.set(false);
                        }
                    }
                }
            }
        }
    }

    @Inject(method = "applyDamage", at = @At("HEAD"))
    private void captureHealthBeforeApplyDamage(DamageSource damageSource, float damageAmount, CallbackInfo ci) {
        if (getLivingAttackerFromDamageSource(damageSource) != null) {
            healthBeforeDamage = ((LivingEntity)(Object)this).getHealth();
        }
    }

    @Inject(method = "applyDamage", at = @At("TAIL"))
    private void calculateActualDamageFromHealthChange(DamageSource damageSource, float damageAmount, CallbackInfo ci) {
        if (getLivingAttackerFromDamageSource(damageSource) != null) {
            actualDamageDealt = healthBeforeDamage - ((LivingEntity)(Object)this).getHealth();
        }
    }

    @Inject(method = "damage", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/LivingEntity;applyDamage(Lnet/minecraft/entity/damage/DamageSource;F)V"))
    private void spellVampire$damage(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        if (!CompatHooks.isSpellDamage(source)) return;
        LivingEntity attacker = getLivingAttackerFromDamageSource(source);
        if (attacker == null || attacker.getWorld().isClient()) return;
        long currentTick = attacker.getWorld().getTime();
        Long lastTick = SPELL_VAMPIRE_COOLDOWN.get(attacker);
        if (lastTick != null && lastTick <= currentTick && currentTick - lastTick < MRPGCMod.tweaksConfig.value.spellVampireCooldownTicks) return;
        EntityAttributeInstance spellVampire = attacker.getAttributeInstance(MRPGCEntityAttributes.SPELL_VAMPIRE);
        if (spellVampire != null) {
            int value = (int) spellVampire.getValue();
            if (value != 100 && attacker.getHealth() != (float) attacker.getAttributeValue(EntityAttributes.GENERIC_MAX_HEALTH)) {
                float heal = amount * ((float)(value - 100) / 100f);
                attacker.heal(heal);
                CompatHooks.fx().lifesteal(attacker);
                SPELL_VAMPIRE_COOLDOWN.put(attacker, currentTick);
            }
        }
    }

    @Inject(method = "damage", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/LivingEntity;applyDamage(Lnet/minecraft/entity/damage/DamageSource;F)V", shift = At.Shift.AFTER))
    private void lifesteal$damage(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        if (CompatHooks.isSpellDamage(source) || !(source.isDirect() || source.getSource() instanceof ProjectileEntity)) return;
        LivingEntity attacker = getLivingAttackerFromDamageSource(source);
        if (attacker == null || attacker.getWorld().isClient()) return;
        long currentTick = attacker.getWorld().getTime();
        Long lastTick = LIFESTEAL_COOLDOWN.get(attacker);
        if (lastTick != null && lastTick <= currentTick && currentTick - lastTick < MRPGCMod.tweaksConfig.value.lifestealCooldownTicks) return;
        EntityAttributeInstance lifesteal = attacker.getAttributeInstance(MRPGCEntityAttributes.LIFESTEAL_MODIFIER);
        if (lifesteal != null) {
            int value = (int) lifesteal.getValue();
            if (value != 100 && attacker.getHealth() != (float) attacker.getAttributeValue(EntityAttributes.GENERIC_MAX_HEALTH)) {
                float heal = actualDamageDealt * ((float)(value - 100) / 100f);
                attacker.heal(heal);
                CompatHooks.fx().lifesteal(attacker);
                LIFESTEAL_COOLDOWN.put(attacker, currentTick);
            }
        }
    }

    @ModifyArg(method = "damage", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/LivingEntity;applyDamage(Lnet/minecraft/entity/damage/DamageSource;F)V"), index = 1)
    private float rage$addRageDamage(DamageSource source, float amount) {
        if (CompatHooks.isSpellDamage(source)) return amount;
        LivingEntity attacker = getLivingAttackerFromDamageSource(source);
        if (attacker == null || attacker.getWorld().isClient()) return amount;
        long currentTick = attacker.getWorld().getTime();
        Long lastTick = RAGE_COOLDOWN.get(attacker);
        if (lastTick != null && lastTick <= currentTick && currentTick - lastTick < 10) return amount;
        EntityAttributeInstance rage = attacker.getAttributeInstance(MRPGCEntityAttributes.RAGE_MODIFIER);
        if (rage == null || rage.getValue() == 100.0) return amount;
        float health = attacker.getHealth();
        float maxHealth = (float) attacker.getAttributeValue(EntityAttributes.GENERIC_MAX_HEALTH);
        if (health < maxHealth) {
            float missing = (maxHealth - health) / maxHealth;
            EntityAttributeInstance attackDamage = attacker.getAttributeInstance(EntityAttributes.GENERIC_ATTACK_DAMAGE);
            if (attackDamage == null) return amount;
            float rageDamage = Math.max(0.1f, (float) attackDamage.getValue() * ((float)(rage.getValue() - 100) / 100f) * missing);
            RAGE_COOLDOWN.put(attacker, currentTick);
            return amount + rageDamage;
        }
        return amount;
    }

    @ModifyArg(method = "damage", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/LivingEntity;applyDamage(Lnet/minecraft/entity/damage/DamageSource;F)V"), index = 1)
    private float duelistsFocus$reduceDamage(DamageSource source, float amount) {
        LivingEntity thisEntity = (LivingEntity)(Object)this;
        if (!hasStatusEffect(MRPGCEffects.DUELISTS_FOCUS_OWNER.entry)) return amount;
        if (thisEntity.getWorld().isClient()) return amount;
        Entity attacker = source.getAttacker();
        if (attacker instanceof LivingEntity livingAttacker && !livingAttacker.hasStatusEffect(MRPGCEffects.DUELISTS_FOCUS_TARGET.entry)) {
            return amount * 0.75F;
        }
        return amount;
    }

    @ModifyArg(method = "damage", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/LivingEntity;applyDamage(Lnet/minecraft/entity/damage/DamageSource;F)V"), index = 1)
    private float duelistsFocus$increaseDamageToTarget(DamageSource source, float amount) {
        LivingEntity thisEntity = (LivingEntity)(Object)this;
        if (!thisEntity.hasStatusEffect(MRPGCEffects.DUELISTS_FOCUS_TARGET.entry)) return amount;
        if (thisEntity.getWorld().isClient()) return amount;
        Entity attacker = source.getAttacker();
        if (attacker instanceof LivingEntity livingAttacker && livingAttacker.hasStatusEffect(MRPGCEffects.DUELISTS_FOCUS_OWNER.entry)) {
            return amount * 1.25F;
        }
        return amount;
    }

    @Inject(method = "damage", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/LivingEntity;applyDamage(Lnet/minecraft/entity/damage/DamageSource;F)V", shift = At.Shift.AFTER))
    private void fuse$applyFuseDamage(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        if (CompatHooks.isSpellDamage(source)) return;
        LivingEntity attacker = getLivingAttackerFromDamageSource(source);
        if (attacker == null || attacker.getWorld().isClient()) return;
        LivingEntity target = (LivingEntity)(Object)this;
        long currentTick = attacker.getWorld().getTime();
        Long lastTick = FUSE_COOLDOWN.get(attacker);
        if (lastTick != null && lastTick <= currentTick && currentTick - lastTick < 20) return;
        FUSE_COOLDOWN.put(attacker, currentTick);
        CompatHooks.applyFuse(attacker, target, true);
    }

    @Inject(method = "damage", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/LivingEntity;applyDamage(Lnet/minecraft/entity/damage/DamageSource;F)V", shift = At.Shift.AFTER))
    private void chanceEffects$applyOnAttack(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        if (CompatHooks.isSpellDamage(source)) return;
        LivingEntity attacker = getLivingAttackerFromDamageSource(source);
        if (attacker == null || attacker.getWorld().isClient()) return;

        EntityAttributeInstance burningChance = attacker.getAttributeInstance(MRPGCEntityAttributes.BURNING_CHANCE);
        EntityAttributeInstance staggerChance = attacker.getAttributeInstance(MRPGCEntityAttributes.STAGGER_CHANCE);
        EntityAttributeInstance stunChance = attacker.getAttributeInstance(MRPGCEntityAttributes.STUN_CHANCE);
        EntityAttributeInstance freezeChance = attacker.getAttributeInstance(MRPGCEntityAttributes.FREEZE_CHANCE);
        EntityAttributeInstance poisonChance = attacker.getAttributeInstance(MRPGCEntityAttributes.POISON_CHANCE);
        EntityAttributeInstance bleedingChance = attacker.getAttributeInstance(MRPGCEntityAttributes.BLEEDING_CHANCE);

        boolean anyActive = (burningChance != null && burningChance.getValue() > 100.0)
                || (staggerChance != null && staggerChance.getValue() > 100.0)
                || (stunChance != null && stunChance.getValue() > 100.0)
                || (freezeChance != null && freezeChance.getValue() > 100.0)
                || (poisonChance != null && poisonChance.getValue() > 100.0)
                || (bleedingChance != null && bleedingChance.getValue() > 100.0);
        if (!anyActive) return;

        LivingEntity target = (LivingEntity)(Object)this;
        long currentTick = attacker.getWorld().getTime();
        EntityAttributeInstance attackDamageInstance = attacker.getAttributeInstance(EntityAttributes.GENERIC_ATTACK_DAMAGE);
        int amplifier = attackDamageInstance != null ? (int)(attackDamageInstance.getValue() * 0.15) : 0;
        Random random = new Random();

        Long lastStrong = STRONG_EFFECT_COOLDOWN.get(attacker);
        if (lastStrong == null || lastStrong > currentTick || currentTick - lastStrong >= 160) {
            if (burningChance != null && burningChance.getValue() > 100.0 && random.nextFloat() < (float)(burningChance.getValue() - 100) / 100f) {
                target.addStatusEffect(new StatusEffectInstance(MRPGCEffects.IGNITED.entry, 40, amplifier, true, false, true));
                STRONG_EFFECT_COOLDOWN.put(attacker, currentTick);
            }
            if (staggerChance != null && staggerChance.getValue() > 100.0 && random.nextFloat() < (float)(staggerChance.getValue() - 100) / 100f) {
                target.addStatusEffect(new StatusEffectInstance(MRPGCEffects.STAGGER.entry, 80, amplifier, true, false, true));
                STRONG_EFFECT_COOLDOWN.put(attacker, currentTick);
            }
            var stunEffect = CompatHooks.stunEffect();
            if (stunEffect != null && stunChance != null && stunChance.getValue() > 100.0 && random.nextFloat() < (float)(stunChance.getValue() - 100) / 100f) {
                target.addStatusEffect(new StatusEffectInstance(stunEffect, 40, 0, true, false, true));
                STRONG_EFFECT_COOLDOWN.put(attacker, currentTick);
            }
            if (freezeChance != null && freezeChance.getValue() > 100.0 && random.nextFloat() < (float)(freezeChance.getValue() - 100) / 100f) {
                target.addStatusEffect(new StatusEffectInstance(MRPGCEffects.FROZEN_SOLID.entry, 60, 0, true, false, true));
                STRONG_EFFECT_COOLDOWN.put(attacker, currentTick);
                CompatHooks.fx().freeze(target);
            }
        }

        Long lastWeak = WEAK_EFFECT_COOLDOWN.get(attacker);
        if (lastWeak == null || lastWeak > currentTick || currentTick - lastWeak >= 80) {
            if (poisonChance != null && poisonChance.getValue() > 100.0 && random.nextFloat() < (float)(poisonChance.getValue() - 100) / 100f) {
                target.addStatusEffect(new StatusEffectInstance(StatusEffects.POISON, 120, amplifier, true, false, true));
                WEAK_EFFECT_COOLDOWN.put(attacker, currentTick);
                CompatHooks.fx().poison(target);
            }
            var bleedEffect = CompatHooks.bleedEffect();
            if (bleedEffect != null && bleedingChance != null && bleedingChance.getValue() > 100.0 && random.nextFloat() < (float)(bleedingChance.getValue() - 100) / 100f) {
                target.addStatusEffect(new StatusEffectInstance(bleedEffect, 120, amplifier, true, false, true));
                WEAK_EFFECT_COOLDOWN.put(attacker, currentTick);
                CompatHooks.fx().bleed(target);
            }
        }
    }

    @Unique
    private static final net.minecraft.util.Identifier ARMOR_PIERCING_ID = net.minecraft.util.Identifier.of("mrpg_lib", "armor_piercing_reduction");
    // Damage handlers can re-enter before RETURN runs,
    // so keep one modifier active until the outermost hit finishes.
    @Unique
    private final Deque<Boolean> armorPiercing$appliedStack = new ArrayDeque<>();
    @Unique
    private int armorPiercing$depth = 0;

    @Inject(method = "damage", at = @At("HEAD"))
    private void armorPiercing$modifyArmor(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        boolean applied = false;
        if (!CompatHooks.isSpellDamage(source)) {
            LivingEntity attacker = getLivingAttackerFromDamageSource(source);
            if (attacker != null && !attacker.getWorld().isClient()) {
                EntityAttributeInstance armorPiercing = attacker.getAttributeInstance(MRPGCEntityAttributes.ARMOR_PIERCING);
                if (armorPiercing != null && armorPiercing.getValue() > 100.0) {
                    if (armorPiercing$depth == 0) {
                        float piercingPercent = (float)(armorPiercing.getValue() - 100) / 100f;
                        LivingEntity thisEntity = (LivingEntity)(Object)this;
                        EntityAttributeInstance armorAttribute = thisEntity.getAttributeInstance(EntityAttributes.GENERIC_ARMOR);
                        EntityAttributeInstance toughnessAttribute = thisEntity.getAttributeInstance(EntityAttributes.GENERIC_ARMOR_TOUGHNESS);
                        if (armorAttribute != null && toughnessAttribute != null) {
                            armorAttribute.removeModifier(ARMOR_PIERCING_ID);
                            toughnessAttribute.removeModifier(ARMOR_PIERCING_ID);
                            armorAttribute.addTemporaryModifier(new net.minecraft.entity.attribute.EntityAttributeModifier(
                                    ARMOR_PIERCING_ID, -armorAttribute.getValue() * piercingPercent, net.minecraft.entity.attribute.EntityAttributeModifier.Operation.ADD_VALUE));
                            toughnessAttribute.addTemporaryModifier(new net.minecraft.entity.attribute.EntityAttributeModifier(
                                    ARMOR_PIERCING_ID, -toughnessAttribute.getValue() * piercingPercent, net.minecraft.entity.attribute.EntityAttributeModifier.Operation.ADD_VALUE));
                        }
                    }
                    armorPiercing$depth++;
                    applied = true;
                }
            }
        }
        armorPiercing$appliedStack.push(applied);
    }

    @Inject(method = "damage", at = @At("RETURN"))
    private void armorPiercing$restoreArmor(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        boolean applied = !armorPiercing$appliedStack.isEmpty() && armorPiercing$appliedStack.pop();
        if (applied && armorPiercing$depth > 0) {
            armorPiercing$depth--;
        }
        if (applied && armorPiercing$depth == 0) {
            LivingEntity thisEntity = (LivingEntity)(Object)this;
            EntityAttributeInstance armorAttribute = thisEntity.getAttributeInstance(EntityAttributes.GENERIC_ARMOR);
            EntityAttributeInstance toughnessAttribute = thisEntity.getAttributeInstance(EntityAttributes.GENERIC_ARMOR_TOUGHNESS);
            if (armorAttribute != null && toughnessAttribute != null) {
                armorAttribute.removeModifier(ARMOR_PIERCING_ID);
                toughnessAttribute.removeModifier(ARMOR_PIERCING_ID);
            }
        }
    }

    @Inject(method = "baseTick", at = @At("TAIL"))
    public void baseTickPowderSnowFrostedSolidEffect(CallbackInfo ci) {
        var entity = (LivingEntity)((Object)this);
        entity.inPowderSnow = entity.inPowderSnow || hasStatusEffect(MRPGCEffects.FROSTED.entry);
    }

    @Inject(method = "baseTick", at = @At("TAIL"))
    public void baseTickPowderSnowFrozenSolidEffect(CallbackInfo ci) {
        var entity = (LivingEntity)((Object)this);
        entity.inPowderSnow = entity.inPowderSnow || hasStatusEffect(MRPGCEffects.FROZEN_SOLID.entry);
    }

    @Inject(method = "addStatusEffect(Lnet/minecraft/entity/effect/StatusEffectInstance;Lnet/minecraft/entity/Entity;)Z", at = @At("HEAD"), cancellable = true)
    private void tenacity$resistHarmfulEffects(StatusEffectInstance effect, Entity source, CallbackInfoReturnable<Boolean> cir) {
        LivingEntity thisEntity = (LivingEntity)(Object)this;
        if (thisEntity.getWorld().isClient()) return;
        if (effect.getEffectType().value().isBeneficial()) return;
        RegistryEntry<StatusEffect> effectType = effect.getEffectType();
        if (effectType.matchesKey(StatusEffects.BAD_OMEN.getKey().get()) ||
            effectType.matchesKey(StatusEffects.TRIAL_OMEN.getKey().get()) ||
            effectType.matchesKey(StatusEffects.RAID_OMEN.getKey().get())) return;
        EntityAttributeInstance tenacityAttribute = thisEntity.getAttributeInstance(MRPGCEntityAttributes.TENACITY);
        if (tenacityAttribute == null) return;
        double resistChance = Math.max(0.0, Math.min(1.0, (tenacityAttribute.getValue() - 100.0) / 100.0));
        if (resistChance > 0 && thisEntity.getRandom().nextDouble() < resistChance) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "addStatusEffect(Lnet/minecraft/entity/effect/StatusEffectInstance;Lnet/minecraft/entity/Entity;)Z", at = @At("RETURN"))
    private void mrpgLib$frostToFrozenSolid(StatusEffectInstance effect, Entity source, CallbackInfoReturnable<Boolean> cir) {
        LivingEntity entity = (LivingEntity) (Object) this;
        if (cir.getReturnValueZ() && effect.getEffectType().isIn(MRPGCEffectTags.FROST) && !entity.getWorld().isClient()) {
            FrozenSolidEffect.convertFrost(entity);
        }
    }

    @Inject(method = "canHaveStatusEffect", at = @At("HEAD"), cancellable = true)
    private void mrpgLib$frozenSolidBlocksFrost(StatusEffectInstance effect, CallbackInfoReturnable<Boolean> cir) {
        if (FrozenSolidEffect.blocks((LivingEntity) (Object) this, effect.getEffectType())) {
            cir.setReturnValue(false);
        }
    }
}
