package io.github.profetgit.veinminer.mixin;

import io.github.profetgit.veinminer.client.render.Stand;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.Display;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A chain stand-in's mark arrives with its spawn, before the server's block change: the client keeps the real block (BlockLook hold). */
@Mixin(Display.class)
public abstract class DisplayHoldMixin {
    @Shadow
    private int getGlowColorOverride() {
        throw new AssertionError();
    }

    @Inject(method = "onSyncedDataUpdated", at = @At("TAIL"))
    private void veinminer$hold(EntityDataAccessor<?> accessor, CallbackInfo ci) {
        Display self = (Display) (Object) this;
        if (!self.level().isClientSide()) return;
        int glow = getGlowColorOverride();
        if (glow == -1) return;
        Stand.arrived(self.getX(), self.getY(), self.getZ(), glow);
    }
}
