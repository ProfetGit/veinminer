package io.github.profetgit.veinminer.selftest;

import net.minecraft.server.MinecraftServer;

//? if >=1.21 {
import io.github.profetgit.veinminer.server.Config;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.TypedDataComponent;
import net.minecraft.stats.Stats;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

/**
 * Scenes {@code jdt} and {@code jdtview}: the real Just Dire Things jar (ModTest addon {@code jdt}, NeoForge 1.21.1),
 * whose tools break the block themselves in the break event and cancel it.
 */
final class JdtScene {
    private static final String SILK = "minecraft:enchantments={levels:{\"minecraft:silk_touch\":1}}";

    private JdtScene() {}

    private static void give(String item, String components) {
        String name = Rig.player.getScoreboardName();
        Rig.hold(ItemStack.EMPTY);
        M4.run(Rig.server, "item replace entity " + name + " weapon.mainhand with justdirethings:" + item + "[" + components + "]");
        Rig.check("jdt: holds the " + item, !Rig.player.getMainHandItem().isEmpty(), "item command failed");
    }

    private static void paxel(String extra) {
        give("celestigem_paxel", "justdirethings:forge_energy=200000," + extra);
    }

    private static int energy() {
        for (TypedDataComponent<?> c : Rig.player.getMainHandItem().getComponents()) {
            if (c.type().toString().contains("forge_energy")) return (Integer) c.value();
        }
        return 0;
    }

    static void equip(MinecraftServer s) {
        give("celestigem_paxel", "justdirethings:forge_energy=200000");
    }

    static void run(MinecraftServer s) {
        Rig.begin(s);
        try {
            M4.arena();
            paxel(SILK);
            List<BlockPos> cells = Rig.cube(1, 1, 1, 3, 3, 3, Blocks.COAL_ORE);
            int before = energy();
            Rig.strike(Rig.at(2, 2, 3), false);
            int cost = before - energy();
            Rig.check("jdt: not sneaking, the paxel breaks one block for energy", Rig.air(cells) == 1 && cost > 0, "air " + Rig.air(cells) + ", energy " + cost);
            Rig.grab();
            for (boolean animation : new boolean[]{false, true}) {
                for (int drops = 0; drops <= 1; drops++) {
                    String name = "jdt paxel (" + (animation ? "chain" : "instant") + ", loot " + (drops == 1 ? "at feet" : "at the vein") + ")";
                    M4.arena();
                    Config.use((animation ? Config.Values.DEFAULTS : Rig.PLAIN).drops(drops));
                    paxel(SILK);
                    cells = Rig.cube(1, 1, 1, 3, 3, 3, Blocks.COAL_ORE);
                    before = energy();
                    int stat = Rig.player.getStats().getValue(Stats.BLOCK_MINED.get(Blocks.COAL_ORE));
                    Rig.strike(Rig.at(2, 2, 3), true);
                    Rig.settle();
                    Rig.eq(name + ": the whole vein broke", 27, Rig.air(cells));
                    Rig.eq(name + ": energy charged once per block", 27 * cost, before - energy());
                    Rig.eq(name + ": the mined stat counts each block once", 27, Rig.player.getStats().getValue(Stats.BLOCK_MINED.get(Blocks.COAL_ORE)) - stat);
                    M4.noLeak(name);
                    Rig.Loot loot = Rig.grab();
                    Rig.check(name + ": loot is exactly 27 coal_ore", loot.count(Items.COAL_ORE) == 27 && loot.total() == 27, loot.items().toString());
                }
            }
            M4.arena();
            give("ferricore_pickaxe", SILK);
            cells = Rig.cube(1, 1, 1, 3, 3, 3, Blocks.COAL_ORE);
            Rig.strike(Rig.at(2, 2, 3), true);
            Rig.eq("jdt ferricore pickaxe: the whole vein broke", 27, Rig.air(cells));
            Rig.eq("jdt ferricore pickaxe: wear once per block", 27, Rig.player.getMainHandItem().getDamageValue());
            Rig.eq("jdt ferricore pickaxe: loot", 27, Rig.grab().count(Items.COAL_ORE));

            M4.arena();
            paxel(SILK);
            cells = Rig.cube(1, 1, 1, 6, 2, 2, Blocks.COAL_ORE);
            BreakGuard.allow = (level, pos) -> pos.getX() < Rig.base.getX() + 4;
            Rig.strike(Rig.at(1, 1, 2), true);
            BreakGuard.allow = null;
            Rig.eq("jdt paxel with a claim: only the allowed half broke", 12, Rig.air(cells));
            Rig.eq("jdt paxel with a claim: loot of the 12", 12, Rig.grab().count(Items.COAL_ORE));

            ability("ore miner", "justdirethings:oreminer_upgrade_installed=true");
            ability("hammer", "justdirethings:hammer_upgrade_installed=true");
        } finally {
            BreakGuard.allow = null;
            Config.use(Rig.PLAIN);
            Rig.player.setShiftKeyDown(false);
            Rig.clear();
        }
    }

    /** The paxel's own area abilities on top of a vein inside stone: reported, and no item may appear twice or vanish. */
    private static void ability(String what, String component) {
        for (boolean animation : new boolean[]{false, true}) {
            String name = "jdt " + what + " (" + (animation ? "chain" : "instant") + ")";
            M4.arena();
            Config.use(animation ? Config.Values.DEFAULTS : Rig.PLAIN);
            paxel(SILK + "," + component);
            List<BlockPos> stone = Rig.cube(0, 1, 1, 9, 5, 4, Blocks.STONE);
            List<BlockPos> coal = Rig.cube(3, 2, 2, 3, 3, 3, Blocks.COAL_ORE);
            Rig.player.setYRot(180f);
            Rig.player.setXRot(0f);
            Rig.strike(Rig.at(4, 2, 4), true);
            Rig.settle();
            int ore = Rig.air(coal), rock = Rig.air(stone) - ore;
            Rig.Loot loot = Rig.grab();
            Rig.eq(name + ": the whole vein broke", 27, ore);
            Rig.check(name + ": every broken block dropped once", loot.count(Items.COAL_ORE) == ore && loot.count(Items.STONE) == rock && loot.total() == ore + rock,
                "coal " + ore + ", stone " + rock + ", loot " + loot.items());
            M4.noLeak(name);
        }
    }
}
//?} else {
/*final class JdtScene {
    private JdtScene() {}

    static void equip(MinecraftServer s) {}

    static void run(MinecraftServer s) {}
}
*///?}
