package dev.hyperopt.mixin.client;

import dev.hyperopt.*;
import dev.hyperopt.client.*;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.entity.EntityRenderManager;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.*;

/** Target: EntityRenderManager#shouldRender(Entity, Frustum, double, double, double)Z (EntityRenderDispatcher before 1.21.9).
 *  RETURN keeps vanilla frustum culling and only removes more. */
@Mixin(EntityRenderManager.class)
public abstract class EntityRenderManagerMixin {
    @Inject(method = "shouldRender", at = @At("RETURN"), cancellable = true)
    private void hyperopt$cull(Entity entity, Frustum frustum, double x, double y, double z, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ() && Culling.cullEntity(entity)) {
            Stats.ENTITIES.add(entity.getId());
            cir.setReturnValue(false);
        }
    }
}
