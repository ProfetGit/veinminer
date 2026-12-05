package io.github.profetgit.veinminer.selftest;

import io.github.profetgit.veinminer.server.Api;
import io.github.profetgit.veinminer.server.Config;
import net.minecraft.server.MinecraftServer;

//? if >=1.21 {
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.block.Blocks;

/** Scene {@code addonjar}: an installed Enchanted Veinminer jar (a ModTest addon) gates veins on its enchantment. */
final class AddonJar {
    private AddonJar() {}

    static void run(MinecraftServer s) {
        Rig.begin(s);
        Config.use(Rig.PLAIN);
        ResourceKey<Enchantment> key = ResourceKey.create(Registries.ENCHANTMENT, Identifier.fromNamespaceAndPath("enchanted_veinminer", "veinminer"));
        ItemStack enchanted = new ItemStack(Items.IRON_PICKAXE);
        enchanted.enchant(s.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(key), 1);
        int hints = Api.hintRuns();
        Config.use(Rig.PLAIN.feedback(false));
        Rig.eq("addon jar: messages off, plain pickaxe still breaks one block", 1, mine(new ItemStack(Items.IRON_PICKAXE)));
        Rig.eq("addon jar: messages off, no hint", hints, Api.hintRuns());
        Config.use(Rig.PLAIN);
        Rig.eq("addon jar: plain pickaxe breaks one block", 1, mine(new ItemStack(Items.IRON_PICKAXE)));
        Rig.eq("addon jar: the veto says what is missing", hints + 1, Api.hintRuns());
        mine(new ItemStack(Items.IRON_PICKAXE));
        Rig.eq("addon jar: no second hint within a minute", hints + 1, Api.hintRuns());
        Rig.eq("addon jar: enchanted pickaxe mines the whole vein", 27, mine(enchanted));
        Rig.clear();
    }

    private static int mine(ItemStack tool) {
        Rig.clear();
        Rig.hold(tool);
        List<BlockPos> cells = Rig.cube(1, 1, 1, 3, 3, 3, Blocks.COAL_ORE);
        Rig.strike(Rig.at(2, 2, 2), true);
        int air = Rig.air(cells);
        Rig.grab();
        return air;
    }
}
//?} else {
/*final class AddonJar {
    private AddonJar() {}

    private static net.minecraft.world.item.enchantment.Enchantment ench;

    // 1.20.1: the add-on is code (no data-driven enchantments), so the scene also covers where the enchantment shows up
    static void run(MinecraftServer s) {
        Rig.begin(s);
        Config.use(Rig.PLAIN);
        ench = net.minecraft.core.registries.BuiltInRegistries.ENCHANTMENT.get(new net.minecraft.resources.ResourceLocation("enchanted_veinminer", "veinminer"));
        Rig.check("addon jar: enchantment registered", ench != null, "missing");
        if (ench == null) return;
        Rig.eq("addon jar: plain pickaxe breaks one block", 1, mine(pick(false), net.minecraft.world.level.block.Blocks.COAL_ORE));
        Rig.eq("addon jar: enchanted pickaxe mines the whole vein", 27, mine(pick(true), net.minecraft.world.level.block.Blocks.COAL_ORE));
        Config.use(Rig.PLAIN.group("dirt", true));
        io.github.profetgit.veinminer.server.Groups.invalidate();
        Rig.eq("addon jar: dirt on, plain shovel still veins", 27, mine(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.IRON_SHOVEL), net.minecraft.world.level.block.Blocks.DIRT));
        Config.use(Rig.PLAIN);
        io.github.profetgit.veinminer.server.Groups.invalidate();
        var picks = new net.minecraft.world.item.Item[] {net.minecraft.world.item.Items.WOODEN_PICKAXE, net.minecraft.world.item.Items.IRON_PICKAXE,
            net.minecraft.world.item.Items.NETHERITE_PICKAXE, net.minecraft.world.item.Items.BOOK};
        for (var item : picks) Rig.check("addon jar: table offers it for " + item, offered(30, item), "not offered");
        for (var item : new net.minecraft.world.item.Item[] {net.minecraft.world.item.Items.IRON_SHOVEL, net.minecraft.world.item.Items.IRON_AXE,
                net.minecraft.world.item.Items.IRON_HOE, net.minecraft.world.item.Items.IRON_SWORD}) {
            Rig.check("addon jar: table never offers it for " + item, !offered(30, item), "offered");
            Rig.check("addon jar: cannot enchant " + item, !ench.canEnchant(new net.minecraft.world.item.ItemStack(item)), "canEnchant");
        }
        Rig.check("addon jar: table still offers shovels something", !net.minecraft.world.item.enchantment.EnchantmentHelper
            .getAvailableEnchantmentResults(30, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.IRON_SHOVEL), false).isEmpty(), "empty");
        var pickaxe = net.minecraft.world.item.Items.IRON_PICKAXE;
        Rig.check("addon jar: table power 15..65 like Fortune I", !offered(14, pickaxe) && offered(15, pickaxe) && offered(65, pickaxe) && !offered(66, pickaxe), "range");
        Rig.check("addon jar: found like Fortune (not treasure, tradeable, discoverable, rare)", !ench.isTreasureOnly() && ench.isTradeable()
            && ench.isDiscoverable() && ench.getRarity().getWeight() == 2 && ench.getMaxLevel() == 1, "flags");
        Rig.check("addon jar: combines with Fortune and Silk Touch",
            ench.isCompatibleWith(net.minecraft.world.item.enchantment.Enchantments.BLOCK_FORTUNE)
            && ench.isCompatibleWith(net.minecraft.world.item.enchantment.Enchantments.SILK_TOUCH), "incompatible");
        Rig.eq("addon jar: anvil puts the book on a pickaxe", 1, anvil(pickaxe));
        Rig.eq("addon jar: anvil refuses the book on a shovel", 0, anvil(net.minecraft.world.item.Items.IRON_SHOVEL));
        String name = ench.getFullname(1).getString();
        Rig.check("addon jar: named Veinminer", name.equals("Veinminer"), name);
        Rig.clear();
    }

    private static net.minecraft.world.item.ItemStack pick(boolean enchanted) {
        var stack = new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.IRON_PICKAXE);
        if (enchanted) stack.enchant(ench, 1);
        return stack;
    }

    private static boolean offered(int power, net.minecraft.world.item.Item item) {
        return net.minecraft.world.item.enchantment.EnchantmentHelper
            .getAvailableEnchantmentResults(power, new net.minecraft.world.item.ItemStack(item), false).stream().anyMatch(i -> i.enchantment == ench);
    }

    private static int anvil(net.minecraft.world.item.Item tool) {
        var menu = new net.minecraft.world.inventory.AnvilMenu(1, Rig.player.getInventory(),
            net.minecraft.world.inventory.ContainerLevelAccess.create(Rig.level, Rig.at(0, 0, 0)));
        var creative = Rig.player.getAbilities().instabuild;
        Rig.player.getAbilities().instabuild = false;
        menu.getSlot(0).set(new net.minecraft.world.item.ItemStack(tool));
        menu.getSlot(1).set(net.minecraft.world.item.EnchantedBookItem.createForEnchantment(
            new net.minecraft.world.item.enchantment.EnchantmentInstance(ench, 1)));
        menu.createResult();
        var out = menu.getSlot(2).getItem();
        int level = out.isEmpty() ? 0 : net.minecraft.world.item.enchantment.EnchantmentHelper.getItemEnchantmentLevel(ench, out);
        Rig.player.getAbilities().instabuild = creative;
        return level;
    }

    private static int mine(net.minecraft.world.item.ItemStack tool, net.minecraft.world.level.block.Block block) {
        Rig.clear();
        Rig.hold(tool);
        var cells = Rig.cube(1, 1, 1, 3, 3, 3, block);
        Rig.strike(Rig.at(2, 2, 2), true);
        int air = Rig.air(cells);
        Rig.grab();
        return air;
    }
}
*///?}
