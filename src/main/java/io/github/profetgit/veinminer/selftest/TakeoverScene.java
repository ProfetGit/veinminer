package io.github.profetgit.veinminer.selftest;

import io.github.profetgit.veinminer.server.Chain;
import io.github.profetgit.veinminer.server.Config;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** Scene {@code takeover}: another mod breaks the block itself from the break event and cancels it ({@link BreakTakeover}). */
final class TakeoverScene {
    private TakeoverScene() {}

    static void run(MinecraftServer s) {
        Rig.begin(s);
        Rig.check("takeover: the fixture break listener is registered", BreakTakeover.wanted(), "scene not selected");
        try {
            for (boolean animation : new boolean[]{false, true}) {
                for (int drops = 0; drops <= 1; drops++) whole(animation, drops);
                String mode = animation ? "chain" : "instant";
                waterlogged(mode, animation);
                area(mode, animation);
                nested(mode, animation);
                replaced(mode, animation);
            }
        } finally {
            BreakTakeover.mode = null;
            Config.use(Rig.PLAIN);
            Rig.player.setShiftKeyDown(false);
            Rig.clear();
        }
    }

    private static void arena(Config.Values cfg) {
        M4.arena();
        Config.use(cfg);
        Rig.hold(Rig.pick(1, 0));
    }

    private static Config.Values config(boolean animation) {
        return animation ? Config.Values.DEFAULTS : Rig.PLAIN;
    }

    private static void strike(BlockPos pos, boolean animation) {
        Rig.strike(pos, true);
        if (animation) Rig.settle();
    }

    private static int mined(Block block) {
        return Rig.player.getStats().getValue(Stats.BLOCK_MINED.get(block));
    }

    private static int count(List<BlockPos> cells, Block block) {
        int n = 0;
        for (BlockPos p : cells) if (Rig.level.getBlockState(p).is(block)) n++;
        return n;
    }

    private static void whole(boolean animation, int drops) {
        String name = "takeover (" + (animation ? "chain" : "instant") + ", loot " + (drops == 1 ? "at feet" : "at the vein") + ")";
        arena(config(animation).drops(drops));
        List<BlockPos> cells = Rig.cube(1, 1, 1, 3, 3, 3, Blocks.COAL_ORE);
        int stat = mined(Blocks.COAL_ORE);
        BreakTakeover.mode = BreakTakeover.Mode.TAKE;
        strike(Rig.at(2, 2, 3), animation);
        BreakTakeover.mode = null;
        Rig.eq(name + ": the whole vein broke", 27, Rig.air(cells));
        Rig.eq(name + ": wear charged once per block", 27, Rig.player.getMainHandItem().getDamageValue());
        Rig.eq(name + ": the mined stat counts each block once", 27, mined(Blocks.COAL_ORE) - stat);
        if (drops == 1) {
            int near = 0;
            for (ItemEntity e : Rig.level.getEntitiesOfClass(ItemEntity.class, Rig.box())) {
                if (e.position().distanceTo(Rig.player.position()) < 1.5) near += e.getItem().getCount();
            }
            Rig.eq(name + ": all the loot is at the player's feet", 27, near);
        }
        M4.noLeak(name);
        Rig.Loot loot = Rig.grab();
        Rig.check(name + ": loot is exactly 27 coal_ore", loot.count(Items.COAL_ORE) == 27 && loot.total() == 27, loot.items().toString());
    }

    private static void waterlogged(String mode, boolean animation) {
        String name = "takeover (" + mode + ") waterlogged";
        arena(config(animation).customBlocks(List.of("minecraft:cobblestone_slab")));
        BlockState slab = Blocks.COBBLESTONE_SLAB.defaultBlockState().setValue(BlockStateProperties.WATERLOGGED, true);
        List<BlockPos> cells = Rig.cube(1, 1, 2, 4, 1, 1, Blocks.COBBLESTONE_SLAB);
        for (BlockPos p : cells) Rig.set(p, slab);
        BreakTakeover.mode = BreakTakeover.Mode.TAKE;
        strike(Rig.at(1, 1, 2), animation);
        BreakTakeover.mode = null;
        Rig.eq(name + ": all 4 slabs broke and left water", 4, count(cells, Blocks.WATER));
        Rig.eq(name + ": loot is 4 slabs", 4, Rig.grab().count(Items.COBBLESTONE_SLAB));
        Rig.eq(name + ": no chain left", 0, Chain.count());
    }

    private static void area(String mode, boolean animation) {
        String name = "takeover (" + mode + ") area ability";
        arena(config(animation));
        List<BlockPos> coal = Rig.cube(1, 1, 2, 3, 1, 1, Blocks.COAL_ORE);
        List<BlockPos> iron = Rig.cube(1, 2, 2, 6, 1, 1, Blocks.IRON_ORE);
        BreakTakeover.mode = BreakTakeover.Mode.AREA;
        strike(Rig.at(1, 1, 2), animation);
        BreakTakeover.mode = null;
        Rig.eq(name + ": the coal vein broke", 3, Rig.air(coal));
        Rig.eq(name + ": only the iron the ability took is gone, no iron vein started", 3, Rig.air(iron));
        Rig.Loot loot = Rig.grab();
        Rig.check(name + ": loot is 3 coal_ore and 3 iron_ore", loot.count(Items.COAL_ORE) == 3 && loot.count(Items.IRON_ORE) == 3 && loot.total() == 6, loot.items().toString());
        Rig.eq(name + ": no chain left", 0, Chain.count());
    }

    private static void nested(String mode, boolean animation) {
        String name = "takeover (" + mode + ") nested destroyBlock";
        arena(config(animation).maxBlocks(8));
        List<BlockPos> cells = Rig.cube(1, 1, 1, 3, 3, 3, Blocks.COAL_ORE);
        BreakTakeover.mode = BreakTakeover.Mode.NESTED;
        strike(Rig.at(2, 2, 3), animation);
        BreakTakeover.mode = null;
        Rig.eq(name + ": one vein of max_blocks, not two", 8, Rig.air(cells));
        Rig.eq(name + ": loot of the 8", 8, Rig.grab().count(Items.COAL_ORE));
        Rig.eq(name + ": no chain left", 0, Chain.count());
    }

    private static void replaced(String mode, boolean animation) {
        String name = "takeover (" + mode + ") replaced";
        arena(config(animation));
        List<BlockPos> cells = Rig.cube(1, 1, 1, 3, 3, 3, Blocks.COAL_ORE);
        BreakTakeover.mode = BreakTakeover.Mode.REPLACE;
        strike(Rig.at(2, 2, 3), animation);
        BreakTakeover.mode = null;
        Rig.check(name + " struck block: no vein", Rig.air(cells) == 0 && count(cells, Blocks.COAL_ORE) == 26, "air " + Rig.air(cells) + ", coal " + count(cells, Blocks.COAL_ORE));
        Rig.eq(name + " struck block: no loot", 0, Rig.grab().total());

        arena(config(animation));
        cells = Rig.cube(1, 1, 1, 3, 3, 3, Blocks.COAL_ORE);
        BreakTakeover.mode = BreakTakeover.Mode.REPLACE_VEIN;
        strike(Rig.at(2, 2, 3), animation);
        BreakTakeover.mode = null;
        Rig.check(name + " vein blocks: none counts as broken", Rig.air(cells) == 1 && count(cells, Blocks.COBBLESTONE) == 26, "air " + Rig.air(cells) + ", cobblestone " + count(cells, Blocks.COBBLESTONE));
        Rig.eq(name + " vein blocks: only the struck block's loot", 1, Rig.grab().total());
        Rig.eq(name + " vein blocks: wear of the struck block only", 1, Rig.player.getMainHandItem().getDamageValue());
        M4.noLeak(name);
    }
}
