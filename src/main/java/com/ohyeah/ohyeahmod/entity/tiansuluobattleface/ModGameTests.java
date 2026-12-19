package com.ohyeah.ohyeahmod.entity.tiansuluobattleface;

import com.ohyeah.ohyeahmod.ModEvents;
import com.ohyeah.ohyeahmod.OhYeah;
import com.ohyeah.ohyeahmod.advancement.ModAdvancementIds;
import com.ohyeah.ohyeahmod.advancement.ModAdvancementTracker;
import com.ohyeah.ohyeahmod.block.LuanluanEggBlock;
import com.ohyeah.ohyeahmod.block.LuanluanEggBlockEntity;
import com.ohyeah.ohyeahmod.registry.ModBlocks;
import com.ohyeah.ohyeahmod.registry.ModItems;
import com.ohyeah.ohyeahmod.entity.suxia.SuxiaEntity;
import com.ohyeah.ohyeahmod.entity.suxia.SuxiaProfile;
import com.ohyeah.ohyeahmod.entity.logic.SleepWakeGameplayCoordinator;
import com.ohyeah.ohyeahmod.entity.suxia.SuxiaLuanluanProjectileEntity;
import com.ohyeah.ohyeahmod.entity.tiansuluo.RetaliationAnger;
import com.ohyeah.ohyeahmod.entity.tiansuluopinkscarf.PinkScarfLayEggGoal;
import com.ohyeah.ohyeahmod.entity.tiansuluopinkscarf.PinkScarfProfile;
import com.ohyeah.ohyeahmod.entity.tiansuluopinkscarf.PinkScarfProjectileEntity;
import com.ohyeah.ohyeahmod.entity.tiansuluopinkscarf.TiansuluoPinkScarfEntity;
import com.ohyeah.ohyeahmod.entity.tiansuluopinkscarf.spawn.TiansuluoPinkScarfBedWakeSpawner;
import com.ohyeah.ohyeahmod.registry.ModEntityTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.UUID;

@GameTestHolder(OhYeah.MODID)
@PrefixGameTestTemplate(false)
public final class ModGameTests {
    private static final String TEMPLATE = "empty";

    private ModGameTests() {
    }

    @SuppressWarnings("removal")
    @GameTest(template = TEMPLATE, batch = "ohyeah_sitting")
    public static void ownerCanRidePinkAndToggleBattleFaceSitting(GameTestHelper helper) {
        var owner = helper.makeMockServerPlayerInLevel();
        owner.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);

        TiansuluoPinkScarfEntity pinkScarf = helper.spawn(
                ModEntityTypes.TIANSULUO_PINK_SCARF.get(),
                new BlockPos(2, 1, 2)
        );
        pinkScarf.tame(owner);
        helper.assertFalse(pinkScarf.shouldTryTeleportToOwner(), "Scarf Luo should never use automatic owner teleport");
        helper.assertTrue(
                pinkScarf.mobInteract(owner, InteractionHand.MAIN_HAND).consumesAction(),
                "Owner empty-hand interaction should be consumed for Scarf Luo riding"
        );
        helper.assertTrue(owner.getVehicle() == pinkScarf, "The owner should ride an adult tamed Scarf Luo");
        var rideAdvancement = owner.getServer().getAdvancements()
                .get(ModAdvancementIds.id(ModAdvancementIds.RIDE_SCARF_LUO));
        helper.assertTrue(
                owner.getAdvancements().getOrStartProgress(rideAdvancement).isDone(),
                "Riding the Scarf Luo should award the riding advancement"
        );
        owner.stopRiding();

        TiansuluoBattleFaceEntity battleFace = helper.spawn(
                ModEntityTypes.TIANSULUO_BATTLE_FACE.get(),
                new BlockPos(4, 1, 2)
        );
        battleFace.tame(owner);
        helper.assertFalse(battleFace.shouldTryTeleportToOwner(), "Battle Face should never use automatic owner teleport");
        helper.assertTrue(
                battleFace.mobInteract(owner, InteractionHand.MAIN_HAND).consumesAction(),
                "Owner empty-hand interaction should be consumed for Battle Face"
        );
        helper.assertTrue(battleFace.isOrderedToSit(), "Battle Face should be ordered to sit");
        battleFace.mobInteract(owner, InteractionHand.MAIN_HAND);
        helper.assertFalse(battleFace.isOrderedToSit(), "Second interaction should order Battle Face to stand");

        helper.succeed();
    }

    @SuppressWarnings("removal")
    @GameTest(template = TEMPLATE, batch = "ohyeah_notice", timeoutTicks = 40)
    public static void eachTiansuluoNoticesNearbyPlayerOnce(GameTestHelper helper) {
        var player = helper.makeMockServerPlayerInLevel();

        TiansuluoPinkScarfEntity pinkScarf = helper.spawn(
                ModEntityTypes.TIANSULUO_PINK_SCARF.get(),
                new BlockPos(2, 1, 2)
        );
        TiansuluoBattleFaceEntity battleFace = helper.spawn(
                ModEntityTypes.TIANSULUO_BATTLE_FACE.get(),
                new BlockPos(4, 1, 2)
        );
        player.teleportTo(pinkScarf.getX() + 2.0D, pinkScarf.getY(), pinkScarf.getZ());

        helper.runAtTickTime(20, () -> {
            helper.assertTrue(pinkScarf.state().hasNoticedPlayer(), "Scarf Luo should notice the nearby player");
            helper.assertTrue(battleFace.state().hasNoticedPlayer(), "Battle Face should notice the nearby player");
            helper.succeed();
        });
    }

    @GameTest(template = TEMPLATE, batch = "ohyeah_breeding")
    public static void anyPlayerCanBreedTamedBattleFacesWithLikedFood(GameTestHelper helper) {
        var feeder = helper.makeMockPlayer(GameType.SURVIVAL);
        UUID ownerUuid = UUID.randomUUID();

        TiansuluoBattleFaceEntity first = helper.spawn(
                ModEntityTypes.TIANSULUO_BATTLE_FACE.get(),
                new BlockPos(2, 1, 2)
        );
        TiansuluoBattleFaceEntity second = helper.spawn(
                ModEntityTypes.TIANSULUO_BATTLE_FACE.get(),
                new BlockPos(4, 1, 2)
        );
        for (TiansuluoBattleFaceEntity entity : new TiansuluoBattleFaceEntity[]{first, second}) {
            entity.setTame(true, true);
            entity.setOwnerUUID(ownerUuid);
            entity.setAge(0);
            entity.setHealth(entity.getMaxHealth());
            feeder.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.WHEAT));
            helper.assertTrue(
                    entity.mobInteract(feeder, InteractionHand.MAIN_HAND).consumesAction(),
                    "Liked food interaction should be consumed"
            );
            helper.assertTrue(entity.isInLove(), "Tamed Battle Face should enter love mode");
            helper.assertFalse(entity.isOwnedBy(feeder), "The feeding player must not need to be the owner");
        }

        helper.assertTrue(first.canMate(second), "Two fed, tamed Battle Faces should be able to mate");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, batch = "ohyeah_food")
    public static void xiamiHuhuIsFavoriteFoodForAllSpecies(GameTestHelper helper) {
        ItemStack xiamiHuhu = new ItemStack(ModItems.XIAMI_HUHU.get());
        ItemStack wheat = new ItemStack(Items.WHEAT);

        helper.assertTrue(BattleFaceProfile.FOODS.isFavorite(xiamiHuhu), "Battle Face should treat Xiami Huhu as favorite food");
        helper.assertTrue(PinkScarfProfile.FOODS.isFavorite(xiamiHuhu), "Scarf Luo should treat Xiami Huhu as favorite food");
        helper.assertTrue(SuxiaProfile.FOODS.isFavorite(xiamiHuhu), "Suxia should treat Xiami Huhu as favorite food");
        helper.assertTrue(BattleFaceProfile.FOODS.isFood(wheat), "Liked food should remain valid for feeding");
        helper.assertFalse(BattleFaceProfile.FOODS.isFavorite(wheat), "Liked food should not be considered favorite food for tempting");
        helper.succeed();
    }
    @GameTest(template = TEMPLATE, batch = "ohyeah_breeding", timeoutTicks = 100)
    public static void pinkScarfCanLayEggInsideFencePen(GameTestHelper helper) {
        for (int y = 1; y <= 2; y++) {
            for (int x = 1; x <= 5; x++) {
                helper.setBlock(new BlockPos(x, y, 1), Blocks.OAK_FENCE);
                helper.setBlock(new BlockPos(x, y, 5), Blocks.OAK_FENCE);
            }
            for (int z = 2; z <= 4; z++) {
                helper.setBlock(new BlockPos(1, y, z), Blocks.OAK_FENCE);
                helper.setBlock(new BlockPos(5, y, z), Blocks.OAK_FENCE);
            }
        }
        for (int x = 2; x <= 4; x++) {
            for (int z = 2; z <= 4; z++) {
                helper.setBlock(new BlockPos(x, 0, z), Blocks.GRASS_BLOCK);
            }
        }
        for (int x = 2; x <= 4; x++) {
            for (int z = 2; z <= 4; z++) {
                helper.setBlock(new BlockPos(x, 1, z), Blocks.AIR);
            }
        }


        TiansuluoPinkScarfEntity carrier = helper.spawn(
                ModEntityTypes.TIANSULUO_PINK_SCARF.get(),
                new BlockPos(3, 1, 3)
        );
        carrier.state().setHasCarriedEggBlock(carrier, true);
        carrier.state().setCarriedEggCount(1);
        BlockPos currentBase = carrier.blockPosition().below();
        BlockPos currentEgg = carrier.blockPosition();
        helper.assertTrue(
                helper.getLevel().getBlockState(currentBase).isFaceSturdy(helper.getLevel(), currentBase, net.minecraft.core.Direction.UP),
                "The carrier base should be sturdy: " + currentBase
        );
        helper.assertTrue(helper.getLevel().isEmptyBlock(currentEgg), "The carrier egg position should be empty: " + currentEgg);
        helper.assertTrue(
                ModBlocks.TIANSULUO_PINK_SCARF_LUANLUAN_BLOCK.get().defaultBlockState()
                        .canSurvive(helper.getLevel(), currentEgg),
                "The Luanluan block should survive at: " + currentEgg
        );
        PinkScarfLayEggGoal goal = new PinkScarfLayEggGoal(carrier, 1);
        helper.assertTrue(goal.canUse(), "The carrier should find a reachable laying spot inside the pen");
        goal.start();
        goal.tick();

        var eggBlock = ModBlocks.TIANSULUO_PINK_SCARF_LUANLUAN_BLOCK.get();
        int eggCount = 0;
        for (int x = 2; x <= 4; x++) {
            for (int y = 1; y <= 2; y++) {
                for (int z = 2; z <= 4; z++) {
                    if (helper.getBlockState(new BlockPos(x, y, z)).is(eggBlock)) {
                        eggCount++;
                    }
                }
            }
        }
        helper.assertValueEqual(eggCount, 1, "A carrier should lay its Luanluan block inside a fenced pen");
        helper.assertTrue(
                helper.getLevel().getBlockEntity(currentEgg) instanceof LuanluanEggBlockEntity eggBlockEntity
                        && carrier.getUUID().equals(eggBlockEntity.getParentUuid()),
                "A laid Luanluan block should remember the Tiansuluo that produced it"
        );
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, batch = "ohyeah_egg", timeoutTicks = 700)
    public static void luanluanBlockHatchesOnSchedule(GameTestHelper helper) {
        BlockPos eggPos = new BlockPos(2, 1, 2);
        var eggBlock = ModBlocks.TIANSULUO_BATTLE_FACE_LUANLUAN_BLOCK.get();
        helper.setBlock(eggPos, eggBlock.defaultBlockState()
                .setValue(LuanluanEggBlock.EGGS, 4));

        helper.runAtTickTime(210, () ->
                helper.assertBlockProperty(eggPos, LuanluanEggBlock.HATCH, 1));
        helper.runAtTickTime(410, () ->
                helper.assertBlockProperty(eggPos, LuanluanEggBlock.HATCH, 2));
        helper.runAtTickTime(610, () -> {
            helper.assertBlockNotPresent(eggBlock, eggPos);
            int hatchedCount = helper.getLevel().getEntitiesOfClass(
                    TiansuluoBattleFaceEntity.class,
                    new AABB(helper.absolutePos(eggPos)).inflate(8.0D)
            ).size();
            helper.assertValueEqual(hatchedCount, 4, "A four-egg block should hatch four Battle Faces");
            helper.succeed();
        });
    }

    @GameTest(template = TEMPLATE, batch = "ohyeah_suxia", timeoutTicks = 40)
    public static void suxiaFiresOnDeathWhenMobLootIsDisabled(GameTestHelper helper) {
        BlockPos suxiaPos = new BlockPos(2, 1, 2);
        BlockPos absolutePos = helper.absolutePos(suxiaPos);
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = 0; dy <= 2; dy++) {
                for (int dz = -1; dz <= 1; dz++) {
                    helper.getLevel().setBlock(
                            absolutePos.offset(dx, dy, dz),
                            Blocks.WATER.defaultBlockState(),
                            3
                    );
                }
            }
        }

        SuxiaEntity suxia = helper.spawn(ModEntityTypes.SUXIA.get(), suxiaPos);
        suxia.setNoAi(true);
        suxia.setPos(absolutePos.getX() + 0.5D, absolutePos.getY() + 0.25D, absolutePos.getZ() + 0.5D);
        var attacker = helper.spawn(EntityType.COW, new BlockPos(7, 1, 2));
        helper.getLevel().getGameRules().getRule(GameRules.RULE_DOMOBLOOT)
                .set(false, helper.getLevel().getServer());
        helper.runAtTickTime(1, () -> {
            helper.assertTrue(suxia.isInWaterOrBubble(), "Suxia should be in water for the projectile test");
            suxia.hurt(suxia.damageSources().mobAttack(attacker), 1000.0F);
        });
        helper.runAtTickTime(2, () -> {
            int projectileCount = helper.getLevel().getEntitiesOfClass(
                    SuxiaLuanluanProjectileEntity.class,
                    new AABB(absolutePos).inflate(12.0D)
            ).size();
            helper.assertValueEqual(projectileCount, 1, "Suxia should fire one Luanluan on death");
            helper.succeed();
        });
    }

    @GameTest(template = TEMPLATE, batch = "ohyeah_riding")
    public static void riddenPinkLocksAttackedTarget(GameTestHelper helper) {
        var owner = helper.makeMockServerPlayerInLevel();
        TiansuluoPinkScarfEntity pinkScarf = helper.spawn(
                ModEntityTypes.TIANSULUO_PINK_SCARF.get(),
                new BlockPos(2, 1, 2)
        );
        pinkScarf.tame(owner);
        owner.setYRot(0.0F);
        owner.setXRot(0.0F);
        helper.assertTrue(owner.startRiding(pinkScarf), "The owner should be able to ride the Scarf Luo");
        pinkScarf.setOnGround(true);
        helper.assertTrue(pinkScarf.canJump(), "A ridden Scarf Luo should be able to jump from the ground");
        pinkScarf.onPlayerJump(90);
        helper.assertTrue(pinkScarf.getDeltaMovement().y > 0.8D, "A charged rider jump should add vertical velocity");

        var target = helper.spawn(EntityType.COW, new BlockPos(7, 1, 2));
        Vec3 targetDirection = new Vec3(
                target.getX() - pinkScarf.getX(),
                target.getY() + target.getBbHeight() * PinkScarfProfile.PROJECTILE_TARGET_HEIGHT_RATIO
                        - (pinkScarf.getY() + pinkScarf.getBbHeight() * PinkScarfProfile.PROJECTILE_MUZZLE_HEIGHT_RATIO),
                target.getZ() - pinkScarf.getZ()
        ).normalize();
        ModEvents.onPlayerAttack(new AttackEntityEvent(owner, target));
        var riderAttackAdvancement = owner.getServer().getAdvancements()
                .get(ModAdvancementIds.id(ModAdvancementIds.RIDER_ATTACK));
        helper.assertTrue(
                owner.getAdvancements().getOrStartProgress(riderAttackAdvancement).isDone(),
                "A ridden burst should award the rider attack advancement"
        );

        int projectileCount = helper.getLevel().getEntitiesOfClass(
                PinkScarfProjectileEntity.class,
                new AABB(helper.absolutePos(new BlockPos(2, 1, 2))).inflate(12.0D)
        ).size();
        helper.assertValueEqual(projectileCount, 1, "Riding attack should fire the first projectile immediately");
        PinkScarfProjectileEntity projectile = helper.getLevel().getEntitiesOfClass(
                PinkScarfProjectileEntity.class,
                new AABB(helper.absolutePos(new BlockPos(2, 1, 2))).inflate(12.0D)
        ).get(0);
        helper.assertTrue(
                Math.abs(projectile.getY() - (pinkScarf.getY() + pinkScarf.getBbHeight() * PinkScarfProfile.PROJECTILE_MUZZLE_HEIGHT_RATIO)) < 0.01D,
                "The riding projectile should use the Scarf Luo muzzle height"
        );
        helper.assertTrue(
                projectile.getDeltaMovement().normalize().dot(targetDirection) > 0.75D,
                "The riding projectile should lock onto the attacked target"
        );
        helper.assertTrue(pinkScarf.getTarget() == null, "Riding attack should not set a Scarf Luo AI target");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void collectingAllSpeciesCompletesFinalAdvancement(GameTestHelper helper) {
        var player = helper.makeMockServerPlayerInLevel();
        ModAdvancementTracker.awardEncounter(player, ModAdvancementIds.MEET_SCARF_LUO, "scarf_luo");
        ModAdvancementTracker.awardEncounter(player, ModAdvancementIds.MEET_BATTLE_FACE, "battle_face");
        ModAdvancementTracker.awardEncounter(player, ModAdvancementIds.MEET_SUXIA, "suxia");

        var finalAdvancement = player.getServer().getAdvancements()
                .get(ModAdvancementIds.id(ModAdvancementIds.COLLECT_SPECIES));
        helper.assertTrue(
                player.getAdvancements().getOrStartProgress(finalAdvancement).isDone(),
                "Collecting all species should complete the final advancement"
        );
        helper.succeed();
    }

    @SuppressWarnings("removal")
    @GameTest(template = TEMPLATE, batch = "ohyeah_sleep_wake")
    public static void nearbyPinkScarfBlocksBedWakeSpawn(GameTestHelper helper) {
        BlockPos relativeBedPos = new BlockPos(3, 1, 3);
        helper.setBlock(relativeBedPos, Blocks.RED_BED);
        BlockPos bedPos = helper.absolutePos(relativeBedPos);
        // 网格中相邻测试结构可能遗留实体，先清理 16 格范围以保证本测试独立。
        helper.getLevel().getEntitiesOfClass(
                TiansuluoPinkScarfEntity.class,
                new AABB(bedPos).inflate(SleepWakeGameplayCoordinator.SLEEP_WAKE_RADIUS)
        ).forEach(entity -> entity.discard());
        var player = helper.makeMockServerPlayerInLevel();

        helper.assertTrue(
                TiansuluoPinkScarfBedWakeSpawner.INSTANCE.canSpawnAt(player, bedPos),
                "A bed without nearby Scarf Luo should allow the wake-up pair"
        );

        TiansuluoPinkScarfEntity nearby = helper.spawn(
                ModEntityTypes.TIANSULUO_PINK_SCARF.get(),
                new BlockPos(4, 1, 3)
        );
        helper.assertFalse(
                TiansuluoPinkScarfBedWakeSpawner.INSTANCE.canSpawnAt(player, bedPos),
                "Any living Scarf Luo within 16 blocks should block the wake-up pair"
        );

        nearby.discard();
        helper.assertTrue(
                TiansuluoPinkScarfBedWakeSpawner.INSTANCE.canSpawnAt(player, bedPos),
                "Removed Scarf Luo should no longer block the wake-up pair"
        );
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, batch = "ohyeah_sitting_combat", timeoutTicks = 160)
    public static void sittingBattleFaceTemporarilyStandsForCombat(GameTestHelper helper) {
        TiansuluoBattleFaceEntity battleFace = helper.spawn(
                ModEntityTypes.TIANSULUO_BATTLE_FACE.get(),
                new BlockPos(2, 1, 3)
        );
        var target = helper.spawn(EntityType.COW, new BlockPos(5, 1, 3));

        battleFace.setTame(true, true);
        battleFace.setOwnerUUID(UUID.randomUUID());
        battleFace.setOrderedToSit(true);

        helper.startSequence()
                .thenExecuteAfter(20, () -> {
                    helper.assertTrue(battleFace.isTame(), "Battle Face should be tamed for the sitting goal");
                    helper.assertTrue(battleFace.isOrderedToSit(), "Battle Face should retain the sitting order");
                    helper.assertTrue(battleFace.onGround(), "Battle Face should be on the structure floor");
                    helper.assertTrue(battleFace.isInSittingPose(), "Battle Face should initially obey the sitting order");
                    battleFace.beginOwnerRetaliation(target);
                })
                .thenExecuteAfter(10, () -> {
                    helper.assertTrue(battleFace.isOrderedToSit(), "Combat must preserve the sitting order");
                    helper.assertFalse(battleFace.isInSittingPose(), "Battle Face should stand while retaliating");
                })
                .thenExecuteAfter(80, () -> {
                    helper.assertTrue(battleFace.isOrderedToSit(), "The sitting order should still be preserved");
                    helper.assertTrue(battleFace.isInSittingPose(), "Battle Face should sit again after combat");
                })
                .thenSucceed();
    }
    @GameTest(template = TEMPLATE, batch = "ohyeah_voice_chain", timeoutTicks = 40)
    public static void battleFaceAccumulatesAngerBeforeRetaliation(GameTestHelper helper) {
        TiansuluoBattleFaceEntity battleFace = helper.spawn(
                ModEntityTypes.TIANSULUO_BATTLE_FACE.get(),
                new BlockPos(2, 1, 2)
        );
        var attacker = helper.spawn(EntityType.COW, new BlockPos(4, 1, 2));

        helper.runAtTickTime(1, () -> {
            helper.assertTrue(
                    battleFace.hurt(battleFace.damageSources().mobAttack(attacker), 1.0F),
                    "The Battle Face should accept the test hit"
            );
            helper.assertTrue(
                    battleFace.state().retaliationAnger().anger() > 0,
                    "An accepted hit should increase retaliation anger"
            );
            helper.assertTrue(
                    battleFace.getTarget() == null,
                    "A low-anger hit should not immediately start retaliation"
            );
            helper.assertFalse(
                    battleFace.state().isRetaliationDeclareStarted(),
                    "The attack declaration must wait for the anger trigger"
            );
            helper.succeed();
        });
    }
    @SuppressWarnings("removal")
    @GameTest(template = TEMPLATE, batch = "ohyeah_voice_chain", timeoutTicks = 60)
    public static void tamedSpeciesIgnoreOwnerAndSameOwnerPets(GameTestHelper helper) {
        var owner = helper.makeMockServerPlayerInLevel();
        TiansuluoPinkScarfEntity scarfOwnerHit = helper.spawn(
                ModEntityTypes.TIANSULUO_PINK_SCARF.get(),
                new BlockPos(2, 1, 2)
        );
        TiansuluoPinkScarfEntity scarfPetHit = helper.spawn(
                ModEntityTypes.TIANSULUO_PINK_SCARF.get(),
                new BlockPos(3, 1, 2)
        );
        TiansuluoPinkScarfEntity sameOwnerPet = helper.spawn(
                ModEntityTypes.TIANSULUO_PINK_SCARF.get(),
                new BlockPos(4, 1, 2)
        );
        TiansuluoBattleFaceEntity battleFace = helper.spawn(
                ModEntityTypes.TIANSULUO_BATTLE_FACE.get(),
                new BlockPos(5, 1, 2)
        );
        var cow = helper.spawn(EntityType.COW, new BlockPos(7, 1, 2));
        for (TiansuluoPinkScarfEntity entity : new TiansuluoPinkScarfEntity[]{scarfOwnerHit, scarfPetHit, sameOwnerPet}) {
            entity.tame(owner);
        }
        battleFace.tame(owner);

        helper.runAtTickTime(1, () -> {
            scarfOwnerHit.hurt(scarfOwnerHit.damageSources().playerAttack(owner), 2.0F);
            helper.assertValueEqual(scarfOwnerHit.state().retaliationAnger().anger(), 0, "Owner damage must not build Scarf Luo anger");
            helper.assertTrue(scarfOwnerHit.getTarget() == null, "Owner must not become a Scarf Luo retaliate target");

            scarfPetHit.hurt(scarfPetHit.damageSources().mobAttack(sameOwnerPet), 2.0F);
            helper.assertValueEqual(scarfPetHit.state().retaliationAnger().anger(), 0, "Same-owner pet damage must not build Scarf Luo anger");
            helper.assertTrue(scarfPetHit.getTarget() == null, "Same-owner pet must not become a Scarf Luo retaliate target");

            battleFace.beginOwnerRetaliation(owner);
            helper.assertTrue(battleFace.getTarget() == null, "Owner must not become a Battle Face retaliate target");
            battleFace.beginOwnerRetaliation(sameOwnerPet);
            helper.assertTrue(battleFace.getTarget() == null, "Same-owner pet must not become a Battle Face retaliate target");

            TiansuluoPinkScarfEntity wildScarf = helper.spawn(
                    ModEntityTypes.TIANSULUO_PINK_SCARF.get(),
                    new BlockPos(2, 1, 4)
            );
            wildScarf.hurt(wildScarf.damageSources().mobAttack(cow), 10.0F);
            helper.assertTrue(wildScarf.getTarget() == cow, "Wild Scarf Luo should still retaliate against a hostile mob");
            scarfOwnerHit.discard();
            scarfPetHit.discard();
            sameOwnerPet.discard();
            battleFace.discard();
            wildScarf.discard();
            cow.discard();
            helper.succeed();
        });
    }

    @GameTest(template = TEMPLATE, batch = "ohyeah_voice_chain", timeoutTicks = 120)
    public static void battleFaceRetaliationEndsAfterOnePounce(GameTestHelper helper) {
        TiansuluoBattleFaceEntity battleFace = helper.spawn(
                ModEntityTypes.TIANSULUO_BATTLE_FACE.get(),
                new BlockPos(2, 1, 2)
        );
        var target = helper.spawn(EntityType.COW, new BlockPos(5, 1, 2));

        helper.runAtTickTime(1, () -> battleFace.hurt(battleFace.damageSources().mobAttack(target), 20.0F));
        helper.runAtTickTime(100, () -> {
            helper.assertTrue(battleFace.getTarget() == null, "Battle Face should clear its target after one pounce");
            helper.assertValueEqual(
                    battleFace.state().getRetaliationTicksRemaining(),
                    0,
                    "Battle Face must not keep a hidden retaliation memory after the pounce"
            );
            helper.succeed();
        });
    }

    @GameTest(template = TEMPLATE, batch = "ohyeah_voice_chain", timeoutTicks = 40)
    public static void battleFaceGuaranteesRetaliationAfterRepeatedHits(GameTestHelper helper) {
        TiansuluoBattleFaceEntity battleFace = helper.spawn(
                ModEntityTypes.TIANSULUO_BATTLE_FACE.get(),
                new BlockPos(2, 1, 2)
        );
        var attacker = helper.spawn(EntityType.COW, new BlockPos(4, 1, 2));
        long gameTime = helper.getLevel().getGameTime();
        for (int hit = 0; hit < RetaliationAnger.GUARANTEE_HITS - 1; hit++) {
            battleFace.state().retaliationAnger().recordHit(1.0F, battleFace.getMaxHealth(), gameTime);
        }

        helper.runAtTickTime(1, () -> {
            helper.assertTrue(
                    battleFace.hurt(battleFace.damageSources().mobAttack(attacker), 1.0F),
                    "The Battle Face should accept the guaranteed trigger hit"
            );
            helper.assertTrue(battleFace.getTarget() == attacker, "The guaranteed trigger should select the hitter");
            helper.assertTrue(
                    battleFace.state().isRetaliationDeclareStarted(),
                    "The anger guarantee should start the declaration immediately"
            );
            helper.assertTrue(
                    battleFace.state().getRetaliationDeclareTicksRemaining() > 0,
                    "The guaranteed trigger should reserve the declaration window"
            );
            helper.assertValueEqual(
                    battleFace.state().retaliationAnger().anger(),
                    0,
                    "Triggering retaliation should reset anger"
            );
            helper.succeed();
        });
    }
}
