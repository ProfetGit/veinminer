package io.github.profetgit.veinminer.selftest;

import io.github.profetgit.veinminer.server.Config;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** {@code sneakhint}: an ore mined without sneaking, filmed, and what the client's action bar says. Reads the 26.x hud by name. */
final class SneakHintScene {
    private static List<BlockPos> cells;
    private static BlockPos hit;
    private static float pitch;

    private SneakHintScene() {}

    static void add(Script s) {
        s.server(SneakHintScene::setup)
            .waitTicks(60)
            .run(mc -> clearBar(mc))
            .server(server -> {
                Rig.set(Rig.at(1, 9, 10), Blocks.IRON_ORE.defaultBlockState());
                Rig.strike(Rig.at(1, 9, 10), false);
            })
            .waitTicks(15)
            .check("sneakhint: lone ore, no hint", SneakHintScene::quiet)
            .run(mc -> clearBar(mc))
            .server(server -> {
                Config.use(Config.Values.DEFAULTS.feedback(false));
                Rig.cube(1, 9, 10, 2, 1, 1, Blocks.IRON_ORE);
                Rig.strike(Rig.at(1, 9, 10), false);
            })
            .waitTicks(15)
            .check("sneakhint: messages off, no hint", SneakHintScene::quiet)
            .server(server -> {
                Rig.set(Rig.at(2, 9, 10), Blocks.AIR.defaultBlockState());
                Rig.grab();
                Config.use(Rig.PLAIN);
            })
            .waitTicks(20)
            .run(SneakHintScene::aim)
            .waitTicks(20)
            .run(mc -> clearBar(mc))
            .capture("sneakhint", 3000)
            .waitTicks(15)
            .until("the ore to break", 200, SneakHintScene::mine)
            .waitTicks(50)
            .server(server -> Rig.eq("sneakhint: no vein without sneak", 1, Rig.air(cells)))
            .check("sneakhint: hint shown", mc -> {
                String text = bar(mc);
                return text != null && text.startsWith("Hold ") && text.endsWith(" to mine the whole vein") && !text.contains("key.") ? null : "action bar: " + text;
            })
            .waitTicks(10)
            .stopCapture()
            .until("sneakhint frames written", 600, mc -> !SelfTest.capturing())
            .run(mc -> clearBar(mc))
            .server(server -> Rig.strike(cells.get(1), false))
            .waitTicks(15)
            .check("sneakhint: not twice in a minute", SneakHintScene::quiet)
            .server(server -> {
                Config.use(Rig.PLAIN);
                Rig.strike(cells.get(2), true);
                Rig.eq("sneakhint: sneaking mines the whole vein", cells.size(), Rig.air(cells));
            })
            .waitTicks(15)
            .run(mc -> clearBar(mc))
            .server(server -> {
                expire();
                Config.use(Config.Values.DEFAULTS);
                Rig.cube(1, 9, 10, 2, 1, 1, Blocks.IRON_ORE);
                Rig.strike(Rig.at(1, 9, 10), false);
            })
            .waitTicks(15)
            .check("sneakhint: no hint after a vein", SneakHintScene::quiet);
    }

    /** {@code sneakfilm}: the clip for a person. One ore without sneak (the hint), then one with sneak held, animation on, both mined client-side. */
    static void film(Script s) {
        s.server(SneakHintScene::setup)
            .waitTicks(260)
            .run(SneakHintScene::aim)
            .waitTicks(20)
            .run(mc -> clearBar(mc))
            .capture("sneakfilm", 6000)
            .waitTicks(25)
            .until("the first ore to break", 200, SneakHintScene::mine)
            .waitTicks(75)
            .check("sneakfilm: hint shown", mc -> {
                String text = bar(mc);
                return text != null && text.contains("whole vein") ? null : "action bar: " + text;
            })
            .server(server -> {
                Rig.eq("sneakfilm: no vein without sneak", 1, Rig.air(cells));
                hit = Rig.at(4, 2, 4);
            });
        for (int i = 1; i <= 12; i++) {
            float t = i / 12f;
            s.run(mc -> look(mc, t * t * (3 - 2 * t))).waitTicks(1);
        }
        s.run(mc -> mc.options.keyShift.setDown(true))
            .waitTicks(15)
            .until("the second ore to break", 200, SneakHintScene::mine)
            .waitTicks(90)
            .run(mc -> mc.options.keyShift.setDown(false))
            .stopCapture()
            .server(server -> Rig.eq("sneakfilm: the whole vein came out", cells.size(), Rig.air(cells)));
    }

    private static void look(Minecraft mc, float t) {
        Vec3 d = Vec3.atLowerCornerOf(Rig.base).add(4.5, 2.5, 5).subtract(mc.player.getEyePosition());
        float yaw = (float) Math.toDegrees(Math.atan2(-d.x, d.z));
        if (yaw < 0) yaw += 360f;
        float to = (float) -Math.toDegrees(Math.atan2(d.y, Math.hypot(d.x, d.z)));
        float y = 180f + (yaw - 180f) * t, p = pitch + (to - pitch) * t;
        mc.player.setYRot(y);
        mc.player.setXRot(p);
        mc.player.yRotO = y;
        mc.player.xRotO = p;
        mc.player.setYHeadRot(y);
    }

    private static void setup(MinecraftServer server) {
        Rig.begin(server);
        Config.use(Config.Values.DEFAULTS);
//? if >=1.21.11 {
        command("gamerule advance_time false");
        command("gamerule advance_weather false");
//?} else {
        /*command("gamerule doDaylightCycle false");
        command("gamerule doWeatherCycle false");
*///?}
        command("time set noon");
        command("weather clear");
        Rig.cube(0, 0, 0, 12, 8, 5, Blocks.STONE);
        Rig.cube(0, 0, 5, 12, 1, 7, Blocks.GRASS_BLOCK);
        cells = new ArrayList<>();
        cells.addAll(Rig.cube(4, 2, 4, 3, 2, 1, Blocks.IRON_ORE));
        hit = Rig.at(5, 2, 4);
        cells.remove(hit);
        cells.add(0, hit);
        Rig.player.setGameMode(GameType.SURVIVAL);
        Rig.player.getAbilities().flying = false;
        Rig.player.onUpdateAbilities();
        Rig.hold(Rig.pick(0, 0));
        Vec3 feet = Vec3.atLowerCornerOf(Rig.base).add(5.5, 1, 8.3);
        Rig.player.teleportTo(feet.x, feet.y, feet.z);
        Vec3 d = Vec3.atLowerCornerOf(Rig.base).add(5.5, 2.6, 5).subtract(feet.add(0, Rig.player.getEyeHeight(), 0));
        pitch = (float) -Math.toDegrees(Math.atan2(d.y, Math.hypot(d.x, d.z)));
        Rig.player.setYRot(180f);
        Rig.player.setXRot(pitch);
        Rig.player.setYHeadRot(180f);
    }

    private static void command(String cmd) {
        Rig.server.getCommands().performPrefixedCommand(Rig.player.createCommandSourceStack().withSuppressedOutput(), cmd);
    }

    private static void aim(Minecraft mc) {
        mc.player.setYRot(180f);
        mc.player.setXRot(pitch);
        mc.player.yRotO = 180f;
        mc.player.xRotO = pitch;
        mc.player.setYHeadRot(180f);
    }

    private static boolean mine(Minecraft mc) {
        if (mc.level.getBlockState(hit).isAir()) return true;
        mc.gameMode.continueDestroyBlock(hit, Direction.SOUTH);
        return false;
    }

    private static Object hud(Minecraft mc) throws ReflectiveOperationException {
        Object gui = Minecraft.class.getField("gui").get(mc);
        for (Field f : gui.getClass().getFields()) if (f.getName().equals("hud")) return f.get(gui);
        return gui;
    }

    private static Field field(Minecraft mc) throws ReflectiveOperationException {
        Field f = hud(mc).getClass().getDeclaredField("overlayMessageString");
        f.setAccessible(true);
        return f;
    }

    private static String bar(Minecraft mc) {
        try {
            Object c = field(mc).get(hud(mc));
            return c == null ? null : ((net.minecraft.network.chat.Component) c).getString();
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    private static void clearBar(Minecraft mc) {
        try {
            field(mc).set(hud(mc), null);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    private static String quiet(Minecraft mc) {
        String text = bar(mc);
        return text == null || !text.contains("whole vein") ? null : "action bar: " + text;
    }

    /** Lets the once-a-minute limit pass, so only "this player has had a vein" can hold the hint back. By name: the scene also runs on code without the hint. */
    private static void expire() {
        try {
            Class.forName("io.github.profetgit.veinminer.server.SneakHint").getMethod("expire").invoke(null);
        } catch (ReflectiveOperationException e) {
            io.github.profetgit.veinminer.Veinminer.LOG.info("sneakhint: no hint limit to expire");
        }
    }
}
