package io.github.profetgit.veinminer.server;

import io.github.profetgit.veinminer.Veinminer;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jspecify.annotations.Nullable;

/**
 * The player's {@code custom_tools}: items (and item tags) that start an ore vein like a pickaxe. Resolved once after a
 * config change or tag reload; an entry no installed item or tag matches is skipped and logged, never removed from the
 * file. Server thread only.
 */
public final class Tools {
    private static volatile Set<Item> items;
    private static List<TagKey<Item>> tags = List.of();
    private static List<String> unknown = List.of();

    private Tools() {}

    public static void invalidate() {
        items = null;
    }

    /** Whether {@code stack} is one of the listed items or in a listed tag. */
    public static boolean listed(ItemStack stack) {
        if (stack.isEmpty()) return false;
        Set<Item> set = items;
        if (set == null) set = build();
        if (set.contains(stack.getItem())) return true;
        for (TagKey<Item> tag : tags) if (stack.is(tag)) return true;
        return false;
    }

    /** The {@code custom_tools} entries as of the last build that no installed item or tag matched. */
    public static List<String> unknown() {
        if (items == null) build();
        return unknown;
    }

    /** {@code entry} as stored in the file ({@code minecraft:stick}, {@code #c:tools}), or null when it is no item id or tag id. */
    public static @Nullable String normalize(String entry) {
        String text = entry.trim();
        boolean tag = text.startsWith("#");
        Identifier id = Identifier.tryParse(tag ? text.substring(1) : text);
        if (id == null) return null;
        return (tag ? "#" : "") + id;
    }

    /** Whether an installed item or item tag has this (normalised) entry's id. */
    public static boolean exists(String norm) {
        if (norm.startsWith("#")) {
            return BuiltInRegistries.ITEM.get(TagKey.create(Registries.ITEM, Identifier.tryParse(norm.substring(1)))).isPresent();
        }
        var item = BuiltInRegistries.ITEM.getOptional(Identifier.tryParse(norm));
        return item.isPresent() && item.get() != Items.AIR;
    }

    /** Every item tag id as {@code #ns:path}, for command suggestions. */
    public static List<String> tagNames() {
        List<String> out = new ArrayList<>();
        for (var tag : (Iterable<net.minecraft.core.HolderSet.Named<Item>>) BuiltInRegistries.ITEM.getTags()::iterator) out.add("#" + tag.key().location());
        return out;
    }

    private static Set<Item> build() {
        Set<Item> set = new HashSet<>();
        List<TagKey<Item>> tagList = new ArrayList<>();
        List<String> bad = new ArrayList<>();
        for (String entry : Config.get().customTools()) {
            String norm = normalize(entry);
            if (norm == null || !exists(norm)) {
                bad.add(entry);
            } else if (norm.startsWith("#")) {
                tagList.add(TagKey.create(Registries.ITEM, Identifier.tryParse(norm.substring(1))));
            } else {
                set.add(BuiltInRegistries.ITEM.getOptional(Identifier.tryParse(norm)).get());
            }
        }
        if (!bad.isEmpty()) Veinminer.LOG.warn("Veinminer: custom_tools entries skipped, no such item or tag is installed: {}", bad);
        tags = List.copyOf(tagList);
        unknown = List.copyOf(bad);
        items = set;
        return set;
    }
}
