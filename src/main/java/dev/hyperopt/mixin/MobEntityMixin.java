package dev.hyperopt.mixin;

import dev.hyperopt.FreezeEngine;
import dev.hyperopt.FreezeState;
import net.minecraft.entity.mob.MobEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Target: MobEntity#tickNewAi()V (overrides LivingEntity#tickNewAi): goals, brain, navigation, controls.
 *  If it fails to apply, search Yarn for the override called from LivingEntity#tickMovement. */
@Mixin(MobEntity.class)
public abstract class MobEntityMixin implements FreezeState {
    @Unique private boolean hyperopt$frozen;

    @Inject(method = "tickNewAi", at = @At("HEAD"), cancellable = true)
    private void hyperopt$skipAi(CallbackInfo ci) {
        MobEntity self = (MobEntity) (Object) this;
        hyperopt$frozen = FreezeEngine.shouldSkipAi(self);
        if (hyperopt$frozen) {
            // Clear stale movement input so a frozen mob does not keep walking.
            self.setForwardSpeed(0);
            self.setSidewaysSpeed(0);
            self.setUpwardSpeed(0);
            self.setJumping(false);
            ci.cancel();
        }
    }

    @Override public boolean hyperopt$isFrozen() { return hyperopt$frozen; }
}
