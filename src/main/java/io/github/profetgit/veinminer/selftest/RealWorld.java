package io.github.profetgit.veinminer.selftest;

import io.github.profetgit.veinminer.server.Chain;
import io.github.profetgit.veinminer.server.Config;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** A saved world: stands straight in front of one ore of a vein and mines it by hand with the chain on. */
final class RealWorld {
    static String at = "";
    private static final int BACK = 4;
    private static final float PITCH = 12f;
    private static BlockPos hit;
    private static Direction side;
    static float yaw;

    private RealWorld() {}

    /** A world from another version asks for a backup first: press "load now" (only a saved-world run ever sees this screen). */
    private static boolean skipped;

    static void skipBackup(net.minecraft.client.Minecraft mc) {
        if (skipped) return;
        net.minecraft.client.gui.screens.Screen screen = TestCompat.screen(mc);
        if (screen == null || !screen.getClass().getSimpleName().contains("BackupConfirm")) return;
        for (var child : screen.children()) {
            if (child instanceof net.minecraft.client.gui.components.AbstractButton b
                && b.getMessage().getContents() instanceof net.minecraft.network.chat.contents.TranslatableContents tc
                && tc.getKey().equals("selectWorld.backupJoinSkipButton")) {
                skipped = true;
                UiInput.press(b);
                return;
            }
        }
    }

    /** {@code at} = the ore to mine, "x_y_z"; the camera stands {@link #BACK} blocks off its open side, looking straight at it. */
    static void setup(MinecraftServer server) {
        Rig.server = server;
        Rig.player = server.getPlayerList().getPlayers().get(0);
        Rig.level = (net.minecraft.server.level.ServerLevel) Rig.player.level();
        Config.use(Config.Values.DEFAULTS);
        String[] a = at.split("_");
        hit = new BlockPos(Integer.parseInt(a[0].trim()), Integer.parseInt(a[1].trim()), Integer.parseInt(a[2].trim()));
        for (Direction d : Direction.Plane.HORIZONTAL) if (Rig.level.getBlockState(hit.relative(d)).isAir()) side = d;
        Rig.check("realworld: an ore with an open side", side != null, hit + " is " + Rig.level.getBlockState(hit));
        if (side == null) return;
        Rig.player.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        Rig.player.getAbilities().flying = false;
        Rig.player.onUpdateAbilities();
        Rig.player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_PICKAXE));
        BlockPos stand = hit.relative(side, BACK);
        yaw = side.getOpposite().toYRot();
        Rig.player.teleportTo(stand.getX() + 0.5, stand.getY(), stand.getZ() + 0.5);
        io.github.profetgit.veinminer.Veinminer.LOG.info("realworld: {} at {} from {} yaw {}", Rig.level.getBlockState(hit), hit, stand, yaw);
    }

    static void aim(net.minecraft.client.Minecraft mc) {
        mc.player.setYRot(yaw);
        mc.player.setXRot(PITCH);
        mc.player.yRotO = yaw;
        mc.player.xRotO = PITCH;
        mc.player.setYHeadRot(yaw);
    }

    /** Mines the ore the way a held mouse button does: the client's own break first, then the server's. */
    static boolean mine(net.minecraft.client.Minecraft mc) {
        if (hit == null || side == null) return true;
        mc.player.setShiftKeyDown(true);
        mc.options.keyShift.setDown(true);
        if (mc.level.getBlockState(hit).isAir()) {
            mc.options.keyShift.setDown(false);
            return true;
        }
        mc.gameMode.continueDestroyBlock(hit, side);
        return false;
    }

    static boolean done() {
        return Chain.count() == 0;
    }
}
