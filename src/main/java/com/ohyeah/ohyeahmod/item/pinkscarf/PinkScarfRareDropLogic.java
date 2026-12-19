package com.ohyeah.ohyeahmod.item.pinkscarf;

import com.ohyeah.ohyeahmod.entity.tiansuluopinkscarf.TiansuluoPinkScarfEntity;
import com.ohyeah.ohyeahmod.registry.ModAttachments;
import com.ohyeah.ohyeahmod.registry.ModItems;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameRules;

/** 区肠围巾的掉落资格、抢夺加成和首件保底。 */
public final class PinkScarfRareDropLogic {
    private static final float BASE_DROP_CHANCE = 0.01F;
    private static final float LOOTING_DROP_BONUS = 0.005F;
    private static final int MAX_LOOTING_LEVEL = 3;
    public static final int FIRST_DROP_PITY_KILLS = 100;

    private PinkScarfRareDropLogic() {
    }

    public static void tryDrop(TiansuluoPinkScarfEntity entity, ServerLevel level, DamageSource source) {
        ServerPlayer player = eligiblePlayer(entity, level, source);
        if (player == null) {
            return;
        }

        PinkScarfPlayerData data = player.getData(ModAttachments.PINK_SCARF_PLAYER_DATA);
        boolean firstDropPending = !data.firstDropResolved();
        if (firstDropPending) {
            data.recordEligibleKill();
        }

        boolean pity = firstDropPending && data.eligibleWildKills() >= FIRST_DROP_PITY_KILLS;
        if (!pity && entity.getRandom().nextFloat() >= dropChance(getLootingLevel(level, player))) {
            return;
        }

        entity.spawnAtLocation(ModItems.PINK_SCARF_WARM_SCARF.get());
        if (firstDropPending) {
            data.resolveFirstDrop();
        }
    }

    static ServerPlayer eligiblePlayer(
            TiansuluoPinkScarfEntity entity,
            ServerLevel level,
            DamageSource source
    ) {
        if (!level.getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT)
                || entity.isBaby()
                || entity.isTame()
                || !entity.state().isRareScarfDropEligible()) {
            return null;
        }
        return source.getEntity() instanceof ServerPlayer player ? player : null;
    }

    static float dropChance(int lootingLevel) {
        int looting = Math.min(MAX_LOOTING_LEVEL, lootingLevel);
        return BASE_DROP_CHANCE + looting * LOOTING_DROP_BONUS;
    }

    private static int getLootingLevel(ServerLevel level, ServerPlayer player) {
        var looting = level.registryAccess()
                .lookupOrThrow(Registries.ENCHANTMENT)
                .getOrThrow(Enchantments.LOOTING);
        return EnchantmentHelper.getEnchantmentLevel(looting, player);
    }
}
