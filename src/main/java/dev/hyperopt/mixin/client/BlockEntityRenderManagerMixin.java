package dev.hyperopt.mixin.client;

import dev.hyperopt.*;
import dev.hyperopt.client.*;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.render.block.entity.BlockEntityRenderManager;
import net.minecraft.client.render.block.entity.state.BlockEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.*;

/** Target: BlockEntityRenderManager#getRenderState(BlockEntity, float, CrumblingOverlayCommand)BlockEntityRenderState.
 *  Vanilla returns null for "do not draw", so returning null is safe. */
@Mixin(BlockEntityRenderManager.class)
public abstract class BlockEntityRenderManagerMixin {
    @Inject(method = "getRenderState", at = @At("HEAD"), cancellable = true)
    private void hyperopt$cull(BlockEntity be, float tickProgress, net.minecraft.client.render.command.ModelCommandRenderer.CrumblingOverlayCommand crumbling,
                               CallbackInfoReturnable<BlockEntityRenderState> cir) {
        if (crumbling == null && Culling.cullBlockEntity(be)) {
            Stats.BLOCK_ENTITIES.add(be.getPos().asLong());
            cir.setReturnValue(null);
        }
    }
}
