package io.github.profetgit.veinminer.selftest;

import io.github.profetgit.veinminer.server.Chain;
import io.github.profetgit.veinminer.server.Config;
import io.github.profetgit.veinminer.server.Fx;
import io.github.profetgit.veinminer.server.Tune;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.WallTorchBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * {@code chainview}: the chain animation in front of a first-person camera, one frame per client frame in
 * {@code frames/<subject>/}, for the contact sheet and the critic. Not part of {@code all}; select with {@code scene=chainview}
 * (or {@code chainview,cave} for one subject). The {@code still*} and {@code goldcube} subjects swap real blocks for resting
 * stand-ins under the same camera and write {@code scene.json} (camera and swapped faces) for {@code dev/colorpop.py faces}.
 */
final class ChainView {
    static final String[] SUBJECTS = {"small", "cave", "modded", "glow", "still", "stilldown", "stillturf", "goldcube", "board", "veinam", "veinpm", "veinfar", "veinsolo", "veinangle", "lava"};
    private static int VEIN = 30;

    static void vein(int n) {
        VEIN = n;
    }

    private static boolean still;
    private static String subject0 = "";
    private static volatile boolean swapped;
    private static int resting;
    private static Vec3 home;
    private static volatile boolean started;
    private static List<BlockPos> cells;
    private static Block ore;
    private static Item drop;
    private static Vec3 eye;
    private static float yaw, pitch;

    private ChainView() {}

    static void build(MinecraftServer server, String subject) {
        Rig.begin(server);
        if (home == null) home = Rig.player.position();
        Config.use(Config.Values.DEFAULTS);
        Tune.reset();
        started = false;
        still = subject.startsWith("still") || subject.equals("goldcube") || subject.equals("board");
        subject0 = subject;
        swapped = false;
        // rules first: "time set" sends the clock with the paused rate, otherwise the client's clock runs on until the next sync
//? if >=1.21.11 {
        command("gamerule advance_time false");
        command("gamerule advance_weather false");
//?} else {
        /*command("gamerule doDaylightCycle false");
        command("gamerule doWeatherCycle false");
*///?}
        command("time set " + (subject.equals("veinam") || subject.equals("veinfar") || subject.equals("veinsolo") ? "4800" : subject.equals("lava") ? "18000" : subject.equals("veinpm") || subject.equals("veinangle") ? "7200" : "noon"));
        command("weather clear");
        Rig.level.setRainLevel(0f);
        Rig.level.setThunderLevel(0f);
        Vec3 cam;
        Vec3 aim;
        switch (subject) {
            case "cave", "glow", "still", "stilldown", "stillturf", "goldcube" -> {
                Rig.cube(0, 0, 0, 12, 12, 12, Blocks.STONE);
                Rig.cube(1, 1, 5, 10, 5, 6, Blocks.AIR);
                if (subject.startsWith("still")) {
                    Rig.cube(5, 6, 8, 2, 6, 2, Blocks.AIR);
                    Rig.set(Rig.at(5, 3, 7), Blocks.LIGHT.defaultBlockState().setValue(net.minecraft.world.level.block.LightBlock.LEVEL, 3));
                } else if (!subject.equals("goldcube")) {
                    Rig.set(Rig.at(2, 3, 5), Blocks.WALL_TORCH.defaultBlockState().setValue(WallTorchBlock.FACING, Direction.SOUTH));
                    Rig.set(Rig.at(9, 3, 5), Blocks.WALL_TORCH.defaultBlockState().setValue(WallTorchBlock.FACING, Direction.SOUTH));
                }
                boolean glow = !subject.equals("cave");
                ore = subject.equals("goldcube") ? Blocks.GOLD_ORE : subject.startsWith("still") ? Blocks.COPPER_ORE : glow ? Blocks.DIAMOND_ORE : Blocks.COAL_ORE;
                drop = glow ? Items.DIAMOND : Items.COAL;
                cells = blob(5.5, 3.5, 3.0);
                cam = new Vec3(8.0, 1, 8.5);
                aim = new Vec3(5.5, 3.6, 5.0);
                if (subject.equals("goldcube")) {
                    cells = new ArrayList<>();
                    for (int x = 4; x <= 6; x++) for (int y = 1; y <= 3; y++) for (int z = 6; z <= 8; z++) cells.add(Rig.at(x, y, z));
                    cam = new Vec3(9.3, 3.2, 10.3);
                    aim = new Vec3(5.6, 2.4, 7.4);
                    // no sky shaft here: the open sides must get the same light after all 27 blocks have turned to air
                    Rig.set(Rig.at(9, 5, 10), Blocks.LIGHT.defaultBlockState().setValue(net.minecraft.world.level.block.LightBlock.LEVEL, 15));
                }
                if (subject.equals("stilldown")) {
                    cells = new ArrayList<>();
                    for (int x = 4; x <= 7; x++) for (int z = 6; z <= 8; z++) cells.add(Rig.at(x, 0, z));
                    cam = new Vec3(5.5, 4.2, 10.5);
                    aim = new Vec3(5.5, 0.5, 7.0);
                }
            }
            case "board" -> {
                // colour parity board: eight kinds of block on a floor against a wall, the left half in the sun, the right half
                // under a roof lit by a torch; every block is swapped for its resting stand-in at once
                Rig.cube(0, 0, 0, 14, 1, 10, Blocks.STONE);
                Rig.cube(0, 1, 0, 14, 6, 2, Blocks.STONE);
                Rig.cube(7, 5, 0, 7, 1, 10, Blocks.STONE);
                // an invisible light, not a torch: torch flames and smoke are random particles, and the pixel check needs still frames
                Rig.set(Rig.at(11, 3, 2), Blocks.LIGHT.defaultBlockState().setValue(net.minecraft.world.level.block.LightBlock.LEVEL, 14));
                BlockState[] kinds = {Blocks.STONE.defaultBlockState(), Blocks.GRASS_BLOCK.defaultBlockState(),
                    Blocks.OAK_LEAVES.defaultBlockState().setValue(net.minecraft.world.level.block.LeavesBlock.PERSISTENT, true),
                    Blocks.OAK_LOG.defaultBlockState().setValue(net.minecraft.world.level.block.RotatedPillarBlock.AXIS, Direction.Axis.X),
                    Blocks.GOLD_ORE.defaultBlockState(), Blocks.DIAMOND_ORE.defaultBlockState(), Blocks.GLASS.defaultBlockState(),
                    Blocks.OAK_PLANKS.defaultBlockState()};
                cells = new ArrayList<>();
                for (int i = 0; i < kinds.length; i++) {
                    Rig.set(Rig.at(2 + i, 1, 2), kinds[i]);
                    Rig.set(Rig.at(2 + i, 2, 2), kinds[kinds.length - 1 - i]);
                    cells.add(Rig.at(2 + i, 1, 2));
                    cells.add(Rig.at(2 + i, 2, 2));
                }
                ore = Blocks.STONE;
                drop = Items.COBBLESTONE;
                cam = new Vec3(10.5, 1, 7.5);
                aim = new Vec3(5.5, 1.6, 2.5);
            }
            case "veinam", "veinpm", "veinfar", "veinsolo", "veinangle", "lava" -> {
                // the director's clip: noon, facing due north, eyes level with the vein; the struck ore has another ore right behind it
                backdrop(Blocks.GRASS_BLOCK);
                if (subject.equals("lava")) Rig.cube(8, 0, 6, 3, 1, 2, Blocks.LAVA);
                ore = Blocks.IRON_ORE;
                drop = Items.RAW_IRON;
                // the struck ore (5,2,4) has plain stone right behind it
                List<BlockPos> wide = blob(5.5, 2.5, 3.2, VEIN + 1, List.of(Rig.at(5, 2, 3)));
                cells = new ArrayList<>(wide.subList(0, VEIN));
                if (!cells.contains(Rig.at(5, 2, 4))) {
                    cells.remove(cells.size() - 1);
                    cells.add(0, Rig.at(5, 2, 4));
                }
                cam = new Vec3(5.5, 1, 8.5);
                if (subject.equals("veinfar")) {
                    // out of mining reach (4.5): the vein is struck from the server, the player stands 8.5 blocks off
                    Rig.cube(0, 0, 12, 12, 1, 4, Blocks.GRASS_BLOCK);
                    cam = new Vec3(5.5, 1, 13.5);
                }
                aim = new Vec3(5.5, 2.6, 0);
                if (subject.equals("veinangle")) {
                    // out of reach and off to the side: about 9.5 blocks away, looking at the vein at an angle
                    Rig.cube(0, 0, 12, 16, 1, 4, Blocks.GRASS_BLOCK);
                    Rig.cube(12, 0, 5, 4, 1, 7, Blocks.GRASS_BLOCK);
                    cam = new Vec3(11.5, 1, 12.5);
                    aim = new Vec3(5.5, 2.6, 4.5);
                }
            }
            case "modded" -> {
                backdrop(Blocks.GRASS_BLOCK);
                cells = blob(7.0, 3.5, 3.0);
                ore = TestBlocks.tin;
                drop = TestBlocks.tin.asItem();
                for (BlockPos p : cells) Rig.set(p, TestBlocks.tin.defaultBlockState());
                for (BlockPos p : blob(2.5, 3.0, 3.0, 14, cells)) Rig.set(p, Blocks.COAL_ORE.defaultBlockState());
                cam = new Vec3(8.5, 1, 9.5);
                aim = new Vec3(5.0, 3.4, 5.0);
            }
            default -> {
                backdrop(Blocks.GRASS_BLOCK);
                ore = Blocks.COAL_ORE;
                drop = Items.COAL;
                cells = blob(5.5, 3.5, 3.0);
                cam = new Vec3(8.0, 1, 8.0);
                aim = new Vec3(5.5, 3.6, 5.0);
            }
        }
        if (subject.equals("still")) ore = Blocks.COPPER_ORE;
        if (!subject.equals("modded") && !subject.equals("board")) for (BlockPos p : cells) Rig.set(p, ore.defaultBlockState());
        // block-display stand-ins: tinted, layered and plain ground blocks
        if (subject.equals("stillturf")) {
            Block[] ground = {Blocks.GRASS_BLOCK, Blocks.CLAY, Blocks.DIRT, Blocks.PODZOL};
            for (int i = 0; i < cells.size(); i++) Rig.set(cells.get(i), ground[i % ground.length].defaultBlockState());
        }
        Rig.hold(Rig.pick(0, 0));
        Vec3 b = Vec3.atLowerCornerOf(Rig.base);
        Vec3 feet = b.add(cam);
        Rig.player.teleportTo(feet.x, feet.y, feet.z);
        eye = feet.add(0, Rig.player.getEyeHeight(), 0);
        Vec3 d = b.add(aim).subtract(eye);
        yaw = (float) Math.toDegrees(Math.atan2(-d.x, d.z));
        pitch = (float) -Math.toDegrees(Math.atan2(d.y, Math.hypot(d.x, d.z)));
        if ((subject.startsWith("vein") || subject.equals("lava")) && !subject.equals("veinangle")) {
            yaw = 180f;
            pitch = 0f;
        }
        // the server's own rotation too, or its next position sync nudges the camera mid-capture (a whole-frame change)
        Rig.player.setYRot(yaw);
        Rig.player.setXRot(pitch);
        Rig.player.setYHeadRot(yaw);
    }

    /** A stone wall (z 0-4) with a floor of {@code floor} in front of it and nothing above: daylight on the vein. */
    private static void backdrop(Block floor) {
        Rig.cube(0, 0, 0, 12, 12, 5, Blocks.STONE);
        Rig.cube(0, 0, 5, 12, 1, 7, floor);
    }

    private static List<BlockPos> blob(double cx, double cy, double cz) {
        return blob(cx, cy, cz, VEIN, List.of());
    }

    /** The {@code n} wall cells nearest the centre, jittered so the outline is not a sphere; the front layer (z 4) is always among them. */
    private static List<BlockPos> blob(double cx, double cy, double cz, int n, List<BlockPos> avoid) {
        List<BlockPos> all = new ArrayList<>();
        for (int x = 0; x < 12; x++) {
            for (int y = 1; y < 6; y++) {
                for (int z = 2; z <= 4; z++) {
                    BlockPos p = Rig.at(x, y, z);
                    if (!avoid.contains(p)) all.add(p);
                }
            }
        }
        Comparator<BlockPos> byDist = Comparator.comparingDouble(p -> {
            int x = p.getX() - Rig.base.getX(), y = p.getY() - Rig.base.getY(), z = p.getZ() - Rig.base.getZ();
            double jitter = ((x * 73856093 ^ y * 19349663 ^ z * 83492791) & 255) / 255.0 * 0.9;
            double dz = (z - cz) * 1.6;
            return Math.sqrt((x + 0.5 - cx) * (x + 0.5 - cx) + (y + 0.5 - cy) * (y + 0.5 - cy) * 1.4 + dz * dz) + jitter;
        });
        all.sort(byDist);
        return new ArrayList<>(all.subList(0, n));
    }

    private static void command(String cmd) {
        Rig.server.getCommands().performPrefixedCommand(Rig.player.createCommandSourceStack().withSuppressedOutput(), cmd);
    }

    static void aim(Minecraft mc) {
        if (subject0.equals("board")) {
            // deterministic frames for parity.py --exact: no cloud drift, no random block-light flicker
            mc.options.cloudStatus().set(net.minecraft.client.CloudStatus.OFF);
            io.github.profetgit.blocklook.Fixture.still(true);
            // a stray mouse event turned the camera once mid-capture: let go of the mouse
            mc.mouseHandler.releaseMouse();
            io.github.profetgit.veinminer.Veinminer.LOG.info("board still: rain {} thunder {}", mc.level.getRainLevel(1f), mc.level.getThunderLevel(1f));
//? if >=26.3 {
            io.github.profetgit.veinminer.Veinminer.LOG.info("board still: client clock {} server clock {} advance_time {}", mc.level.getOverworldClockTime(),
                Rig.level.getOverworldClockTime(), Rig.server.getGlobalGameRules().get(net.minecraft.world.level.gamerules.GameRules.ADVANCE_TIME));
//?}
            // the vignette eases toward the light at the eyes by 1 % a tick after the teleport: brightness steps for ~20 s
            net.minecraft.core.BlockPos at = net.minecraft.core.BlockPos.containing(mc.player.getX(), mc.player.getEyeY(), mc.player.getZ());
//? if >=26.1 {
            float lit = net.minecraft.client.renderer.Lightmap.getBrightness(mc.level.dimensionType(), mc.level.getMaxLocalRawBrightness(at));
//?} else {
            /*float lit = net.minecraft.client.renderer.LightTexture.getBrightness(mc.level.dimensionType(), mc.level.getMaxLocalRawBrightness(at));
*///?}
//? if >=26.2 {
            //? if <26.4 {
            mc.gui.hud.vignetteBrightness = net.minecraft.util.Mth.clamp(1f - lit, 0f, 1f);
            //?} else {
            /*mc.gui.hud.vignetteBrightness = Math.clamp(1f - lit, 0f, 1f);
            *///?}
//?} else {
            /*mc.gui.vignetteBrightness = net.minecraft.util.Mth.clamp(1f - lit, 0f, 1f);
*///?}
            mc.level.setRainLevel(0f);
            mc.level.setThunderLevel(0f);
        }
        mc.player.setYRot(yaw);
        mc.player.setXRot(pitch);
        mc.player.yRotO = yaw;
        mc.player.xRotO = pitch;
        mc.player.setYHeadRot(yaw);
    }

    /** Scene {@code hintview}: an add-on stops the vein, so no chain is expected. */
    static boolean vetoed;

    static void strike(MinecraftServer server) {
        if (still) {
            started = true;
            Thread t = new Thread(() -> {
                try {
                    Thread.sleep(1800);
                } catch (InterruptedException e) {
                    return;
                }
                server.execute(() -> {
                    List<BlockPos> front = cells.stream()
                        .filter(p -> subject0.equals("stilldown") || subject0.equals("goldcube") || subject0.equals("board") || p.getZ() == Rig.base.getZ() + 4).toList();
//? if >=26.3 {
                    io.github.profetgit.veinminer.Veinminer.LOG.info("board swap: server clock {}", Rig.level.getOverworldClockTime());
//?}
                    SelfTest.writeFrameFile(subject0, "scene.json", scene(front));
                    resting = front.size();
                    for (BlockPos p : front) {
                        BlockState state = Rig.level.getBlockState(p);
                        io.github.profetgit.veinminer.Veinminer.LOG.info("still swap {} {}", p, state.getBlock());
                        Rig.set(p, Blocks.AIR.defaultBlockState());
                        Fx.still(Rig.level, state, p);
                    }
                    swapped = true;
                });
            });
            t.setDaemon(true);
            t.start();
            return;
        }
        BlockPos hit = cells.stream().filter(p -> p.getZ() == Rig.base.getZ() + 4)
            .min(Comparator.comparingDouble(p -> p.distToCenterSqr(eye))).orElse(cells.get(0));
        // veinsolo: the plain game's own break of the same block (no sneak, so no vein), the light reference for the hole
        Rig.strike(hit, !subject0.equals("veinsolo"));
        if (subject0.equals("veinsolo")) {
            started = true;
            return;
        }
        if (!vetoed) Rig.check("chainview: chain started", Chain.count() == 1, "chains " + Chain.count() + " struck " + hit);
        started = true;
    }

    /** The camera and every open side of the blocks about to be swapped, all relative to the scene's base. */
    private static String scene(List<BlockPos> swap) {
        Vec3 e = Rig.player.getEyePosition().subtract(Vec3.atLowerCornerOf(Rig.base));
        List<String> faces = new ArrayList<>();
        for (BlockPos p : swap) {
            BlockPos r = p.subtract(Rig.base);
            for (Direction d : Direction.values()) {
                if (Rig.level.getBlockState(p.relative(d)).canOcclude()) continue;
                faces.add(String.format("[%d,%d,%d,\"%s\",\"%s\"]", r.getX(), r.getY(), r.getZ(), d.getName(),
                    net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(Rig.level.getBlockState(p).getBlock()).getPath()));
            }
        }
        return String.format(java.util.Locale.ROOT, "{\"eye\":[%f,%f,%f],\"yaw\":%f,\"pitch\":%f,\"shaders\":%b,\"faces\":[%s]}%n",
            e.x, e.y, e.z, yaw, pitch, io.github.profetgit.veinminer.client.render.ShaderPack.active(), String.join(",", faces));
    }

    static boolean done() {
        return started && Chain.count() == 0 && (!still || swapped);
    }

    static void finish(MinecraftServer server, String subject) {
        if (still) {
            Rig.eq("chainview " + subject + ": stand-ins resting", resting, Fx.liveCount());
            Fx.clear();
            leave();
            return;
        }
        Rig.eq("chainview " + subject + ": vein of " + VEIN + " all broke", VEIN, Rig.air(cells));
        int items = 0;
        double near = 1e9, far = 0, lowest = 1e9;
        for (ItemEntity e : Rig.level.getEntitiesOfClass(ItemEntity.class, Rig.box())) {
            if (e.getItem().getItem() != drop) continue;
            items += e.getItem().getCount();
            double dist = e.position().distanceTo(eye);
            near = Math.min(near, dist);
            far = Math.max(far, dist);
            lowest = Math.min(lowest, e.getY() - Rig.base.getY());
        }
        Rig.check("chainview " + subject + ": loot is " + VEIN + " items", items == VEIN, "items " + items + " from the eyes " + String.format("%.1f-%.1f", near, far) + " lowest y " + String.format("%.2f", lowest));
        Rig.eq("chainview " + subject + ": no tracked fx left", 0, Fx.liveCount());
        leave();
    }

    private static void leave() {
        Rig.grab();
        Rig.clear();
        Rig.player.teleportTo(home.x, home.y, home.z);
    }
}
