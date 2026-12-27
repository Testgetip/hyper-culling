package dev.hyperopt.mixin.client;

import dev.hyperopt.*;
import dev.hyperopt.client.*;
import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.*;

/** Target: ClientWorld#doRandomBlockDisplayTicks(int, int, int)V: ambient block sounds, drips, falling leaves. */
@Mixin(ClientWorld.class)
public abstract class ClientWorldMixin {
    @Inject(method = "doRandomBlockDisplayTicks", at = @At("HEAD"), cancellable = true)
    private void hyperopt$gate(int x, int y, int z, CallbackInfo ci) {
        if (!Intervals.due(ConfigManager.active().displayTickInterval)) ci.cancel();
    }
}
