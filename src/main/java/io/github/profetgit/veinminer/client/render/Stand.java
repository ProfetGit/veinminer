package io.github.profetgit.veinminer.client.render;

import io.github.profetgit.blocklook.BlockLook;
import io.github.profetgit.veinminer.core.StandKeys;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import com.mojang.blaze3d.vertex.PoseStack;
import io.github.profetgit.blocklook.LookPass;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;
//? if >=1.21.11 {
import net.minecraft.client.renderer.SubmitNodeCollector;
//?} else {
/*import net.minecraft.client.renderer.MultiBufferSource;
*///?}

/**
 * Chain stand-ins through BlockLook. A resting stand-in is the real block: the client holds the cell (the server's air waits) and
 * draws nothing. The first frame the stand-in leaves its cell the hold is released and BlockLook draws the copy.
 */
public final class Stand {
    private static final Long2ObjectOpenHashMap<BlockState> HELD = new Long2ObjectOpenHashMap<>();

    private Stand() {
    }

    public static BlockPos home(double x, double y, double z, int mark) {
        int[] n = StandKeys.cell(mark);
        return BlockPos.containing(Math.round(x) - n[0] + 0.5, Math.round(y) - n[1] + 0.5, Math.round(z) - n[2] + 0.5);
    }

    /** A marked stand-in arrived (its data comes before the server's block change): keep the real block. */
    public static void arrived(double x, double y, double z, int mark) {
        var level = Minecraft.getInstance().level;
        if (level == null || !StandKeys.isMark(mark)) return;
        BlockPos home = home(x, y, z, mark);
        BlockState real = level.getBlockState(home);
        if (real.isAir()) return;
        HELD.put(home.asLong(), real);
        BlockLook.hold(home);
    }

//? if >=1.20.5 {
    private static org.joml.Quaternionf viewToWorld() {
        return null;
    }
//?} else {
/*    private static org.joml.Quaternionf viewToWorld() {
        return new org.joml.Quaternionf(Minecraft.getInstance().gameRenderer.getMainCamera().rotation()).rotateY((float) Math.PI);
    }
*///?}

//? if >=1.21.11 {
    /** @return false: the old path draws it */
    public static boolean draw(BlockState block, double x, double y, double z, int mark, boolean centred, PoseStack pose,
                               SubmitNodeCollector collector, int outline) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return false;
        BlockPos home = home(x, y, z, mark);
        long key = home.asLong();
        BlockState real = HELD.get(key);
        BlockState state = real != null ? real : block;
        if (state == null || state.isAir()) return false;
        pose.pushPose();
        if (centred) pose.translate(-0.5f, -0.5f, -0.5f);
//? if >=26.2 {
        Vec3 cam = mc.gameRenderer.mainCamera().position();
//?} else {
/*        Vec3 cam = mc.gameRenderer.getMainCamera().position();
*///?}
        Matrix4f m = pose.last().pose();
        float moved = 0f;
        Vector3f v = new Vector3f();
        for (int i = 0; i < 8; i++) {
            int cx = i & 1, cy = i >> 1 & 1, cz = i >> 2 & 1;
            m.transformPosition(cx, cy, cz, v);
            double dx = v.x - (home.getX() + cx - cam.x), dy = v.y - (home.getY() + cy - cam.y), dz = v.z - (home.getZ() + cz - cam.z);
            moved = Math.max(moved, (float) Math.sqrt(dx * dx + dy * dy + dz * dz));
        }
        if (moved < 1e-3f && real != null && mc.level.getBlockState(home) == real) {
            pose.popPose();
            return true;
        }
        BlockLook.leave(home);
        if (real != null) {
            HELD.remove(key);
            BlockLook.release(home);
        }
        boolean drawn = BlockLook.draw(state, home, pose, LookPass.of(collector, outline), moved, 0f);
        pose.popPose();
        return drawn;
    }
//?} else {
/*    // before 1.20.5 the level's pose stack carries the camera rotation: a corner's view-space offset is turned back to world space first.
    // The pass is flushed after every copy (one endBatch per render type per stand-in), not once per frame.
    public static boolean draw(BlockState block, double x, double y, double z, int mark, boolean centred, PoseStack pose,
                               MultiBufferSource buffers) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return false;
        BlockPos home = home(x, y, z, mark);
        long key = home.asLong();
        BlockState real = HELD.get(key);
        BlockState state = real != null ? real : block;
        if (state == null || state.isAir()) return false;
        pose.pushPose();
        if (centred) pose.translate(-0.5f, -0.5f, -0.5f);
        net.minecraft.client.Camera camera = mc.gameRenderer.getMainCamera();
        Vec3 cam = camera.getPosition();
        org.joml.Quaternionf toWorld = viewToWorld();
        Matrix4f m = pose.last().pose();
        float moved = 0f;
        Vector3f v = new Vector3f();
        for (int i = 0; i < 8; i++) {
            int cx = i & 1, cy = i >> 1 & 1, cz = i >> 2 & 1;
            m.transformPosition(cx, cy, cz, v);
            if (toWorld != null) toWorld.transform(v);
            double dx = v.x - (home.getX() + cx - cam.x), dy = v.y - (home.getY() + cy - cam.y), dz = v.z - (home.getZ() + cz - cam.z);
            moved = Math.max(moved, (float) Math.sqrt(dx * dx + dy * dy + dz * dz));
        }
        if (moved < 1e-3f && real != null && mc.level.getBlockState(home) == real) {
            pose.popPose();
            return true;
        }
        BlockLook.leave(home);
        if (real != null) {
            HELD.remove(key);
            BlockLook.release(home);
        }
        LookPass pass = LookPass.of(buffers);
        boolean drawn = BlockLook.draw(state, home, pose, pass, moved, 0f);
        pass.flush();
        pose.popPose();
        return drawn;
    }
*///?}
}
