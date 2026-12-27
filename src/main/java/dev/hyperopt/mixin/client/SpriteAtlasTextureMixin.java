package dev.hyperopt.mixin.client;

import dev.hyperopt.*;
import dev.hyperopt.client.*;
import net.minecraft.client.texture.SpriteAtlasTexture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.*;

/** Target: SpriteAtlasTexture#tickAnimatedSprites()V. Atlas-wide (water, lava, fire): textures are shared, so this cannot be per distance. */
@Mixin(SpriteAtlasTexture.class)
public abstract class SpriteAtlasTextureMixin {
    @Inject(method = "tickAnimatedSprites", at = @At("HEAD"), cancellable = true)
    private void hyperopt$gate(CallbackInfo ci) {
        if (!Intervals.due(ConfigManager.active().textureAnimationInterval)) ci.cancel();
    }
}
