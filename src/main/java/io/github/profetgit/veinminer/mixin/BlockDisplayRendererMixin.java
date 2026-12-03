package io.github.profetgit.veinminer.mixin;

//? if >=1.21.11 {
import com.mojang.blaze3d.vertex.PoseStack;
import io.github.profetgit.veinminer.client.render.StandDraw;
import io.github.profetgit.veinminer.client.render.StandState;
import io.github.profetgit.veinminer.core.StandKeys;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.DisplayRenderer;
import net.minecraft.client.renderer.entity.state.BlockDisplayEntityRenderState;
import net.minecraft.world.entity.Display;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A chain stand-in is drawn as a moving block over the real level, so it looks exactly like the block it replaces. */
@Mixin(DisplayRenderer.BlockDisplayRenderer.class)
public abstract class BlockDisplayRendererMixin {
    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/Display$BlockDisplay;Lnet/minecraft/client/renderer/entity/state/BlockDisplayEntityRenderState;F)V", at = @At("TAIL"))
    private void veinminer$keepBlock(Display.BlockDisplay entity, BlockDisplayEntityRenderState state, float partialTicks, CallbackInfo ci) {
        Display.BlockDisplay.BlockRenderState block = entity.blockRenderState();
        ((StandState) state).veinminer$block(block == null ? null : block.blockState());
    }

    @Inject(method = "submitInner", at = @At("HEAD"), cancellable = true)
    private void veinminer$moving(BlockDisplayEntityRenderState state, PoseStack poseStack, SubmitNodeCollector collector, int lightCoords,
                                  float progress, CallbackInfo ci) {
        if (state.renderState == null || !StandKeys.isMark(state.renderState.glowColorOverride())) return;
        if (io.github.profetgit.veinminer.client.render.Stand.draw(((StandState) state).veinminer$block(), state.x, state.y, state.z, state.renderState.glowColorOverride(), false,
            poseStack, collector, state.outlineColor)) ci.cancel();
    }
}
//?} else {
/*import com.mojang.blaze3d.vertex.PoseStack;
import io.github.profetgit.veinminer.client.render.StandDraw;
import io.github.profetgit.veinminer.core.StandKeys;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.DisplayRenderer;
import net.minecraft.world.entity.Display;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/^* A chain stand-in is drawn over the real level, so it looks exactly like the block it replaces. ^/
@Mixin(DisplayRenderer.BlockDisplayRenderer.class)
public abstract class BlockDisplayRendererMixin {
    @Inject(method = "renderInner(Lnet/minecraft/world/entity/Display$BlockDisplay;Lnet/minecraft/world/entity/Display$BlockDisplay$BlockRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;IF)V",
        at = @At("HEAD"), cancellable = true)
    private void veinminer$moving(Display.BlockDisplay entity, Display.BlockDisplay.BlockRenderState block, PoseStack poseStack,
                                  MultiBufferSource buffers, int light, float progress, CallbackInfo ci) {
        Display.RenderState state = entity.renderState();
        if (state == null || !StandKeys.isMark(state.glowColorOverride())) return;
        if (io.github.profetgit.veinminer.client.render.Stand.draw(block.blockState(), entity.getX(), entity.getY(), entity.getZ(), state.glowColorOverride(), false,
            poseStack, buffers)
            || StandDraw.submit(block.blockState(), entity.getX(), entity.getY(), entity.getZ(), state.glowColorOverride(), false,
            poseStack, buffers)) ci.cancel();
    }
}
*///?}
