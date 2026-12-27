package dev.hyperopt.mixin.client;

import dev.hyperopt.*;
import dev.hyperopt.client.*;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.*;

/** Target: EntityRenderer#getAndUpdateRenderState(Entity, float)EntityRenderState. If renamed, find the method calling
 *  updateRenderState then updateShadow. Fields: shadowPieces, displayName, limbSwing*. */
@Mixin(EntityRenderer.class)
public abstract class EntityRendererMixin {
    @Inject(method = "getAndUpdateRenderState", at = @At("RETURN"))
    private void hyperopt$trim(Entity entity, float tickProgress, CallbackInfoReturnable<EntityRenderState> cir) {
        EntityRenderState state = cir.getReturnValue();
        Settings s = ConfigManager.active();
        double d = state.squaredDistanceToCamera;
        if (d > (double) s.shadowDistance * s.shadowDistance) state.shadowPieces.clear();
        boolean keepName = ConfigManager.get().protectNamed && entity.hasCustomName();
        if (!keepName && d > (double) s.nametagDistance * s.nametagDistance) state.displayName = null;
        if (d > (double) s.animationDistance * s.animationDistance && state instanceof LivingEntityRenderState living) {
            living.limbSwingAmplitude = 0;
            living.limbSwingAnimationProgress = 0;
        }
    }
}
