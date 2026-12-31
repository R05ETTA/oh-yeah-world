package com.ohyeah.ohyeahmod.advancement;

import net.minecraft.server.level.ServerPlayer;

/** 通过自定义进度触发器触发玩法事件，并按进度树补全父进度。 */
public final class ModAdvancementTracker {
    private ModAdvancementTracker() {
    }

    public static void trigger(ServerPlayer player, String advancementId) {
        if (player == null) {
            return;
        }
        String current = advancementId;
        while (current != null) {
            ModCriteriaTriggers.trigger(player, current);
            current = ModAdvancementIds.parentOf(current).orElse(null);
        }
    }
}
