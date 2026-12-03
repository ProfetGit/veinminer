package io.github.profetgit.veinminer.selftest;

import io.github.profetgit.profetsettings.ProfetSettingsScreen;
import io.github.profetgit.veinminer.Veinminer;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.List;
import java.util.Optional;
import java.util.function.BiFunction;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;

/**
 * {@code configbutton} (only when named; Fabric needs {@code --addon modmenu}): the Config button of the loader's mod
 * list, asked through the loader's own registration (Mod Menu, NeoForge's or Forge's extension point), never through
 * {@code ConfigScreens}. Reflection, because the Forge 1.20.1 jar is compiled from the Fabric target's sources.
 */
final class ConfigButtonScene {
    private static Screen parent, opened;
    private static String via;

    private ConfigButtonScene() {}

    static boolean wanted(String only) {
        return List.of(only.split(",")).contains("configbutton");
    }

    static void title(Script s) {
        open(s, "title", mc -> TestCompat.screen(mc));
    }

    static void world(Script s) {
        open(s, "world", mc -> {
            Screen pause = new PauseScreen(true);
            TestCompat.setScreen(mc, pause);
            return pause;
        });
        s.run(mc -> TestCompat.setScreen(mc, null)).waitTicks(10);
    }

    private static void open(Script s, String where, java.util.function.Function<Minecraft, Screen> from) {
        String name = "configbutton: " + where + ": ";
        s.run(mc -> {
                parent = from.apply(mc);
                opened = null;
                String fail = null;
                try {
                    opened = ask(mc, parent);
                    if (opened == null) fail = via + " has no config screen";
                    else if (opened == parent) fail = via + " returned the parent screen";
                    else TestCompat.setScreen(mc, opened);
                } catch (ReflectiveOperationException | RuntimeException e) {
                    fail = via + ": " + (e.getCause() == null ? e : e.getCause());
                }
                SelfTest.record(name + "the mod list's button gives a screen", fail == null,
                    fail == null ? via + " -> " + opened.getClass().getSimpleName() : fail);
            })
            .waitTicks(40)
            .run(mc -> {
                Screen now = TestCompat.screen(mc);
                boolean pass = opened != null && now == opened && now instanceof ProfetSettingsScreen hub
                    && hub.debugSelected().id.equals(Veinminer.ID) && !hub.debugSelected().all().isEmpty();
                SelfTest.record(name + "Veinminer's settings with rows, still open after 40 ticks", pass,
                    pass ? ((ProfetSettingsScreen) now).debugSelected().all().size() + " rows" : "screen " + now);
            })
            .capture("configbutton-" + where, 1)
            .until("the " + where + " still written", 200, mc -> !SelfTest.capturing())
            .run(mc -> TestCompat.setScreen(mc, parent))
            .waitTicks(10);
    }

    @SuppressWarnings("unchecked")
    private static Screen ask(Minecraft mc, Screen parent) throws ReflectiveOperationException {
        Class<?> modMenu = find("com.terraformersmc.modmenu.ModMenu");
        if (modMenu != null) {
            via = "Mod Menu";
            return (Screen) modMenu.getMethod("getConfigScreen", String.class, Screen.class).invoke(null, Veinminer.ID, parent);
        }
        Class<?> neo = find("net.neoforged.neoforge.client.gui.IConfigScreenFactory");
        if (neo != null) {
            via = "NeoForge IConfigScreenFactory";
            Object container = container("net.neoforged.fml.ModList");
            Optional<?> factory = (Optional<?>) Class.forName("net.neoforged.fml.ModContainer").getMethod("getCustomExtension", Class.class).invoke(container, neo);
            if (factory.isEmpty()) return null;
            for (Method m : neo.getMethods()) {
                if (m.getName().equals("createScreen") && m.getParameterCount() == 2 && m.getParameterTypes()[0].isInstance(container)) {
                    return (Screen) m.invoke(factory.get(), container, parent);
                }
            }
            throw new NoSuchMethodException("createScreen(ModContainer, Screen)");
        }
        Class<?> forge = find("net.minecraftforge.client.ConfigScreenHandler");
        if (forge != null) {
            via = "Forge ConfigScreenHandler";
            Object container = container("net.minecraftforge.fml.ModList");
            Object info = Class.forName("net.minecraftforge.fml.ModContainer").getMethod("getModInfo").invoke(container);
            Method get = forge.getMethod("getScreenFactoryFor", Class.forName("net.minecraftforge.forgespi.language.IModInfo"));
            Optional<?> factory = (Optional<?>) get.invoke(null, info);
            return factory.isEmpty() ? null : ((BiFunction<Minecraft, Screen, Screen>) factory.get()).apply(mc, parent);
        }
        via = "no mod list (Mod Menu not loaded?)";
        return null;
    }

    private static Object container(String modList) throws ReflectiveOperationException {
        Class<?> type = Class.forName(modList);
        Method by = type.getMethod("getModContainerById", String.class);
        Object list = Modifier.isStatic(by.getModifiers()) ? null : type.getMethod("get").invoke(null);
        return ((Optional<?>) by.invoke(list, Veinminer.ID)).orElseThrow();
    }

    private static Class<?> find(String name) {
        try {
            return Class.forName(name);
        } catch (ClassNotFoundException e) {
            return null;
        }
    }
}
