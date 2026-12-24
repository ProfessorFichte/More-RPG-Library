package com.mrpg_lib.compat.spell_engine.client.effect;

import com.mrpg_lib.compat.spell_engine.particle.MoreSpellParticles;
import net.minecraft.entity.LivingEntity;
import net.spell_engine.api.effect.CustomParticleStatusEffect;
import net.spell_engine.api.spell.fx.ParticleGroup;
import net.spell_engine.api.spell.fx.ParticleGroupBuilder;
import net.spell_engine.fx.ParticleHelper;

public class PoisonParticles implements CustomParticleStatusEffect.Spawner {

    private final ParticleGroup particles;

    public PoisonParticles(int particleCount) {
        this.particles = ParticleGroupBuilder.of(MoreSpellParticles.FATAL_POISON)
                .batch(b -> b.shape(ParticleGroup.Shape.CONE).count(particleCount).speed(0.1F, 0.15F).angle(120));
    }

    @Override
    public void spawnParticles(LivingEntity livingEntity, int amplifier) {
        var scaledParticles = particles.copy();
        scaledParticles.batch.count *= 0.2F;
        ParticleHelper.play(livingEntity.getWorld(), livingEntity, scaledParticles);
    }
}
