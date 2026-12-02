package io.github.profetgit.veinminer.client.config;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jspecify.annotations.Nullable;

/** What the client knows about items and item tags, for the custom tool list: names, icons and lookups of {@code custom_tools} entries. */
final class ToolIndex {
    /** An item the player can search for. */
    record Entry(String id, String name, String lower, Item item) {}

    /** An item tag the client knows (only inside a world). */
    record Tag(String id, String name, int size, @Nullable Item first) {}

    private ToolIndex() {}

    static List<Entry> items() {
        List<Entry> out = new ArrayList<>();
        for (Item item : BuiltInRegistries.ITEM) {
            if (item == Items.AIR) continue;
            String id = BuiltInRegistries.ITEM.getKey(item).toString();
            String name = item.getDefaultInstance().getHoverName().getString();
            out.add(new Entry(id, name, name.toLowerCase(Locale.ROOT), item));
        }
        out.sort(Comparator.comparing(Entry::lower).thenComparing(Entry::id));
        return out;
    }

    static List<Tag> tags() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return List.of();
        try {
            List<Tag> out = new ArrayList<>();
            Compat.itemTags().forEach(named -> {
                String id = named.key().location().toString();
                Item first = named.stream().map(h -> h.value()).findFirst().orElse(null);
                out.add(new Tag(id, BlockIndex.tagName(id), named.size(), first));
            });
            out.sort(Comparator.comparing(Tag::id));
            return out;
        } catch (RuntimeException e) {
            return List.of();
        }
    }

    /** The item for {@code namespace:path}, or null when the id is bad or no such item is installed. */
    static @Nullable Item item(String id) {
        Identifier key = Identifier.tryParse(id);
        if (key == null) return null;
        Optional<Item> found = BuiltInRegistries.ITEM.getOptional(key);
        return found.filter(i -> i != Items.AIR).orElse(null);
    }

    static String idOf(Item item) {
        return BuiltInRegistries.ITEM.getKey(item).toString();
    }

    static ItemStack icon(@Nullable Item item) {
        return item == null ? ItemStack.EMPTY : item.getDefaultInstance();
    }

    /** What a player reads for a {@code custom_tools} entry: "Copper Pickaxe", "Pickaxes (tag)", "mymod:nope (not found)". */
    static String label(String entry) {
        if (entry.startsWith("#")) {
            String id = entry.substring(1);
            List<Tag> known = tags();
            if (!known.isEmpty() && known.stream().noneMatch(t -> t.id().equals(id))) return entry + " (not found)";
            return BlockIndex.tagName(id) + " (tag)";
        }
        Item item = item(entry);
        return item == null ? entry + " (not found)" : item.getDefaultInstance().getHoverName().getString();
    }

    static ItemStack icon(String entry) {
        if (entry.startsWith("#")) {
            String id = entry.substring(1);
            for (Tag t : tags()) if (t.id().equals(id)) return icon(t.first());
            return ItemStack.EMPTY;
        }
        return icon(item(entry));
    }
}
