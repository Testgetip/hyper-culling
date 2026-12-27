package dev.hyperopt.mixin.client;

import dev.hyperopt.*;
import dev.hyperopt.client.*;
import net.minecraft.client.render.CloudRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.*;

/** Target: CloudRenderer#renderClouds(int, CloudRenderMode, float, Vec3d, long, float)V. */
@Mixin(CloudRenderer.class)
public abstract class CloudRendererMixin {
    @Inject(method = "renderClouds", at = @At("HEAD"), cancellable = true)
    private void hyperopt$gate(CallbackInfo ci) {
        if (!ConfigManager.active().clouds) ci.cancel();
    }
}
