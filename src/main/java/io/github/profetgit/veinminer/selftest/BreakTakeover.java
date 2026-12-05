package io.github.profetgit.veinminer.selftest;

import io.github.profetgit.veinminer.server.Vein;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A stand-in for a mod that does the break itself in the loader's break event and then cancels it (Just Dire Things'
 * tools): the scene {@code takeover} sets {@link #mode}. Registered only for a self-test run that names the scene.
 */
public final class BreakTakeover {
    public enum Mode {
        /** Breaks the block itself: drops, stat and one point of wear. */
        TAKE,
        /** As TAKE, and takes the iron ore above along, like a tool's area ability. */
        AREA,
        /** Breaks it through {@code destroyBlock} from inside the event, then cancels the outer break. */
        NESTED,
        /** Cancels and puts cobblestone there: not a break. */
        REPLACE,
        /** As REPLACE, only for the blocks of a vein. */
        REPLACE_VEIN
    }

    public static volatile Mode mode;
    private static boolean busy;

    private BreakTakeover() {}

    public static boolean wanted() {
        if (System.getProperty("veinminer.selftest") == null) return false;
        String scene = System.getProperty("veinminer.selftest.scene", "all");
        return scene.equals("all") || scene.contains("takeover");
    }

    /** True when the loader's listener must cancel the event. */
    public static boolean take(ServerLevel level, ServerPlayer player, BlockPos pos) {
        Mode m = mode;
        if (m == null || busy || m == Mode.REPLACE_VEIN && !Vein.running()) return false;
        busy = true;
        try {
            switch (m) {
                case TAKE -> mine(level, player, pos);
                case AREA -> {
                    mine(level, player, pos);
                    if (level.getBlockState(pos.above()).is(Blocks.IRON_ORE)) mine(level, player, pos.above());
                }
                case NESTED -> player.gameMode.destroyBlock(pos);
                case REPLACE, REPLACE_VEIN -> level.setBlock(pos, Blocks.COBBLESTONE.defaultBlockState(), 2 | 16);
            }
        } finally {
            busy = false;
        }
        return true;
    }

    private static void mine(ServerLevel level, ServerPlayer player, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        ItemStack tool = player.getMainHandItem();
        level.removeBlock(pos, false);
        player.awardStat(Stats.BLOCK_MINED.get(state.getBlock()));
        Block.dropResources(state, level, pos, null, player, tool);
        tool.setDamageValue(tool.getDamageValue() + 1);
    }
}
