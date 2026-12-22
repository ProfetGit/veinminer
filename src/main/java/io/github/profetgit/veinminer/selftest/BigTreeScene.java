package io.github.profetgit.veinminer.selftest;

import io.github.profetgit.veinminer.server.Config;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** {@code bigtree}: a 2x2 trunk 30 logs tall, felled from its bottom log with {@code spruce_log} as a custom block, filmed from the side. */
final class BigTreeScene {
    private static List<BlockPos> cells;
    private static float pitch;

    private BigTreeScene() {}

    static void add(Script s) {
        s.server(BigTreeScene::setup)
            .waitTicks(100)
            .run(BigTreeScene::aim)
            .waitTicks(20)
            .capture("bigtree", 3000)
            .waitTicks(20)
            .server(server -> Rig.strike(cells.get(0), true))
            .waitTicks(120)
            .stopCapture()
            .until("bigtree frames written", 600, mc -> !SelfTest.capturing())
            .server(server -> Rig.eq("bigtree: all 120 logs came out", cells.size(), Rig.air(cells)));
    }

    private static void setup(MinecraftServer server) {
        Rig.begin(server);
        Config.use(Config.Values.DEFAULTS.maxBlocks(256).customBlocks(List.of("minecraft:spruce_log")));
        Rig.cube(0, -1, 0, 12, 1, 34, Blocks.GRASS_BLOCK);
        cells = Rig.cube(5, 0, 4, 2, 30, 2, Blocks.SPRUCE_LOG);
        Rig.player.setGameMode(GameType.SURVIVAL);
        Rig.player.getAbilities().flying = false;
        Rig.player.onUpdateAbilities();
        Rig.hold(new ItemStack(Items.NETHERITE_AXE));
        Vec3 feet = Vec3.atLowerCornerOf(Rig.base).add(6, 0, 33);
        Rig.player.teleportTo(feet.x, feet.y, feet.z);
        Vec3 d = Vec3.atLowerCornerOf(Rig.base).add(6, 14, 6).subtract(feet.add(0, Rig.player.getEyeHeight(), 0));
        pitch = (float) -Math.toDegrees(Math.atan2(d.y, Math.hypot(d.x, d.z)));
        Rig.player.setYRot(180f);
        Rig.player.setXRot(pitch);
    }

    private static void aim(Minecraft mc) {
        mc.player.setYRot(180f);
        mc.player.setXRot(pitch);
        mc.player.yRotO = 180f;
        mc.player.xRotO = pitch;
        mc.player.setYHeadRot(180f);
    }
}
