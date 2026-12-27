package dev.hyperopt.mixin.client;

import dev.hyperopt.*;
import dev.hyperopt.client.*;
import net.minecraft.client.render.WeatherRendering;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.*;

/** Targets: WeatherRendering#addParticlesAndSound(...)V and #renderPrecipitation(...)V. */
@Mixin(WeatherRendering.class)
public abstract class WeatherRenderingMixin {
    @Inject(method = "addParticlesAndSound", at = @At("HEAD"), cancellable = true)
    private void hyperopt$particles(CallbackInfo ci) {
        if (!ConfigManager.active().weatherParticles) ci.cancel();
    }

    @Inject(method = "renderPrecipitation", at = @At("HEAD"), cancellable = true)
    private void hyperopt$render(CallbackInfo ci) {
        if (!ConfigManager.active().weatherRendering) ci.cancel();
    }
}
