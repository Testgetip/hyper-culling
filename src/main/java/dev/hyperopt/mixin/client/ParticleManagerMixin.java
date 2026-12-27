package dev.hyperopt.mixin.client;

import dev.hyperopt.*;
import dev.hyperopt.client.*;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.registry.Registries;
import java.util.concurrent.ThreadLocalRandom;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.*;

/** Target: ParticleManager#addParticle(ParticleEffect, 6x double)Particle (nullable). */
@Mixin(ParticleManager.class)
public abstract class ParticleManagerMixin {
    @Inject(method = "addParticle(Lnet/minecraft/particle/ParticleEffect;DDDDDD)Lnet/minecraft/client/particle/Particle;", at = @At("HEAD"), cancellable = true)
    private void hyperopt$thin(ParticleEffect effect, double x, double y, double z, double vx, double vy, double vz, CallbackInfoReturnable<Particle> cir) {
        Settings s = ConfigManager.active();
        if (ThreadLocalRandom.current().nextInt(100) < s.particlePercent) return;
        if (s.keepCriticalParticles && ConfigManager.get().criticalParticles.contains(
                String.valueOf(Registries.PARTICLE_TYPE.getId(effect.getType())))) return;
        Stats.PARTICLES.incrementAndGet();
        cir.setReturnValue(null);
    }
}
