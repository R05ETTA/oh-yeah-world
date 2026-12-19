package com.ohyeah.ohyeahmod.item.pinkscarf;

import com.ohyeah.ohyeahmod.OhYeah;
import com.ohyeah.ohyeahmod.entity.tiansuluopinkscarf.TiansuluoPinkScarfEntity;
import com.ohyeah.ohyeahmod.registry.ModAttachments;
import com.ohyeah.ohyeahmod.registry.ModEntityTypes;
import com.ohyeah.ohyeahmod.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.neoforged.neoforge.event.entity.living.ArmorHurtEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.EnumMap;

@GameTestHolder(OhYeah.MODID)
@PrefixGameTestTemplate(false)
public final class PinkScarfWearableGameTests {
    private static final String TEMPLATE = "empty";

    private PinkScarfWearableGameTests() {
    }

    @GameTest(template = TEMPLATE, batch = "ohyeah_warm_scarf")
    public static void dropChanceAndPityAreBounded(GameTestHelper helper) {
        helper.assertTrue(Math.abs(PinkScarfRareDropLogic.dropChance(0) - 0.01F) < 1.0E-6F, "Base scarf drop chance");
        helper.assertTrue(Math.abs(PinkScarfRareDropLogic.dropChance(1) - 0.015F) < 1.0E-6F, "Looting I scarf drop chance");
        helper.assertTrue(Math.abs(PinkScarfRareDropLogic.dropChance(2) - 0.02F) < 1.0E-6F, "Looting II scarf drop chance");
        helper.assertTrue(Math.abs(PinkScarfRareDropLogic.dropChance(3) - 0.025F) < 1.0E-6F, "Looting III scarf drop chance");
        helper.assertTrue(Math.abs(PinkScarfRareDropLogic.dropChance(99) - 0.025F) < 1.0E-6F, "Scarf drop chance cap");

        PinkScarfPlayerData data = new PinkScarfPlayerData();
        for (int i = 0; i < PinkScarfRareDropLogic.FIRST_DROP_PITY_KILLS - 1; i++) {
            data.recordEligibleKill();
        }
        helper.assertFalse(data.eligibleWildKills() >= PinkScarfRareDropLogic.FIRST_DROP_PITY_KILLS, "Pity must not trigger on kill 99");
        data.recordEligibleKill();
        helper.assertTrue(data.eligibleWildKills() >= PinkScarfRareDropLogic.FIRST_DROP_PITY_KILLS, "Pity must trigger on kill 100");

        CompoundTag saved = data.serializeNBT(helper.getLevel().registryAccess());
        PinkScarfPlayerData restored = new PinkScarfPlayerData();
        restored.deserializeNBT(helper.getLevel().registryAccess(), saved);
        helper.assertTrue(restored.eligibleWildKills() >= PinkScarfRareDropLogic.FIRST_DROP_PITY_KILLS, "Pity count must survive serialization");
        restored.resolveFirstDrop();
        helper.assertFalse(restored.eligibleWildKills() >= PinkScarfRareDropLogic.FIRST_DROP_PITY_KILLS, "Resolved first drop must disable pity");
        helper.succeed();
    }

    @SuppressWarnings("removal")
    @GameTest(template = TEMPLATE, batch = "ohyeah_warm_scarf")
    public static void spawnEligibilityAndNbtAreStrict(GameTestHelper helper) {
        var player = helper.makeMockServerPlayerInLevel();
        TiansuluoPinkScarfEntity natural = createSpawned(helper, MobSpawnType.NATURAL, new BlockPos(2, 1, 2));
        helper.assertTrue(natural.state().isRareScarfDropEligible(), "Natural Scarf Luo must be marked eligible");
        helper.assertTrue(
                PinkScarfRareDropLogic.eligiblePlayer(natural, helper.getLevel(), natural.damageSources().playerAttack(player)) == player,
                "Natural wild adult killed by a player must be eligible"
        );

        TiansuluoPinkScarfEntity chunk = createSpawned(helper, MobSpawnType.CHUNK_GENERATION, new BlockPos(3, 1, 2));
        helper.assertTrue(chunk.state().isRareScarfDropEligible(), "Chunk-generation Scarf Luo must be eligible");
        for (MobSpawnType excluded : new MobSpawnType[]{
                MobSpawnType.EVENT,
                MobSpawnType.BREEDING,
                MobSpawnType.SPAWN_EGG,
                MobSpawnType.COMMAND
        }) {
            TiansuluoPinkScarfEntity entity = createSpawned(helper, excluded, new BlockPos(4, 1, 2));
            helper.assertFalse(entity.state().isRareScarfDropEligible(), excluded + " Scarf Luo must be ineligible");
        }

        CompoundTag saved = new CompoundTag();
        natural.addAdditionalSaveData(saved);
        TiansuluoPinkScarfEntity restored = ModEntityTypes.TIANSULUO_PINK_SCARF.get().create(helper.getLevel());
        helper.assertTrue(restored != null, "Restored Scarf Luo must be creatable");
        restored.readAdditionalSaveData(saved);
        helper.assertTrue(restored.state().isRareScarfDropEligible(), "Rare-drop eligibility must survive NBT");

        TiansuluoPinkScarfEntity legacy = ModEntityTypes.TIANSULUO_PINK_SCARF.get().create(helper.getLevel());
        helper.assertTrue(legacy != null, "Legacy Scarf Luo must be creatable");
        helper.assertFalse(legacy.state().isRareScarfDropEligible(), "Missing eligibility NBT must default to false");

        natural.tame(player);
        helper.assertTrue(
                PinkScarfRareDropLogic.eligiblePlayer(natural, helper.getLevel(), natural.damageSources().playerAttack(player)) == null,
                "Tamed Scarf Luo must never be eligible"
        );
        natural.setTame(false, false);
        natural.setBaby(true);
        helper.assertTrue(
                PinkScarfRareDropLogic.eligiblePlayer(natural, helper.getLevel(), natural.damageSources().playerAttack(player)) == null,
                "Baby Scarf Luo must never be eligible"
        );
        helper.succeed();
    }

    @SuppressWarnings("removal")
    @GameTest(template = TEMPLATE, batch = "ohyeah_warm_scarf")
    public static void pityDropSpawnsAndMobLootGateStopsProgress(GameTestHelper helper) {
        var player = helper.makeMockServerPlayerInLevel();
        TiansuluoPinkScarfEntity natural = createSpawned(helper, MobSpawnType.NATURAL, new BlockPos(2, 1, 2));
        PinkScarfPlayerData data = player.getData(ModAttachments.PINK_SCARF_PLAYER_DATA);
        for (int i = 0; i < PinkScarfRareDropLogic.FIRST_DROP_PITY_KILLS - 1; i++) {
            data.recordEligibleKill();
        }

        PinkScarfRareDropLogic.tryDrop(natural, helper.getLevel(), natural.damageSources().playerAttack(player));
        int scarfDrops = helper.getLevel().getEntitiesOfClass(
                ItemEntity.class,
                new AABB(natural.blockPosition()).inflate(2.0D),
                item -> item.getItem().is(ModItems.PINK_SCARF_WARM_SCARF.get())
        ).size();
        helper.assertValueEqual(scarfDrops, 1, "The 100th legal kill must spawn exactly one warm scarf");
        helper.assertTrue(data.firstDropResolved(), "Spawning the first scarf must resolve the player pity");

        var blockedPlayer = helper.makeMockServerPlayerInLevel();
        PinkScarfPlayerData blockedData = blockedPlayer.getData(ModAttachments.PINK_SCARF_PLAYER_DATA);
        TiansuluoPinkScarfEntity blocked = createSpawned(helper, MobSpawnType.NATURAL, new BlockPos(7, 1, 2));
        var rule = helper.getLevel().getGameRules().getRule(GameRules.RULE_DOMOBLOOT);
        boolean previous = rule.get();
        try {
            rule.set(false, helper.getLevel().getServer());
            PinkScarfRareDropLogic.tryDrop(blocked, helper.getLevel(), blocked.damageSources().playerAttack(blockedPlayer));
        } finally {
            rule.set(previous, helper.getLevel().getServer());
        }
        helper.assertValueEqual(blockedData.eligibleWildKills(), 0, "doMobLoot=false must not advance pity");
        helper.succeed();
    }

    @SuppressWarnings("removal")
    @GameTest(template = TEMPLATE, batch = "ohyeah_warm_scarf")
    public static void scarfWarmthDurabilityAndRepairRules(GameTestHelper helper) {
        var player = helper.makeMockServerPlayerInLevel();
        player.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        ItemStack scarf = new ItemStack(ModItems.PINK_SCARF_WARM_SCARF.get());
        player.setItemSlot(EquipmentSlot.HEAD, scarf);

        helper.assertTrue(PinkScarfWearableItem.isActive(scarf), "Fresh warm scarf must be active");
        helper.assertTrue(
                ModItems.PINK_SCARF_WARM_SCARF.get().isValidRepairItem(scarf, new ItemStack(Items.RED_WOOL)),
                "Red wool must repair the warm scarf"
        );

        player.setTicksFrozen(40);
        player.tickCount = 1;
        PinkScarfWearableEvents.applyWarmthTick(player);
        helper.assertValueEqual(player.getTicksFrozen(), 40, "Warmth must not alter thawing outside powder snow");

        player.setIsInPowderSnow(true);
        player.setTicksFrozen(40);
        player.tickCount = 1;
        PinkScarfWearableEvents.applyWarmthTick(player);
        helper.assertValueEqual(player.getTicksFrozen(), 39, "Warmth should cancel three of four freeze buildup ticks");

        for (int tick = 2; tick <= PinkScarfWearableProfile.WARMTH_DURABILITY_INTERVAL_TICKS; tick++) {
            player.tickCount = tick;
            player.setTicksFrozen(40);
            PinkScarfWearableEvents.applyWarmthTick(player);
        }
        helper.assertValueEqual(scarf.getDamageValue(), 1, "Ten seconds of active powder-snow warmth must consume one durability");

        scarf.setDamageValue(scarf.getMaxDamage() - 2);
        for (int tick = 1; tick <= PinkScarfWearableProfile.WARMTH_DURABILITY_INTERVAL_TICKS; tick++) {
            player.tickCount = tick;
            player.setTicksFrozen(40);
            PinkScarfWearableEvents.applyWarmthTick(player);
        }
        helper.assertValueEqual(scarf.getMaxDamage() - scarf.getDamageValue(), 1, "Warmth wear must stop at one remaining durability");
        helper.assertTrue(PinkScarfWearableItem.isDormant(scarf), "Scarf with one durability remaining must be dormant");
        helper.assertFalse(player.getItemBySlot(EquipmentSlot.HEAD).isEmpty(), "Dormant scarf must not break or disappear");

        player.setTicksFrozen(40);
        PinkScarfWearableEvents.applyWarmthTick(player);
        helper.assertValueEqual(player.getTicksFrozen(), 40, "Dormant scarf must not reduce freezing");
        helper.succeed();
    }

    @SuppressWarnings("removal")
    @GameTest(template = TEMPLATE, batch = "ohyeah_warm_scarf")
    public static void scarfDamageEventsOnlyChangeIntendedValues(GameTestHelper helper) {
        var player = helper.makeMockServerPlayerInLevel();
        ItemStack scarf = new ItemStack(ModItems.PINK_SCARF_WARM_SCARF.get());
        player.setItemSlot(EquipmentSlot.HEAD, scarf);

        DamageContainer freezeContainer = new DamageContainer(player.damageSources().freeze(), 4.0F);
        LivingDamageEvent.Pre freezeEvent = new LivingDamageEvent.Pre(player, freezeContainer);
        PinkScarfWearableEvents.onDamagePre(freezeEvent);
        helper.assertTrue(Math.abs(freezeEvent.getNewDamage() - 2.0F) < 1.0E-6F, "Active scarf must halve freezing damage");

        scarf.setDamageValue(scarf.getMaxDamage() - 1);
        DamageContainer dormantContainer = new DamageContainer(player.damageSources().freeze(), 4.0F);
        LivingDamageEvent.Pre dormantEvent = new LivingDamageEvent.Pre(player, dormantContainer);
        PinkScarfWearableEvents.onDamagePre(dormantEvent);
        helper.assertTrue(Math.abs(dormantEvent.getNewDamage() - 4.0F) < 1.0E-6F, "Dormant scarf must not reduce freezing damage");

        EnumMap<EquipmentSlot, ArmorHurtEvent.ArmorEntry> armor = new EnumMap<>(EquipmentSlot.class);
        armor.put(EquipmentSlot.HEAD, new ArmorHurtEvent.ArmorEntry(scarf, 1.0F));
        armor.put(EquipmentSlot.CHEST, new ArmorHurtEvent.ArmorEntry(new ItemStack(Items.IRON_CHESTPLATE), 1.0F));
        ArmorHurtEvent armorEvent = new ArmorHurtEvent(armor, player, player.damageSources().generic());
        PinkScarfWearableEvents.onArmorHurt(armorEvent);
        helper.assertTrue(Math.abs(armorEvent.getNewDamage(EquipmentSlot.HEAD)) < 1.0E-6F, "Warm scarf armor wear must be suppressed");
        helper.assertTrue(Math.abs(armorEvent.getNewDamage(EquipmentSlot.CHEST) - 1.0F) < 1.0E-6F, "Other armor wear must remain unchanged");
        helper.succeed();
    }

    private static TiansuluoPinkScarfEntity createSpawned(GameTestHelper helper, MobSpawnType spawnType, BlockPos pos) {
        TiansuluoPinkScarfEntity entity = ModEntityTypes.TIANSULUO_PINK_SCARF.get().create(helper.getLevel());
        helper.assertTrue(entity != null, "Scarf Luo must be creatable for " + spawnType);
        entity.moveTo(helper.absolutePos(pos), 0.0F, 0.0F);
        entity.finalizeSpawn(
                helper.getLevel(),
                helper.getLevel().getCurrentDifficultyAt(entity.blockPosition()),
                spawnType,
                null
        );
        return entity;
    }
}