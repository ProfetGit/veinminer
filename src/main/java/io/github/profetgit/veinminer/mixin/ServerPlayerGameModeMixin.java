package io.github.profetgit.veinminer.mixin;

import net.minecraft.server.level.ServerPlayerGameMode;
import org.spongepowered.asm.mixin.Mixin;

//? if !fabric {
/*import io.github.profetgit.veinminer.server.Chain;
import io.github.profetgit.veinminer.server.Groups;
import io.github.profetgit.veinminer.server.Hooks;
import io.github.profetgit.veinminer.server.Vein;
import java.util.ArrayDeque;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
*///?}

/**
 * The vein start on NeoForge and Forge: their break events fire before the block is removed and wear the tool before
 * removing it, so there is no match for Fabric's {@code PlayerBlockBreakEvents.AFTER}. The hook runs when
 * {@code destroyBlock} returns true and the block really changed, or returns false with the block gone: another mod broke
 * it from the break event and cancelled that ({@link io.github.profetgit.veinminer.server.Vein#cleared}). Fabric keeps its
 * own events; there this class is empty.
 */
@Mixin(ServerPlayerGameMode.class)
abstract class ServerPlayerGameModeMixin {
    //? if !fabric {
    /*@Shadow protected ServerLevel level;
    @Shadow @Final protected ServerPlayer player;

    // a stack, since another mod may break blocks from inside a break
    @Unique private final ArrayDeque<Object[]> veinminer$broken = new ArrayDeque<>();

    @Inject(method = "destroyBlock", at = @At("HEAD"))
    private void veinminer$before(BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        BlockState state = level.getBlockState(pos);
        veinminer$broken.push(new Object[] {state, level.getBlockEntity(pos), Groups.of(state.getBlock()) != null ? Chain.mark(level) : -1});
    }

    @Inject(method = "destroyBlock", at = @At("RETURN"))
    private void veinminer$after(BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        Object[] b = veinminer$broken.poll();
        if (b == null) return;
        BlockState before = (BlockState) b[0], now = level.getBlockState(pos);
        if (cir.getReturnValueZ() ? now != before : Vein.cleared(before, now)) Hooks.blockBroken(level, player, pos, before, (BlockEntity) b[1], (Integer) b[2]);
    }
    *///?}
}
