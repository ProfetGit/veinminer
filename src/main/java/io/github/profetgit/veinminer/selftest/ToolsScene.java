package io.github.profetgit.veinminer.selftest;

import com.google.gson.JsonParser;
import io.github.profetgit.veinminer.server.Config;
import io.github.profetgit.veinminer.server.Hooks;
import io.github.profetgit.veinminer.server.Tools;
import io.github.profetgit.veinminer.server.Vein;
import java.lang.reflect.Method;
import java.util.List;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

/**
 * {@code tools}: the player's own {@code custom_tools} list. A listed item (or item tag) starts an ore vein like a
 * pickaxe, but the held tool must still be the right one for the block; the gate is checked on a block that needs no
 * tool, so a stick can stand in for a modded pickaxe.
 */
final class ToolsScene {
    private static final String STICK = "minecraft:stick";
    private static final String AXES = "#minecraft:axes";
    private static final String HOES = "#minecraft:hoes";
    private static final String HOE = "minecraft:iron_hoe";

    private ToolsScene() {}

    private static void use(String... entries) {
        Config.use(Rig.PLAIN.customTools(List.of(entries)));
    }

    private static CommandSourceStack source() {
        return Rig.player.createCommandSourceStack().withPermission(LevelBasedPermissionSet.GAMEMASTER).withSuppressedOutput();
    }

    private static boolean fits(ItemStack tool) {
        Rig.hold(tool);
        return Vein.toolFits(Rig.player, tool, Blocks.HAY_BLOCK.defaultBlockState(), "coal");
    }

    private static boolean digs(ItemStack tool) {
        try {
            Method m = Vein.class.getDeclaredMethod("digsStone", ItemStack.class);
            m.setAccessible(true);
            return (boolean) m.invoke(null, tool);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    static void run(MinecraftServer server) {
        var player = server.getPlayerList().getPlayers().get(0);
        BlockPos home = player.blockPosition();
        BlockPos was = Rig.base;
        Rig.begin(server);
        M4.arena();
        Config.use(Rig.PLAIN);
        Rig.grab();

        Rig.check("digsStone: a stone pickaxe", digs(new ItemStack(Items.STONE_PICKAXE)), "stone pickaxe");
        Rig.check("digsStone: not an axe", !digs(new ItemStack(Items.IRON_AXE)), "axe");
        Rig.check("digsStone: not a sword", !digs(new ItemStack(Items.IRON_SWORD)), "sword");
        Rig.check("digsStone: not an empty hand", !digs(ItemStack.EMPTY), "empty");

        Rig.check("tools: an unlisted hoe does not qualify", !fits(new ItemStack(Items.IRON_HOE)), "hoe");
        Rig.check("tools: a pickaxe qualifies unlisted", fits(new ItemStack(Items.IRON_PICKAXE)), "pickaxe");
        use(STICK, HOE);
        Rig.check("tools: the listed hoe qualifies", Tools.listed(new ItemStack(Items.IRON_HOE)) && fits(new ItemStack(Items.IRON_HOE)), "hoe");
        Rig.check("tools: a listed stick still does not (it digs nothing)", Tools.listed(new ItemStack(Items.STICK)) && !fits(new ItemStack(Items.STICK)), "stick");
        Rig.hold(new ItemStack(Items.STICK));
        Rig.check("tools: the listed stick does not start a dirt vein", !Vein.toolFits(Rig.player, Rig.player.getMainHandItem(), Blocks.DIRT.defaultBlockState(), "dirt"), "dirt");
        Rig.check("tools: an unlisted golden hoe still does not", !fits(new ItemStack(Items.GOLDEN_HOE)), "hoe");
        Rig.check("tools: an empty hand never qualifies", !Tools.listed(ItemStack.EMPTY) && !fits(ItemStack.EMPTY), "empty");
        use(HOES);
        Rig.check("tools: a listed item tag qualifies its members", fits(new ItemStack(Items.IRON_HOE)) && !fits(new ItemStack(Items.STICK)), "hoes");

        use("minecraft:nope", "#nope:nothing", "Not An Item", "minecraft:air", HOE);
        Rig.check("tools: unknown entries are skipped, the known one still works",
            Tools.unknown().containsAll(List.of("minecraft:nope", "#nope:nothing", "Not An Item", "minecraft:air")) && fits(new ItemStack(Items.IRON_HOE)), String.valueOf(Tools.unknown()));
        Rig.check("tools: the file keeps unknown entries", Config.get().customTools().size() == 5, Config.get().customTools().toString());

        coal();
        pickaxes();
        commands(server);
        Config.save(Config.Values.DEFAULTS);
        Config.use(Rig.PLAIN);
        M4.arena();
        Rig.base = was;
        player.teleportTo(home.getX() + 0.5, home.getY(), home.getZ() + 0.5);
    }

    private static void reset(Config.Values values) {
        M4.arena();
        Config.use(values);
        Rig.grab();
    }

    private static void coal() {
        reset(Rig.PLAIN);
        Rig.hold(new ItemStack(Items.STONE_PICKAXE));
        List<BlockPos> blob = Rig.cube(3, 1, 2, 3, 3, 3, Blocks.COAL_ORE);
        Rig.strike(blob.get(0), true);
        Rig.eq("coal: a stone pickaxe veins", 27, Rig.air(blob));
        Rig.grab();

        for (boolean listed : new boolean[]{false, true}) {
            reset(listed ? Rig.PLAIN.customTools(List.of("minecraft:golden_hoe")) : Rig.PLAIN);
            Rig.hold(new ItemStack(Items.GOLDEN_HOE));
            blob = Rig.cube(3, 1, 2, 3, 3, 3, Blocks.COAL_ORE);
            Rig.strike(blob.get(0), true);
            Rig.eq("coal: a golden hoe, " + (listed ? "listed" : "unlisted") + ", is not the right tool for coal: one block", 1, Rig.air(blob));
            Rig.grab();
        }
    }

    private static void pickaxes() {
        ItemStack modded = TestBlocks.moddedPickaxe();
        Rig.check("modded pickaxe: not in #veinminer:tools", !modded.is(Hooks.TOOLS), modded.toString());
        veins("a modded pickaxe in no pickaxe tag", modded, 27);
        for (var item : new Item[]{Items.WOODEN_PICKAXE, Items.STONE_PICKAXE, Items.IRON_PICKAXE, Items.GOLDEN_PICKAXE, Items.DIAMOND_PICKAXE, Items.NETHERITE_PICKAXE}) {
            veins(new ItemStack(item).getHoverName().getString(), new ItemStack(item), 27);
        }
        veins("an iron axe", new ItemStack(Items.IRON_AXE), 1);
    }

    private static void veins(String name, ItemStack tool, int expected) {
        reset(Rig.PLAIN);
        Rig.hold(tool);
        List<BlockPos> blob = Rig.cube(3, 1, 2, 3, 3, 3, Blocks.COAL_ORE);
        Rig.strike(blob.get(0), true);
        Rig.eq("coal: " + name + ", blocks gone", expected, Rig.air(blob));
        Rig.grab();
    }

    private static void commands(MinecraftServer s) {
        Config.save(Config.Values.DEFAULTS.animation(false));
        Rig.check("command: starts with no custom tool", Config.get().customTools().isEmpty(), Config.get().toString());
        Rig.check("command: tool add " + STICK, M4.run(s, source(), "veinminer tool add " + STICK) && Config.get().customTools().equals(List.of(STICK)), Config.get().toString());
        String text = readFile();
        Rig.check("command: the file lists it and reads back to the live values", text.contains("\"custom_tools\": [\"minecraft:stick\"]")
            && Config.parse(JsonParser.parseString(text).getAsJsonObject()).equals(Config.get()), text);
        Rig.check("command: the new tool is live without a restart", Tools.listed(new ItemStack(Items.STICK)), "stick");
        Rig.check("command: adding it again (no namespace) is refused", !M4.run(s, source(), "veinminer tool add stick") && Config.get().customTools().size() == 1, Config.get().toString());
        for (String bad : new String[]{"minecraft:nope", "#nope:nothing", "Not An Item", "minecraft:air"}) {
            Rig.check("command: tool add " + bad + " is refused", !M4.run(s, source(), "veinminer tool add " + bad) && Config.get().customTools().size() == 1, Config.get().toString());
        }
        Rig.hold(new ItemStack(Items.GOLDEN_HOE));
        Rig.check("command: tool add with no argument takes the held item", M4.run(s, source(), "veinminer tool add") && Config.get().customTools().contains("minecraft:golden_hoe"), Config.get().toString());
        Rig.hold(ItemStack.EMPTY);
        int size = Config.get().customTools().size();
        Rig.check("command: tool add with an empty hand is refused", !M4.run(s, source(), "veinminer tool add") && Config.get().customTools().size() == size, Config.get().toString());
        Rig.check("command: tool add " + AXES, M4.run(s, source(), "veinminer tool add " + AXES) && Config.get().customTools().contains(AXES), Config.get().toString());
        Rig.check("command: tool remove " + STICK, M4.run(s, source(), "veinminer tool remove " + STICK) && !Config.get().customTools().contains(STICK) && !Tools.listed(new ItemStack(Items.STICK)), Config.get().toString());
        Rig.check("command: removing what is not there is refused", !M4.run(s, source(), "veinminer tool remove " + STICK), Config.get().toString());
        Rig.check("command: custom blocks stay untouched", Config.get().customBlocks().isEmpty(), Config.get().toString());
        Rig.check("command: status runs", M4.run(s, source(), "veinminer status"), "status failed");

        //? if <26.4 {
        var dispatcher = s.getCommands().getDispatcher();
        //?} else {
        /*// 26.4's Commands keeps no dispatcher: build one with only this mod's command to read its permission checks
        var dispatcher = new com.mojang.brigadier.CommandDispatcher<net.minecraft.commands.CommandSourceStack>();
        io.github.profetgit.veinminer.server.VeinminerCommand.register(dispatcher);
        *///?}
        var low = Rig.player.createCommandSourceStack().withPermission(LevelBasedPermissionSet.ALL);
        var high = Rig.player.createCommandSourceStack().withPermission(LevelBasedPermissionSet.GAMEMASTER);
        Rig.check("command: tool needs level 2", !dispatcher.findNode(List.of("veinminer", "tool")).canUse(low) && dispatcher.findNode(List.of("veinminer", "tool")).canUse(high), "permission");
    }

    private static String readFile() {
        try {
            return java.nio.file.Files.readString(Config.file());
        } catch (java.io.IOException e) {
            throw new IllegalStateException(e);
        }
    }
}
