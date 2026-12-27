package dev.hyperopt.mixin.client;

import dev.hyperopt.*;
import dev.hyperopt.client.*;
import net.minecraft.client.render.SkyRendering;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.*;

/** Target: SkyRendering#renderStars(float, MatrixStack)V. */
@Mixin(SkyRendering.class)
public abstract class SkyRenderingMixin {
    @Inject(method = "renderStars", at = @At("HEAD"), cancellable = true)
    private void hyperopt$gate(CallbackInfo ci) {
        if (!ConfigManager.active().stars) ci.cancel();
    }
}
