package io.github.profetgit.veinminer.selftest;

import io.github.profetgit.veinminer.platform.Platform;
import io.github.profetgit.veinminer.server.Config;
import java.util.List;

final class Scenarios {
    private Scenarios() {}

    static Script build() {
        Script s = new Script();
        String only = System.getProperty("veinminer.selftest.scene", "all");
        if (ScreenScene.wanted(only)) ScreenScene.title(s);
        if (UiScenes.wanted(only)) UiScenes.title(s);
        if (ConfigButtonScene.wanted(only)) ConfigButtonScene.title(s);
        String saved = System.getProperty("veinminer.selftest.world", "");
        if (saved.indexOf('@') >= 0) {
            RealWorld.at = saved.substring(saved.indexOf('@') + 1);
            saved = saved.substring(0, saved.indexOf('@'));
        }
        final String savedName = saved;
        s.run(mc -> {
            if (savedName.isEmpty()) TestCompat.createWorld(mc, "veinminertest-" + System.currentTimeMillis());
//? if >=1.21.1 {
            else mc.createWorldOpenFlows().openWorld(savedName, () -> { });
//?} else {
/*            else mc.createWorldOpenFlows().loadLevel(mc.screen, savedName);
*///?}
        })
            .until("world to load", 2400, mc -> {
                RealWorld.skipBackup(mc);
                return mc.player != null && mc.level != null && TestCompat.screen(mc) == null;
            })
            .waitTicks(40)
            .check("world loaded", mc -> mc.player.isAlive() ? null : "player not alive");
        if (only.equals("all") || only.contains("smoke")) smoke(s);
        if (ScreenScene.wanted(only)) ScreenScene.world(s);
        if (ScreenScene.pickerWanted(only)) ScreenScene.picker(s);
        if (UiScenes.wanted(only)) UiScenes.world(s);
        if (ConfigButtonScene.wanted(only)) ConfigButtonScene.world(s);
        if (PreviewScenes.wanted(only)) PreviewScenes.world(s);
        if (only.equals("all") || only.contains("modded")) s.server(Modded::run);
        if (only.equals("all") || only.contains("fair")) s.server(Fair::run);
        if (only.contains("addonjar")) s.server(AddonJar::run);
        if (only.equals("all") || List.of(only.split(",")).contains("chain")) {
            s.server(ChainScene::manual)
                .server(ChainScene::realStart)
                .run(mc -> {
                    mc.player.setYRot(180f);
                    mc.player.setXRot(8f);
                })
                .capture("chain", 150)
                .until("the real chain to end", 800, mc -> ChainScene.realDone())
                .until("chain frames written", 600, mc -> !SelfTest.capturing())
                .server(ChainScene::realCheck);
        }
        if (only.contains("realworld")) {
            s.server(RealWorld::setup)
                .waitTicks(60)
                .run(RealWorld::aim)
                .waitTicks(20)
                .capture("realworld", 3000)
                .waitTicks(6)
                .until("the ore to break", 200, RealWorld::mine)
                .waitTicks(5)
                .until("the vein to end", 900, mc -> RealWorld.done())
                .waitTicks(50)
                .stopCapture()
                .until("frames written", 600, mc -> !SelfTest.capturing());
        } else if (only.contains("real")) s.server(RealMods::run).waitTicks(20);
        if (only.contains("demo")) s.server(Demo::build).waitTicks(100);
        if (only.contains("perf")) {
            s.server(Perf::warm).waitTicks(20);
            for (int i = 0; i < 3; i++) {
                s.server(Perf::startRun).until("the perf chain to end", 800, mc -> Perf.done()).waitTicks(10).server(Perf::endRun).waitTicks(10);
            }
            s.server(Perf::report);
        }
        if (only.contains("chainview")) {
            for (String subject : ChainView.SUBJECTS) {
                if (only.equals("chainview") || only.contains(subject)) chainView(s, subject);
            }
        }
        if (only.contains("chainperf")) chainPerf(s);
        if (ProbeScene.wanted(only, "probe-board")) ProbeScene.board(s);
        if (ProbeScene.wanted(only, "probe-sweep")) ProbeScene.sweep(s, only);
        if (only.equals("all") || only.contains("groups")) {
            s.server(GroupsScene::run)
                .server(GroupsScene::startReload)
                .until("the data reload", 1200, mc -> GroupsScene.reloaded())
                .waitTicks(5)
                .server(GroupsScene::afterReload);
        }
        if (only.equals("all") || only.contains("blockentity")) s.server(BlockEntityScene::run);
        if (only.equals("all") || only.contains("ground")) {
            s.server(GroundScene::instant);
            for (String name : GroundScene.LIVE) {
                s.server(server -> GroundScene.start(server, name))
                    .until("the ground case " + name, 900, mc -> GroundScene.poll(mc, name))
                    .server(server -> GroundScene.finish(server, name));
            }
        }
        if (M4.want(only, "tools")) s.server(ToolsScene::run);
        if (only.equals("all") || List.of(only.split(",")).contains("custom")) {
            s.server(CustomScene::run).server(CustomScene::edit).waitTicks(60).server(CustomScene::checkEdit);
        }
        if (M4.want(only, "conflict")) s.server(Gates::conflict);
        if (M4.want(only, "fake")) s.server(Gates::fake);
        if (M4.want(only, "claims")) s.server(Gates::claims);
        if (M4.want(only, "takeover")) s.server(TakeoverScene::run);
        if (List.of(only.split(",")).contains("jdt")) s.server(JdtScene::run);
        if (List.of(only.split(",")).contains("jdtview")) jdtView(s);
        if (List.of(only.split(",")).contains("hintview")) hintView(s, false);
        if (List.of(only.split(",")).contains("hintviewon")) hintView(s, true);
        if (List.of(only.split(",")).contains("sneakhint")) SneakHintScene.add(s);
        if (List.of(only.split(",")).contains("sneakfilm")) SneakHintScene.film(s);
        if (List.of(only.split(",")).contains("bigtree")) BigTreeScene.add(s);
        if (M4.want(only, "lag")) s.server(Gates::lag);
        if (M4.want(only, "players")) s.server(Persist::players);
        if (M4.want(only, "config_reload")) {
            s.server(Persist::configEdit).waitTicks(60)
                .server(Persist::configCheckEdit).waitTicks(60)
                .server(Persist::configCheckBroken).waitTicks(60)
                .server(Persist::configCheckFixed);
        }
        if (M4.want(only, "hooks")) {
            s.server(Gates::hooksInstall)
                .until("the add-on's loaded function", 800, mc -> Gates.hooksLoaded()).waitTicks(10)
                .server(Gates::hooksCheck).waitTicks(80)
                .server(Gates::hooksGone);
        }
        if (only.equals("enchanted") || List.of(only.split(",")).contains("enchanted")) EnchantedAddon.build(s);
        // the 1.3.3 data pack cannot load from 26.4 on (its predicate no longer parses), so nothing is left to migrate from
//? if <26.4 {
        if (M4.want(only, "migrate")) {
            s.server(Persist::migrateInstall).waitTicks(100)
                .server(Persist::migrateRun).waitTicks(100)
                .server(Persist::migrateAfter);
        }
//?}
        if (M4.want(only, "crash")) {
            s.server(Crash::crash)
                .server(Crash::unloadStart)
                .until("the far chain to end", 800, mc -> Crash.unloadDone()).waitTicks(40)
                .server(Crash::unloadCheck);
        }
        return s;
    }

    /** A vein struck with the Just Dire Things paxel, filmed as {@code chainview} films one. */
    private static void jdtView(Script s) {
        s.server(server -> ChainView.build(server, "veinpm"))
            .server(JdtScene::equip)
            .waitTicks(80)
            .run(ChainView::aim)
            .waitTicks(20)
            .capture("jdtview", 600)
            .waitTicks(20)
            .server(ChainView::strike)
            .waitTicks(80)
            .stopCapture()
            .until("jdtview frames written", 600, mc -> !SelfTest.capturing())
            .server(server -> ChainView.finish(server, "veinpm"));
    }

    /** Messages off (or on), a plain pickaxe and the Enchanted Veinminer jar: one sneak-struck ore, filmed. */
    private static void hintView(Script s, boolean messages) {
        s.server(server -> ChainView.build(server, "veinpm"))
            .server(server -> Config.use(Config.Values.DEFAULTS.feedback(messages)))
            .waitTicks(80)
            .run(ChainView::aim)
            .server(server -> ChainView.vetoed = true)
            .waitTicks(20)
            .capture("hintview", 150)
            .waitTicks(10)
            .server(ChainView::strike)
            .until("hintview frames written", 1200, mc -> !SelfTest.capturing())
            .server(server -> Rig.eq("hintview: hints with messages " + messages, messages ? 1 : 0, io.github.profetgit.veinminer.server.Api.hintRuns()));
    }

    private static void chainView(Script s, String subject) {
        s.server(server -> ChainView.build(server, subject))
            .waitTicks(80)
            .run(ChainView::aim)
            .waitTicks(20)
            .capture(subject, 1500)
            .waitTicks(6)
            .server(ChainView::strike)
            .until("the " + subject + " chain to end", 800, mc -> ChainView.done())
            .waitTicks(30)
            .stopCapture()
            .until(subject + " frames written", 600, mc -> !SelfTest.capturing())
            .server(server -> ChainView.finish(server, subject))
            .waitTicks(20);
    }

    /** Frame times on the client while a 64-block vein plays, against the same scene standing still. */
    private static void chainPerf(Script s) {
        s.server(server -> {
                ChainView.vein(64);
                ChainView.build(server, "small");
            })
            .waitTicks(100)
            .run(ChainView::aim)
            .waitTicks(20)
            .run(mc -> SelfTest.frameTimes(true))
            .waitTicks(100)
            .run(mc -> report("idle"))
            .run(mc -> SelfTest.frameTimes(true))
            .server(ChainView::strike)
            .until("the perf chain to end", 800, mc -> ChainView.done())
            .waitTicks(30)
            .run(mc -> report("vein"))
            .run(mc -> SelfTest.frameTimes(false))
            .server(server -> ChainView.finish(server, "small"))
            .waitTicks(20);
    }

    private static void report(String what) {
        double[] f = SelfTest.frameMs();
        if (f.length < 20) {
            SelfTest.record("chainperf " + what, false, "only " + f.length + " frames");
            return;
        }
        double sum = 0;
        for (double v : f) sum += v;
        double p50 = f[f.length / 2], p99 = f[(int) (f.length * 0.99)], max = f[f.length - 1];
        int slow = 0;
        for (double v : f) if (v > 1000.0 / 60) slow++;
        String line = String.format("%s: %d frames, avg %.0f fps, median %.1f ms, 1%% low %.0f fps (p99 %.1f ms), worst %.1f ms, %d frames over 16.7 ms", what, f.length, 1000.0 * f.length / sum, p50, 1000.0 / p99, p99, max, slow);
        SelfTest.record("chainperf " + what, true, line);
    }

    private static void smoke(Script s) {
        s.check("mod loaded", mc -> Platform.get().isModLoaded("veinminer") ? null : "veinminer not loaded")
            .check("player alive", mc -> mc.player.isAlive() ? null : "player not alive")
            .capture("smoke", 1)
            .until("smoke frame written", 200, mc -> !SelfTest.capturing())
            .waitTicks(10);
    }
}
