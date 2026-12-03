package io.github.profetgit.veinminer.mixin;

//? if <1.20.5 {
/*import io.github.profetgit.veinminer.client.render.SmallGust;
import io.github.profetgit.veinminer.core.GustMark;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.util.RandomSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// The chain's marked poof (see GustMark) is drawn as the small gust of newer versions.
@Mixin(ClientPacketListener.class)
public abstract class GustMixin {
    @Unique
    private final RandomSource veinminer$random = RandomSource.create();

    @Inject(method = "handleParticleEvent", cancellable = true,
        at = @At(value = "INVOKE", target = "Lnet/minecraft/network/protocol/PacketUtils;ensureRunningOnSameThread(Lnet/minecraft/network/protocol/Packet;Lnet/minecraft/network/PacketListener;Lnet/minecraft/util/thread/BlockableEventLoop;)V", shift = At.Shift.AFTER))
    private void veinminer$gust(ClientboundLevelParticlesPacket packet, CallbackInfo ci) {
        if (packet.getParticle() != ParticleTypes.POOF || packet.getMaxSpeed() != GustMark.SPEED) return;
        for (int i = 0; i < packet.getCount(); i++) {
            SmallGust.spawn(packet.getX() + veinminer$random.nextGaussian() * packet.getXDist(),
                packet.getY() + veinminer$random.nextGaussian() * packet.getYDist(),
                packet.getZ() + veinminer$random.nextGaussian() * packet.getZDist());
        }
        ci.cancel();
    }
}
*///?} else {
import org.spongepowered.asm.mixin.Mixin;

@Mixin(net.minecraft.client.Minecraft.class)
public abstract class GustMixin {
}
//?}
