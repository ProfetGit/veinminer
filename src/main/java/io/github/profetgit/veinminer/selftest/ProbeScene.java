package io.github.profetgit.veinminer.selftest;

//? if fabric && >=26.3 {
import io.github.profetgit.blocklook.Probe;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * {@code probe-board} and {@code probe-sweep}: BlockLook's bitwise vertex proof (Probe) on the board's eight block kinds and on every
 * vanilla block state with a model. Reports: {@code probe/*.json} in the run's out dir. Not part of {@code all}.
 */
final class ProbeScene {
    private static final int COLS = 28, GAP = 3, FLOOR_Y = 14;
    private static BlockPos base;
    private static List<BlockPos> boardCells;
    private static int differ, states, exact, skipped, drifted;

    private ProbeScene() {}

    static boolean wanted(String only, String name) {
        return filterOf(only, name) != null;
    }

    /** {@code probe-sweep} alone, or {@code probe-sweep:<regex>} to probe only the blocks whose id path matches (one comma-free token). */
    private static String filterOf(String only, String name) {
        for (String t : only.split(",")) {
            if (t.equals(name)) return "";
            if (t.startsWith(name + ":")) return t.substring(name.length() + 1);
        }
        return null;
    }

    private static Path out(String name) {
        return Path.of(System.getProperty("veinminer.selftest"), "probe", name + ".json");
    }

    private static void command(MinecraftServer server, String cmd) {
        var player = server.getPlayerList().getPlayers().get(0);
        server.getCommands().performPrefixedCommand(player.createCommandSourceStack().withSuppressedOutput(), cmd);
    }

    private static void weather(MinecraftServer server) {
        command(server, "time set noon");
        command(server, "weather clear");
        command(server, "gamerule advance_time false");
        command(server, "gamerule advance_weather false");
        command(server, "tick freeze");
    }

    private static void set(MinecraftServer server, BlockPos p, BlockState s) {
        server.getPlayerList().getPlayers().get(0).level().setBlock(p, s, 2 | 16);
    }

    static void board(Script s) {
        s.server(server -> {
                weather(server);
                var player = server.getPlayerList().getPlayers().get(0);
                base = player.blockPosition().offset(-6, 14, -6);
                for (int x = 0; x < 14; x++) {
                    for (int z = 0; z < 10; z++) {
                        for (int y = 0; y < 7; y++) set(server, base.offset(x, y, z), Blocks.AIR.defaultBlockState());
                        set(server, base.offset(x, 0, z), Blocks.STONE.defaultBlockState());
                    }
                    for (int y = 1; y < 7; y++) for (int z = 0; z < 2; z++) set(server, base.offset(x, y, z), Blocks.STONE.defaultBlockState());
                }
                for (int x = 7; x < 14; x++) for (int z = 0; z < 10; z++) set(server, base.offset(x, 5, z), Blocks.STONE.defaultBlockState());
                set(server, base.offset(11, 3, 2), Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, 14));
                BlockState[] kinds = {Blocks.STONE.defaultBlockState(), Blocks.GRASS_BLOCK.defaultBlockState(),
                    Blocks.OAK_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true),
                    Blocks.OAK_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.X),
                    Blocks.GOLD_ORE.defaultBlockState(), Blocks.DIAMOND_ORE.defaultBlockState(), Blocks.GLASS.defaultBlockState(),
                    Blocks.OAK_PLANKS.defaultBlockState()};
                boardCells = new ArrayList<>();
                for (int i = 0; i < kinds.length; i++) {
                    set(server, base.offset(2 + i, 1, 2), kinds[i]);
                    set(server, base.offset(2 + i, 2, 2), kinds[kinds.length - 1 - i]);
                    boardCells.add(base.offset(2 + i, 1, 2));
                    boardCells.add(base.offset(2 + i, 2, 2));
                }
            })
            .waitTicks(80)
            .run(mc -> runProbe(mc, "probe-board", boardCells));
    }

    static void sweep(Script s, String only) {
        String filter = filterOf(only, "probe-sweep");
        List<BlockState> all = new ArrayList<>();
        for (Block b : BuiltInRegistries.BLOCK) {
            if (!filter.isEmpty() && !BuiltInRegistries.BLOCK.getKey(b).getPath().matches(filter)) continue;
            for (BlockState st : b.getStateDefinition().getPossibleStates()) if (st.getRenderShape() == RenderShape.MODEL) all.add(st);
        }
        int per = COLS * COLS;
        int batches = (all.size() + per - 1) / per;
        s.run(mc -> {
            differ = states = exact = skipped = drifted = 0;
            io.github.profetgit.veinminer.Veinminer.LOG.info("probe-sweep: {} states with a model in {} batches", all.size(), batches);
        });
        s.server(server -> {
            weather(server);
            var player = server.getPlayerList().getPlayers().get(0);
            base = player.blockPosition().offset(-COLS * GAP / 2, FLOOR_Y, -COLS * GAP / 2);
            for (int x = 0; x < COLS * GAP; x++) {
                for (int z = 0; z < COLS * GAP; z++) {
                    set(server, base.offset(x, 0, z), Blocks.STONE.defaultBlockState());
                    for (int y = 1; y < 4; y++) set(server, base.offset(x, y, z), Blocks.AIR.defaultBlockState());
                }
            }
        }).waitTicks(60);
        for (int b = 0; b < batches; b++) {
            int batch = b;
            List<BlockState> part = all.subList(batch * per, Math.min(all.size(), (batch + 1) * per));
            List<BlockPos> cells = new ArrayList<>();
            s.server(server -> {
                    cells.clear();
                    for (int x = 0; x < COLS; x++) for (int z = 0; z < COLS; z++) set(server, base.offset(x * GAP, 1, z * GAP), Blocks.AIR.defaultBlockState());
                })
                .waitTicks(30)
                .server(server -> {
                    for (int i = 0; i < part.size(); i++) {
                        BlockPos p = base.offset(i % COLS * GAP, 1, i / COLS * GAP);
                        set(server, p, part.get(i));
                        cells.add(p);
                    }
                })
                .waitTicks(60)
                .run(mc -> {
                    List<BlockPos> kept = new ArrayList<>();
                    for (int i = 0; i < cells.size(); i++) {
                        if (mc.level.getBlockState(cells.get(i)) == part.get(i)) kept.add(cells.get(i));
                        else if (drifted++ < 25) io.github.profetgit.veinminer.Veinminer.LOG.info("probe-sweep drift {}: wanted {} found {}", cells.get(i), part.get(i), mc.level.getBlockState(cells.get(i)));
                    }
                    runProbe(mc, "probe-sweep-" + String.format("%02d", batch), kept);
                });
        }
        s.server(server -> command(server, "tick unfreeze"));
        s.run(mc -> SelfTest.record("probe-sweep", differ == 0 && states > 0,
            "BlockLook probe: " + states + " states, " + exact + " exact, " + differ + " differ (" + skipped + " skipped, " + drifted + " changed in the world before the probe)"));
    }

    private static void runProbe(Minecraft mc, String name, List<BlockPos> cells) {
        try {
            Probe.Result r = Probe.run(mc.level, cells, out(name));
            states += r.states();
            exact += r.exact();
            differ += r.differ();
            skipped += r.skipped();
            if (name.equals("probe-board")) SelfTest.record(name, r.differ() == 0 && r.states() > 0, r.summary());
        } catch (Exception e) {
            SelfTest.record(name, false, e.toString());
        }
    }
}
//?} else {
/*final class ProbeScene {
    private ProbeScene() {}

    static boolean wanted(String only, String name) {
        return false;
    }

    static void board(Script s) {}

    static void sweep(Script s, String only) {}
}
*///?}
