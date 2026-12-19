package com.ohyeah.ohyeahmod.item.pinkscarf;

import com.ohyeah.ohyeahmod.OhYeah;
import com.ohyeah.ohyeahmod.advancement.ModAdvancementIds;
import com.ohyeah.ohyeahmod.advancement.ModAdvancementTracker;
import com.ohyeah.ohyeahmod.registry.ModItems;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.ArmorHurtEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** 区肠围巾的公共游戏事件入口。 */
@EventBusSubscriber(modid = OhYeah.MODID)
public final class PinkScarfWearableEvents {
    private PinkScarfWearableEvents() {
    }

    @SubscribeEvent
    public static void onDamagePre(LivingDamageEvent.Pre event) {
        if (event.getEntity() instanceof ServerPlayer player
                && event.getSource().is(DamageTypeTags.IS_FREEZING)
                && PinkScarfWearableItem.isActive(player.getItemBySlot(EquipmentSlot.HEAD))) {
            event.setNewDamage(event.getNewDamage() * PinkScarfWearableProfile.FREEZE_DAMAGE_MULTIPLIER);
        }
    }

    @SubscribeEvent
    public static void onArmorHurt(ArmorHurtEvent event) {
        if (event.getArmorItemStack(EquipmentSlot.HEAD).getItem() instanceof PinkScarfWearableItem) {
            event.setNewDamage(EquipmentSlot.HEAD, 0.0F);
        }
    }

    @SubscribeEvent
    public static void onItemPickup(ItemEntityPickupEvent.Post event) {
        if (event.getPlayer() instanceof ServerPlayer player
                && event.getOriginalStack().is(ModItems.PINK_SCARF_WARM_SCARF.get())) {
            ModAdvancementTracker.award(player, ModAdvancementIds.ONE_PERCENT_WARMTH);
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            applyWarmthTick(player);
        }
    }

    static void applyWarmthTick(ServerPlayer player) {
        ItemStack scarf = player.getItemBySlot(EquipmentSlot.HEAD);
        if (!PinkScarfWearableItem.isActive(scarf) || !player.isInPowderSnow) {
            return;
        }

        // 每 4 tick 抵消 3 tick 冻结积累，净积累速度降为 25%。
        int frozenTicks = player.getTicksFrozen();
        if (frozenTicks > 0
                && player.tickCount % PinkScarfWearableProfile.FREEZE_ACCUMULATION_PERIOD_TICKS != 0) {
            player.setTicksFrozen(frozenTicks - 1);
        }
        if (player.tickCount % PinkScarfWearableProfile.WARMTH_DURABILITY_INTERVAL_TICKS == 0) {
            scarf.hurtAndBreak(1, player, EquipmentSlot.HEAD);
        }
    }
}
