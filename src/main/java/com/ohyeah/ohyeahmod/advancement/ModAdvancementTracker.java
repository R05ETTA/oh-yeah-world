package com.ohyeah.ohyeahmod.advancement;

import com.ohyeah.ohyeahmod.OhYeah;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

/** 服务端统一发放新天素罗进度。 */
public final class ModAdvancementTracker {
    private ModAdvancementTracker() {
    }

    public static void award(ServerPlayer player, String advancementId) {
        award(player, advancementId, "complete");
    }

    public static void award(ServerPlayer player, String advancementId, String criterion) {
        if (player == null) {
            return;
        }
        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }
        AdvancementHolder advancement = server.getAdvancements().get(ModAdvancementIds.id(advancementId));
        if (advancement == null) {
            return;
        }
        if (!advancement.value().criteria().containsKey(criterion)) {
            OhYeah.LOGGER.warn("Unknown criterion '{}' for advancement '{}'", criterion, advancementId);
            return;
        }
        awardParentChain(player, server, advancement);
        player.getAdvancements().award(advancement, criterion);
    }

    private static void awardParentChain(ServerPlayer player, MinecraftServer server, AdvancementHolder advancement) {
        AdvancementHolder current = advancement;
        while (current.value().parent().isPresent()) {
            AdvancementHolder parent = server.getAdvancements().get(current.value().parent().get());
            if (parent == null) {
                return;
            }
            if (parent.value().criteria().containsKey("complete")) {
                player.getAdvancements().award(parent, "complete");
            }
            current = parent;
        }
    }
}
