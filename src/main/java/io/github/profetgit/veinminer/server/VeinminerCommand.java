package io.github.profetgit.veinminer.server;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
//? if <26.4
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import java.util.ArrayList;
import java.util.List;

/** {@code /veinminer} (toggle yourself, saved), {@code status}, and {@code reload}, {@code set}, {@code add}, {@code remove}, {@code tool} and {@code tune} (level 2). */
public final class VeinminerCommand {
    private VeinminerCommand() {}

    /** Command argument types: 26.4 only accepts the game's own serializable ones. */
    private static final class Arg {
        //? if <26.4 {
        static ArgumentType<String> string() { return com.mojang.brigadier.arguments.StringArgumentType.string(); }
        static ArgumentType<String> greedyString() { return com.mojang.brigadier.arguments.StringArgumentType.greedyString(); }
        static String getString(CommandContext<?> c, String name) { return com.mojang.brigadier.arguments.StringArgumentType.getString(c, name); }
        static ArgumentType<Double> doubleArg() { return com.mojang.brigadier.arguments.DoubleArgumentType.doubleArg(); }
        static double getDouble(CommandContext<?> c, String name) { return com.mojang.brigadier.arguments.DoubleArgumentType.getDouble(c, name); }
        //?} else {
        /*static ArgumentType<String> string() { return net.minecraft.commands.arguments.StringArgument.string(); }
        static ArgumentType<String> greedyString() { return net.minecraft.commands.arguments.StringArgument.greedyString(); }
        static String getString(CommandContext<?> c, String name) { return net.minecraft.commands.arguments.StringArgument.getString(c, name); }
        static ArgumentType<Double> doubleArg() { return net.minecraft.commands.arguments.DoubleArgument.doubleArg(); }
        static double getDouble(CommandContext<?> c, String name) { return net.minecraft.commands.arguments.DoubleArgument.getDouble(c, name); }
        *///?}
    }

    public static void register(CommandDispatcher<CommandSourceStack> d) {
        d.register(Commands.literal("veinminer")
            .executes(c -> toggle(c.getSource()))
            .then(Commands.literal("status").executes(c -> status(c.getSource())))
            //? if <26.4 {
            .then(Commands.literal("reload").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS)).executes(c -> {
            //?} else {
            /*.then(Commands.literal("reload").requires(Commands.hasPermission(net.minecraft.commands.CommandPermissionLevels.LEVEL_GAMEMASTERS)).executes(c -> {
            *///?}
                Config.load();
                c.getSource().sendSuccess(() -> Component.literal(Config.broken() ? "Veinminer config unreadable, keeping the current values" : "Veinminer config reloaded"), true);
                return 1;
            }))
            .then(add())
            .then(remove())
            .then(tool())
            .then(set())
            .then(tune()));
    }

    private static LiteralArgumentBuilder<CommandSourceStack> set() {
        //? if <26.4 {
        return Commands.literal("set").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
        //?} else {
        /*return Commands.literal("set").requires(Commands.hasPermission(net.minecraft.commands.CommandPermissionLevels.LEVEL_GAMEMASTERS))
        *///?}
            .then(Commands.argument("key", Arg.string())
                //? if <26.4 {
                .suggests((c, b) -> SharedSuggestionProvider.suggest(Config.KEYS, b))
                //?} else {
                /*.suggests(net.minecraft.commands.suggestions.SuggestionProviders.serverOnly((server, c, b) -> net.minecraft.commands.suggestions.SuggestionContext.suggest(Config.KEYS, b)))
                *///?}
                .then(Commands.argument("value", Arg.greedyString()).executes(c -> {
                    String key = Arg.getString(c, "key");
                    String value = Arg.getString(c, "value");
                    String err = Config.set(key, value);
                    if (err != null) {
                        c.getSource().sendFailure(Component.literal(err));
                        return 0;
                    }
                    c.getSource().sendSuccess(() -> Component.literal("Veinminer: " + key + " = " + value.trim()), true);
                    return 1;
                })));
    }

    private static LiteralArgumentBuilder<CommandSourceStack> add() {
        //? if <26.4 {
        return Commands.literal("add").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
        //?} else {
        /*return Commands.literal("add").requires(Commands.hasPermission(net.minecraft.commands.CommandPermissionLevels.LEVEL_GAMEMASTERS))
        *///?}
            .executes(c -> addLooked(c.getSource()))
            .then(Commands.argument("entry", Arg.greedyString())
                //? if <26.4 {
                .suggests((c, b) -> {
                    List<String> all = new ArrayList<>();
                    for (var id : BuiltInRegistries.BLOCK.keySet()) all.add(id.toString());
                    all.addAll(Groups.tagNames());
                    return SharedSuggestionProvider.suggest(all, b);
                })
                //?} else {
                /*.suggests(net.minecraft.commands.suggestions.SuggestionProviders.serverOnly((server, c, b) -> {
                    List<String> all = new ArrayList<>();
                    for (var id : BuiltInRegistries.BLOCK.keySet()) all.add(id.toString());
                    all.addAll(Groups.tagNames());
                    return net.minecraft.commands.suggestions.SuggestionContext.suggest(all, b);
                }))
                *///?}
                .executes(c -> addEntry(c.getSource(), Arg.getString(c, "entry"))));
    }

    private static LiteralArgumentBuilder<CommandSourceStack> remove() {
        //? if <26.4 {
        return Commands.literal("remove").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
        //?} else {
        /*return Commands.literal("remove").requires(Commands.hasPermission(net.minecraft.commands.CommandPermissionLevels.LEVEL_GAMEMASTERS))
        *///?}
            .then(Commands.argument("entry", Arg.greedyString())
                //? if <26.4 {
                .suggests((c, b) -> SharedSuggestionProvider.suggest(Config.get().customBlocks(), b))
                //?} else {
                /*.suggests(net.minecraft.commands.suggestions.SuggestionProviders.serverOnly((server, c, b) -> net.minecraft.commands.suggestions.SuggestionContext.suggest(Config.get().customBlocks(), b)))
                *///?}
                .executes(c -> removeEntry(c.getSource(), Arg.getString(c, "entry"))));
    }

    private static int addLooked(CommandSourceStack src) {
        ServerPlayer player = src.getPlayer();
        if (player == null) {
            src.sendFailure(Component.literal("Only a player can add the block they look at; name a block or #tag instead"));
            return 0;
        }
        if (!(player.pick(5.0, 1.0F, false) instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) {
            src.sendFailure(Component.literal("Look at a block within reach, or name a block or #tag"));
            return 0;
        }
        BlockPos pos = hit.getBlockPos();
        Block block = src.getLevel().getBlockState(pos).getBlock();
        return addEntry(src, BuiltInRegistries.BLOCK.getKey(block).toString());
    }

    private static int addEntry(CommandSourceStack src, String entry) {
        String norm = Groups.normalize(entry);
        if (norm == null) {
            src.sendFailure(Component.literal("\"" + entry.trim() + "\" is not a block id or #tag"));
            return 0;
        }
        List<Block> blocks = Groups.resolve(norm);
        if (blocks == null) {
            src.sendFailure(Component.literal("No block or tag " + norm + " is installed"));
            return 0;
        }
        if (blocks.isEmpty()) {
            src.sendFailure(Component.literal(norm + " has no block a vein can mine (air and fluids never do)"));
            return 0;
        }
        List<String> list = new ArrayList<>(Config.get().customBlocks());
        if (list.contains(norm)) {
            src.sendFailure(Component.literal(norm + " is already on your list"));
            return 0;
        }
        list.add(norm);
        String err = Config.save(Config.get().customBlocks(list));
        if (err != null) {
            src.sendFailure(Component.literal(err));
            return 0;
        }
        src.sendSuccess(() -> Component.literal("Veinminer: added " + norm + " (" + blocks.size() + (blocks.size() == 1 ? " block)" : " blocks)")), true);
        return 1;
    }

    private static int removeEntry(CommandSourceStack src, String entry) {
        List<String> list = new ArrayList<>(Config.get().customBlocks());
        String found = list.contains(entry.trim()) ? entry.trim() : null;
        if (found == null) {
            String norm = Groups.normalize(entry);
            if (norm != null) {
                for (String e : list) if (norm.equals(Groups.normalize(e))) found = e;
            }
        }
        if (found == null) {
            src.sendFailure(Component.literal(entry.trim() + " is not on the list"));
            return 0;
        }
        list.remove(found);
        String err = Config.save(Config.get().customBlocks(list));
        if (err != null) {
            src.sendFailure(Component.literal(err));
            return 0;
        }
        String removed = found;
        src.sendSuccess(() -> Component.literal("Veinminer: removed " + removed), true);
        return 1;
    }

    private static LiteralArgumentBuilder<CommandSourceStack> tool() {
        //? if <26.4 {
        return Commands.literal("tool").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
        //?} else {
        /*return Commands.literal("tool").requires(Commands.hasPermission(net.minecraft.commands.CommandPermissionLevels.LEVEL_GAMEMASTERS))
        *///?}
            .then(Commands.literal("add")
                .executes(c -> addHeld(c.getSource()))
                .then(Commands.argument("entry", Arg.greedyString())
                    //? if <26.4 {
                    .suggests((c, b) -> {
                        List<String> all = new ArrayList<>();
                        for (var id : BuiltInRegistries.ITEM.keySet()) all.add(id.toString());
                        all.addAll(Tools.tagNames());
                        return SharedSuggestionProvider.suggest(all, b);
                    })
                    //?} else {
                    /*.suggests(net.minecraft.commands.suggestions.SuggestionProviders.serverOnly((server, c, b) -> {
                        List<String> all = new ArrayList<>();
                        for (var id : BuiltInRegistries.ITEM.keySet()) all.add(id.toString());
                        all.addAll(Tools.tagNames());
                        return net.minecraft.commands.suggestions.SuggestionContext.suggest(all, b);
                    }))
                    *///?}
                    .executes(c -> addTool(c.getSource(), Arg.getString(c, "entry")))))
            .then(Commands.literal("remove")
                .then(Commands.argument("entry", Arg.greedyString())
                    //? if <26.4 {
                    .suggests((c, b) -> SharedSuggestionProvider.suggest(Config.get().customTools(), b))
                    //?} else {
                    /*.suggests(net.minecraft.commands.suggestions.SuggestionProviders.serverOnly((server, c, b) -> net.minecraft.commands.suggestions.SuggestionContext.suggest(Config.get().customTools(), b)))
                    *///?}
                    .executes(c -> removeTool(c.getSource(), Arg.getString(c, "entry")))));
    }

    private static int addHeld(CommandSourceStack src) {
        ServerPlayer player = src.getPlayer();
        if (player == null) {
            src.sendFailure(Component.literal("Only a player can add the item they hold; name an item or #tag instead"));
            return 0;
        }
        ItemStack held = player.getMainHandItem();
        if (held.isEmpty()) {
            src.sendFailure(Component.literal("Hold the tool in your main hand, or name an item or #tag"));
            return 0;
        }
        return addTool(src, BuiltInRegistries.ITEM.getKey(held.getItem()).toString());
    }

    private static int addTool(CommandSourceStack src, String entry) {
        String norm = Tools.normalize(entry);
        if (norm == null) {
            src.sendFailure(Component.literal("\"" + entry.trim() + "\" is not an item id or #tag"));
            return 0;
        }
        if (!Tools.exists(norm)) {
            src.sendFailure(Component.literal("No item or tag " + norm + " is installed"));
            return 0;
        }
        List<String> list = new ArrayList<>(Config.get().customTools());
        if (list.contains(norm)) {
            src.sendFailure(Component.literal(norm + " is already on your tool list"));
            return 0;
        }
        list.add(norm);
        String err = Config.save(Config.get().customTools(list));
        if (err != null) {
            src.sendFailure(Component.literal(err));
            return 0;
        }
        src.sendSuccess(() -> Component.literal("Veinminer: " + norm + " now starts veins"), true);
        return 1;
    }

    private static int removeTool(CommandSourceStack src, String entry) {
        List<String> list = new ArrayList<>(Config.get().customTools());
        String found = list.contains(entry.trim()) ? entry.trim() : null;
        if (found == null) {
            String norm = Tools.normalize(entry);
            if (norm != null) {
                for (String e : list) if (norm.equals(Tools.normalize(e))) found = e;
            }
        }
        if (found == null) {
            src.sendFailure(Component.literal(entry.trim() + " is not on the tool list"));
            return 0;
        }
        list.remove(found);
        String err = Config.save(Config.get().customTools(list));
        if (err != null) {
            src.sendFailure(Component.literal(err));
            return 0;
        }
        String removed = found;
        src.sendSuccess(() -> Component.literal("Veinminer: " + removed + " no longer starts veins"), true);
        return 1;
    }

    private static LiteralArgumentBuilder<CommandSourceStack> tune() {
        //? if <26.4 {
        LiteralArgumentBuilder<CommandSourceStack> tune = Commands.literal("tune").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
        //?} else {
        /*LiteralArgumentBuilder<CommandSourceStack> tune = Commands.literal("tune").requires(Commands.hasPermission(net.minecraft.commands.CommandPermissionLevels.LEVEL_GAMEMASTERS))
        *///?}
            .executes(c -> {
                c.getSource().sendSuccess(() -> Component.literal("Veinminer tune: " + Tune.describe()), false);
                return 1;
            });
        for (String name : new String[]{"delay_k", "arc", "squash"}) {
            tune.then(Commands.literal(name).then(Commands.argument("value", Arg.doubleArg()).executes(c -> {
                Tune.set(name, Arg.getDouble(c, "value"));
                c.getSource().sendSuccess(() -> Component.literal("Veinminer tune: " + Tune.describe()), true);
                return 1;
            })));
        }
        return tune;
    }

    private static int toggle(CommandSourceStack src) {
        ServerPlayer player = src.getPlayer();
        if (player == null) {
            src.sendFailure(Component.literal("Only a player can toggle veining"));
            return 0;
        }
        boolean on = Players.toggle(player);
        src.sendSuccess(() -> Component.literal("Veinminer " + (on ? "on" : "off") + " for you"), false);
        return 1;
    }

    private static int status(CommandSourceStack src) {
        Config.Values v = Config.get();
        src.sendSuccess(() -> Component.literal("max_blocks " + v.maxBlocks() + ", require_sneak " + v.requireSneak() + ", drops " + v.drops()
            + ", durability " + v.durability() + ", diagonal " + v.diagonal() + ", animation " + v.animation() + ", visit_cap " + v.visitCap()
            + ", chains running " + Chain.count()), false);
        src.sendSuccess(() -> Component.literal(Groups.report()), false);
        String off = String.join(", ", Groups.sizes().keySet().stream().filter(g -> !v.groupOn(g)).toList());
        src.sendSuccess(() -> Component.literal("groups off: " + (off.isEmpty() ? "none" : off)), false);
        List<String> mine = new ArrayList<>();
        for (String e : v.customBlocks()) mine.add(Groups.resolve(e) == null ? e + " (not installed, skipped)" : e);
        src.sendSuccess(() -> Component.literal("custom blocks: " + (mine.isEmpty() ? "none" : String.join(", ", mine))), false);
        List<String> tools = new ArrayList<>();
        for (String e : v.customTools()) tools.add(Tools.unknown().contains(e) ? e + " (not installed, skipped)" : e);
        src.sendSuccess(() -> Component.literal("custom tools: " + (tools.isEmpty() ? "none" : String.join(", ", tools))), false);
        return 1;
    }
}
