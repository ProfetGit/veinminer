package io.github.profetgit.veinminer.server;

import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** The action-bar note for a player who mines an ore vein without holding sneak. Server thread only, in memory only. */
public final class SneakHint {
    private static final int COOLDOWN = 1200;
    private static final int MAX = 3;

    private record Shown(int tick, int times) {}

    private static final Map<UUID, Shown> SHOWN = new HashMap<>();
    private static final Set<UUID> VEINED = new HashSet<>();
    private static final Map<UUID, ServerPlayer> PENDING = new LinkedHashMap<>();

    private SneakHint() {}

    /** A break that passed every gate before the sneak one: queues the hint if sneaking was all that kept a vein from starting. */
    static void consider(ServerLevel level, ServerPlayer player, BlockPos pos, BlockState state, @Nullable BlockEntity be, String group, Config.Values cfg) {
        if (!cfg.feedback() || !due(player)) return;
        if (Groups.isCustom(group) || GroupData.tool(group) != GroupDef.Tool.PICKAXE) return;
        if (be != null || !Vein.toolFits(player, player.getMainHandItem(), state, group)) return;
        if (Lag.maxBlocks(GroupData.cap(group, cfg.maxBlocks())) < 2 || !hasMore(level, player, pos, group, cfg)) return;
        PENDING.put(player.getUUID(), player);
    }

    private static boolean hasMore(ServerLevel level, ServerPlayer player, BlockPos pos, String group, Config.Values cfg) {
        return !Vein.scan(level, player.position(), pos, group, 1, 27, cfg.diagonal()).isEmpty();
    }

    private static boolean due(ServerPlayer player) {
        if (VEINED.contains(player.getUUID())) return false;
        Shown s = SHOWN.get(player.getUUID());
        return s == null || (s.times < MAX && player.level().getServer().getTickCount() - s.tick >= COOLDOWN);
    }

    /** A vein is about to run: that player knows, so no hint for the rest of the session. */
    static void starting(ServerLevel level, ServerPlayer player, BlockPos pos, String group) {
        if (!VEINED.contains(player.getUUID()) && hasMore(level, player, pos, group, Config.get())) VEINED.add(player.getUUID());
    }

    /** After the tick's veins, so the breaks are done and a vein of the same tick wins. */
    static void send() {
        if (PENDING.isEmpty()) return;
        for (ServerPlayer player : PENDING.values()) {
            if (player.isRemoved() || !due(player)) continue;
            Shown s = SHOWN.get(player.getUUID());
            SHOWN.put(player.getUUID(), new Shown(player.level().getServer().getTickCount(), s == null ? 1 : s.times + 1));
            player.sendOverlayMessage(Component.translatableWithFallback("veinminer.msg.sneak_hint", "Hold %s to mine the whole vein", Component.keybind("key.sneak")));
        }
        PENDING.clear();
    }

    static void reset() {
        SHOWN.clear();
        VEINED.clear();
        PENDING.clear();
    }

    /** Tests: the once-a-minute wait is over for everyone. */
    public static void expire() {
        SHOWN.replaceAll((id, s) -> new Shown(s.tick - COOLDOWN, s.times));
    }
}
