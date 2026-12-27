package dev.hyperopt.mixin;

import dev.hyperopt.FreezeState;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Target: LivingEntity#travel(Vec3d)V: movement physics. If renamed, find the method tickMovement passes
 *  the (sideways, upward, forward) vector to. */
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    @Inject(method = "travel", at = @At("HEAD"), cancellable = true)
    private void hyperopt$skipPhysics(Vec3d input, CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (!(self instanceof FreezeState state) || !state.hyperopt$isFrozen()) return;
        // Fall safety: one full physics tick per second notices a removed floor; airborne mobs always tick.
        if ((self.age + self.getId()) % 20 == 0) return;
        if (self.isOnGround() && self.getVelocity().horizontalLengthSquared() < 0.003) ci.cancel();
    }
}
