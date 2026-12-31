package com.ohyeah.ohyeahmod.entity.tensora;

import com.ohyeah.ohyeahmod.OhYeah;
import com.ohyeah.ohyeahmod.registry.ModDataComponents;
import com.ohyeah.ohyeahmod.registry.ModEntityTypes;
import com.ohyeah.ohyeahmod.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.List;

/** 独立天素罗生命周期 GameTest。 */
@GameTestHolder(OhYeah.MODID)
@PrefixGameTestTemplate(false)
public final class TensoraLifecycleGameTests {
    private static final String TEMPLATE = "empty";

    private TensoraLifecycleGameTests() {
    }

    @GameTest(template = TEMPLATE, batch = "tensora_hatch", timeoutTicks = 40)
    public static void luanluanHatchesIntoEgg(GameTestHelper helper) {
        TensoraEntity tensora = helper.spawn(ModEntityTypes.TENSORA.get(), new BlockPos(2, 1, 2));
        tensora.setForm(TensoraForm.LUANLUAN);
        tensora.setHatchTimerTicks(5);
        helper.assertValueEqual(tensora.getForm(), TensoraForm.LUANLUAN, "initial luanluan stage");
        helper.assertTrue(!tensora.isBaby(), "luanluan is not a vanilla baby");
        helper.runAtTickTime(12, () -> {
            helper.assertValueEqual(tensora.getForm(), TensoraForm.EGG, "hatched egg stage");
            helper.assertTrue(tensora.isBaby(), "hatched egg is a baby");
            helper.assertTrue(tensora.getBbHeight() == 0.7F, "egg collision box updated: " + tensora.getBbHeight());
            helper.succeed();
        });
    }

    @GameTest(template = TEMPLATE, batch = "tensora_grow", timeoutTicks = 20)
    public static void eggGrowsIntoTensora(GameTestHelper helper) {
        TensoraEntity tensora = helper.spawn(ModEntityTypes.TENSORA.get(), new BlockPos(2, 1, 2));
        tensora.setForm(TensoraForm.EGG);
        helper.assertTrue(tensora.isBaby(), "egg starts as baby");
        helper.assertTrue(tensora.getMaxHealth() == 12.0F, "egg max health");
        tensora.ageUp(2000, true);
        helper.assertValueEqual(tensora.getForm(), TensoraForm.TENSORA, "grown stage");
        helper.assertTrue(!tensora.isBaby(), "adult not baby");
        helper.assertTrue(tensora.getMaxHealth() == 24.0F, "adult max health");
        helper.succeed();
    }

    @SuppressWarnings("removal")
    @GameTest(template = TEMPLATE, batch = "tensora_tame", timeoutTicks = 40)
    public static void tamingAndSingleCompanion(GameTestHelper helper) {
        ServerPlayer owner = helper.makeMockServerPlayerInLevel();
        moveOwnerNear(helper, owner, 3, 1, 3);
        TensoraEntity first = helper.spawn(ModEntityTypes.TENSORA.get(), new BlockPos(2, 1, 2));
        TensoraEntity second = helper.spawn(ModEntityTypes.TENSORA.get(), new BlockPos(4, 1, 2));
        first.setForm(TensoraForm.TENSORA);
        second.setForm(TensoraForm.TENSORA);
        tameByFeeding(helper, owner, first);
        tameByFeeding(helper, owner, second);
        helper.assertTrue(first.isTame() && second.isTame(), "both should be tamed");
        helper.assertTrue(second.isOwnedBy(owner), "second owned by player");
        helper.assertTrue(first.isOrderedToSit(), "first companion should sit when second becomes active");
        helper.assertFalse(second.isOrderedToSit(), "second should stay active");

        owner.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        owner.setShiftKeyDown(true);
        second.mobInteract(owner, InteractionHand.MAIN_HAND);
        helper.assertTrue(second.isOrderedToSit(), "shift empty hand toggles sit on");
        second.mobInteract(owner, InteractionHand.MAIN_HAND);
        helper.assertFalse(second.isOrderedToSit(), "shift empty hand toggles sit off");
        owner.setShiftKeyDown(false);
        helper.assertTrue(first.isOrderedToSit(), "other companion stays sitting");
        helper.succeed();
    }

    @SuppressWarnings("removal")
    @GameTest(template = TEMPLATE, batch = "tensora_breed", timeoutTicks = 220)
    public static void breedingLaysLuanluan(GameTestHelper helper) {
        for (int x = 1; x <= 4; x++) {
            helper.setBlock(new BlockPos(x, 0, 1), Blocks.GRASS_BLOCK);
            helper.setBlock(new BlockPos(x, 0, 2), Blocks.GRASS_BLOCK);
            helper.setBlock(new BlockPos(x, 0, 3), Blocks.GRASS_BLOCK);
        }
        ServerPlayer owner = helper.makeMockServerPlayerInLevel();
        moveOwnerNear(helper, owner, 2, 1, 2);
        owner.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        TensoraEntity first = helper.spawn(ModEntityTypes.TENSORA.get(), new BlockPos(2, 1, 2));
        TensoraEntity second = helper.spawn(ModEntityTypes.TENSORA.get(), new BlockPos(3, 1, 2));
        for (TensoraEntity tensora : new TensoraEntity[]{first, second}) {
            tensora.setForm(TensoraForm.TENSORA);
            tensora.tame(owner);
            tensora.setInLove(owner);
        }
        TensoraEntity[] childHolder = new TensoraEntity[1];
        helper.runAtTickTime(140, () -> {
            AABB area = new AABB(helper.absolutePos(new BlockPos(0, 0, 0))).inflate(16.0D);
            List<TensoraEntity> all = helper.getLevel().getEntitiesOfClass(TensoraEntity.class, area, entity -> true);
            TensoraEntity child = all.stream()
                    .filter(entity -> entity.getForm() == TensoraForm.LUANLUAN)
                    .findFirst()
                    .orElse(null);
            helper.assertTrue(child != null, "breeding should create a luanluan child");
            helper.assertTrue(child.isTame() && owner.getUUID().equals(child.getOwnerUUID()), "child inherits owner");
            child.setHatchTimerTicks(2);
            childHolder[0] = child;
        });
        helper.runAtTickTime(160, () -> {
            TensoraEntity child = childHolder[0];
            helper.assertTrue(child != null, "child was captured");
            helper.assertValueEqual(child.getForm(), TensoraForm.EGG, "child hatches to egg");
            helper.assertTrue(child.isBaby(), "child egg is baby");
            child.ageUp(2000, true);
            helper.assertValueEqual(child.getForm(), TensoraForm.TENSORA, "child grows to tensora");
            helper.assertTrue(child.getMaxHealth() == 24.0F, "child adult health");
            helper.succeed();
        });
    }

    @GameTest(template = TEMPLATE, batch = "tensora_spawn", timeoutTicks = 20)
    public static void spawnFinalizationProducesValidStages(GameTestHelper helper) {
        var level = helper.getLevel();
        BlockPos spawnPos = helper.absolutePos(new BlockPos(2, 1, 2));
        var difficulty = level.getCurrentDifficultyAt(spawnPos);
        for (int i = 0; i < 30; i++) {
            TensoraEntity entity = ModEntityTypes.TENSORA.get().create(level);
            helper.assertTrue(entity != null, "tensora entity can be created");
            entity.moveTo(spawnPos.getX() + 0.5D, spawnPos.getY(), spawnPos.getZ() + 0.5D, 0.0F, 0.0F);
            entity.finalizeSpawn(level, difficulty, MobSpawnType.NATURAL, null);
            TensoraForm form = entity.getForm();
            helper.assertTrue(form == TensoraForm.TENSORA || form == TensoraForm.KING,
                    "natural spawn stage should be tensora or king, got " + form);
            if (form == TensoraForm.KING) {
                helper.assertTrue(entity.getMaxHealth() == 80.0F || entity.getMaxHealth() == 120.0F,
                        "king max health");
            } else {
                helper.assertTrue(entity.getMaxHealth() == 24.0F, "tensora max health");
            }
            entity.discard();
        }
        TensoraEntity spawnEggEntity = ModEntityTypes.TENSORA.get().create(level);
        helper.assertTrue(spawnEggEntity != null, "spawn egg entity created");
        spawnEggEntity.moveTo(spawnPos.getX() + 0.5D, spawnPos.getY(), spawnPos.getZ() + 0.5D, 0.0F, 0.0F);
        spawnEggEntity.finalizeSpawn(level, difficulty, MobSpawnType.SPAWN_EGG, null);
        helper.assertValueEqual(spawnEggEntity.getForm(), TensoraForm.TENSORA, "spawn egg adult tensora");
        helper.assertTrue(spawnEggEntity.getAge() == 0, "spawn egg adult age");
        spawnEggEntity.discard();
        helper.succeed();
    }

    @SuppressWarnings("removal")
    @GameTest(template = TEMPLATE, batch = "tensora_king", timeoutTicks = 160)
    public static void kingBattleFaceAndRegeneration(GameTestHelper helper) {
        TensoraEntity king = helper.spawn(ModEntityTypes.TENSORA.get(), new BlockPos(3, 1, 3));
        king.setNoGravity(true);
        king.setNoAi(true);
        CompoundTag tag = new CompoundTag();
        tag.putString(TensoraNbt.FORM, "king");
        tag.putInt(TensoraNbt.KING_VARIANT, 1);
        king.readAdditionalSaveData(tag);
        helper.assertValueEqual(king.getForm(), TensoraForm.KING, "king stage");
        helper.assertTrue(king.isBattleFace(), "battle face variant");
        helper.assertTrue(king.getMaxHealth() == 120.0F, "battle face max health: " + king.getMaxHealth());
        helper.assertTrue(king.getCustomName() != null, "battle face has custom name");

        ServerPlayer owner = helper.makeMockServerPlayerInLevel();
        owner.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.WHEAT));
        helper.assertTrue(
                king.mobInteract(owner, InteractionHand.MAIN_HAND) == InteractionResult.PASS,
                "king should not be tameable or feedable"
        );

        helper.assertTrue(king.hurt(king.damageSources().generic(), 40.0F), "king should take damage");
        float damagedHealth = king.getHealth();
        helper.assertTrue(damagedHealth < king.getMaxHealth(), "king lost health");
        helper.runAtTickTime(140, () -> {
            helper.assertTrue(king.getHealth() > damagedHealth, "wild king regenerates when left alone: health=" + king.getHealth() + " damaged=" + damagedHealth + " max=" + king.getMaxHealth() + " tick=" + king.tickCount);
            helper.succeed();
        });
    }

    @SuppressWarnings("removal")
    @GameTest(template = TEMPLATE, batch = "tensora_accessories", timeoutTicks = 20)
    public static void accessoriesShearFootBallAndDeathDrops(GameTestHelper helper) {
        for (int x = 1; x <= 4; x++) {
            for (int z = 1; z <= 4; z++) {
                helper.setBlock(new BlockPos(x, 0, z), Blocks.GRASS_BLOCK);
            }
        }
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        moveOwnerNear(helper, player, 1, 1, 1);
        TensoraEntity adult = helper.spawn(ModEntityTypes.TENSORA.get(), new BlockPos(2, 1, 2));
        adult.setForm(TensoraForm.TENSORA);
        ItemStack ears = new ItemStack(ModItems.TENSORA_CAT_EARS.get());
        ears.getItem().interactLivingEntity(ears, player, adult, InteractionHand.MAIN_HAND);
        helper.assertTrue(adult.hasCatEars(), "cat ears applied by item");
        ItemStack shears = new ItemStack(Items.SHEARS);
        helper.assertTrue(
                adult.isShearable(player, shears, helper.getLevel(), adult.blockPosition()),
                "cat ears are shearable"
        );
        List<ItemStack> sheared = adult.onSheared(player, shears, helper.getLevel(), adult.blockPosition());
        helper.assertFalse(adult.hasCatEars(), "shears remove cat ears");
        helper.assertTrue(
                !sheared.isEmpty() && sheared.get(0).is(ModItems.TENSORA_CAT_EARS.get()),
                "shear returns cat ears item"
        );
        ItemStack scarf = new ItemStack(ModItems.TENSORA_SCARF.get());
        scarf.getItem().interactLivingEntity(scarf, player, adult, InteractionHand.MAIN_HAND);
        helper.assertTrue(adult.hasScarf(), "scarf applied by item");
        adult.dropFootBall();
        AABB area = new AABB(helper.absolutePos(new BlockPos(0, 0, 0))).inflate(16.0D);
        helper.assertTrue(
                !helper.getLevel().getEntitiesOfClass(
                        ItemEntity.class,
                        area,
                        entity -> entity.getItem().is(ModItems.TENSORA_FOOT_BALL.get())
                ).isEmpty(),
                "foot ball item drops"
        );
        ItemStack footBall = new ItemStack(ModItems.TENSORA_FOOT_BALL.get());
        footBall.getItem().interactLivingEntity(footBall, player, adult, InteractionHand.MAIN_HAND);
        helper.assertFalse(
                adult.isLeftFootHidden() && adult.isRightFootHidden(),
                "foot ball item restores a hidden foot ball"
        );
        adult.hurt(helper.getLevel().damageSources().playerAttack(player), 100.0F);
        helper.assertTrue(
                !helper.getLevel().getEntitiesOfClass(
                        ItemEntity.class,
                        area,
                        entity -> entity.getItem().is(ModItems.TENSORA_SCARF.get())
                ).isEmpty(),
                "scarf drops on death"
        );
        helper.succeed();
    }

    @SuppressWarnings("removal")
    @GameTest(template = TEMPLATE, batch = "tensora_riding", timeoutTicks = 20)
    public static void tamedAdultCanBeRiddenAndShiftSits(GameTestHelper helper) {
        for (int x = 1; x <= 4; x++) {
            for (int z = 1; z <= 4; z++) {
                helper.setBlock(new BlockPos(x, 0, z), Blocks.GRASS_BLOCK);
            }
        }
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        moveOwnerNear(helper, player, 1, 1, 1);
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        TensoraEntity adult = helper.spawn(ModEntityTypes.TENSORA.get(), new BlockPos(2, 1, 2));
        adult.setForm(TensoraForm.TENSORA);
        adult.tame(player);
        helper.assertTrue(player.startRiding(adult), "owner can ride tamed adult tensora");
        helper.assertTrue(adult.getControllingPassenger() == player, "rider controls tensora");
        player.stopRiding();
        player.setShiftKeyDown(true);
        adult.mobInteract(player, InteractionHand.MAIN_HAND);
        helper.assertTrue(adult.isOrderedToSit(), "shift empty hand toggles sit");
        player.setShiftKeyDown(false);
        helper.succeed();
    }

    @SuppressWarnings("removal")
    @GameTest(template = TEMPLATE, batch = "tensora_food", timeoutTicks = 20)
    public static void favoriteFoodTamesHealsAndGrows(GameTestHelper helper) {
        for (int x = 1; x <= 4; x++) {
            for (int z = 1; z <= 4; z++) {
                helper.setBlock(new BlockPos(x, 0, z), Blocks.GRASS_BLOCK);
            }
        }
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        moveOwnerNear(helper, player, 2, 1, 2);
        TensoraEntity wild = helper.spawn(ModEntityTypes.TENSORA.get(), new BlockPos(2, 1, 2));
        wild.setForm(TensoraForm.TENSORA);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.WHEAT));
        helper.assertTrue(
                wild.mobInteract(player, InteractionHand.MAIN_HAND) == InteractionResult.PASS,
                "liked food cannot tame wild adult"
        );
        helper.assertFalse(wild.isTame(), "wild adult stays untamed after liked food");
        for (int attempt = 0; attempt < 80 && !wild.isTame(); attempt++) {
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.CHIPS.get()));
            wild.mobInteract(player, InteractionHand.MAIN_HAND);
        }
        helper.assertTrue(wild.isTame(), "favorite food should tame adult");
        wild.setHealth(5.0F);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.XIAMI_HUHU.get()));
        wild.mobInteract(player, InteractionHand.MAIN_HAND);
        helper.assertTrue(wild.getHealth() > 5.0F, "favorite food heals adult");

        TensoraEntity egg = helper.spawn(ModEntityTypes.TENSORA.get(), new BlockPos(3, 1, 3));
        egg.setForm(TensoraForm.EGG);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.WHEAT));
        egg.mobInteract(player, InteractionHand.MAIN_HAND);
        helper.assertTrue(
                egg.getAge() > AgeableMob.BABY_START_AGE,
                "liked food should advance egg growth"
        );
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.CHIPS.get()));
        egg.mobInteract(player, InteractionHand.MAIN_HAND);
        helper.assertValueEqual(egg.getForm(), TensoraForm.TENSORA, "favorite food instantly grows egg");
        helper.succeed();
    }

    @SuppressWarnings("removal")
    @GameTest(template = TEMPLATE, batch = "tensora_combat", timeoutTicks = 20)
    public static void luanluanShotOnlyAdultAndKing(GameTestHelper helper) {
        for (int x = 1; x <= 4; x++) {
            for (int z = 1; z <= 4; z++) {
                helper.setBlock(new BlockPos(x, 0, z), Blocks.GRASS_BLOCK);
            }
        }
        ServerPlayer target = helper.makeMockServerPlayerInLevel();
        moveOwnerNear(helper, target, 1, 1, 1);
        AABB area = new AABB(helper.absolutePos(new BlockPos(0, 0, 0))).inflate(20.0D);
        TensoraEntity egg = helper.spawn(ModEntityTypes.TENSORA.get(), new BlockPos(3, 1, 2));
        egg.setForm(TensoraForm.EGG);
        egg.fireLuanluanShot(helper.getLevel(), target);
        helper.assertValueEqual(
                helper.getLevel().getEntitiesOfClass(TensoraProjectileEntity.class, area, entity -> true).size(),
                0,
                "egg cannot fire luanluan"
        );
        egg.discard();
        TensoraEntity adult = helper.spawn(ModEntityTypes.TENSORA.get(), new BlockPos(3, 1, 2));
        adult.setForm(TensoraForm.TENSORA);
        adult.fireLuanluanShot(helper.getLevel(), target);
        helper.assertValueEqual(
                helper.getLevel().getEntitiesOfClass(TensoraProjectileEntity.class, area, entity -> true).size(),
                1,
                "adult fires luanluan projectile"
        );
        helper.getLevel().getEntitiesOfClass(TensoraProjectileEntity.class, area, entity -> true)
                .forEach(net.minecraft.world.entity.Entity::discard);
        TensoraEntity king = helper.spawn(ModEntityTypes.TENSORA.get(), new BlockPos(3, 1, 2));
        king.setForm(TensoraForm.KING);
        king.fireLuanluanShot(helper.getLevel(), target);
        helper.assertValueEqual(
                helper.getLevel().getEntitiesOfClass(TensoraProjectileEntity.class, area, entity -> true).size(),
                1,
                "king fires luanluan projectile"
        );
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, batch = "tensora_object_attack", timeoutTicks = 20)
    public static void carriedObjectPickupAndBonusAttack(GameTestHelper helper) {
        for (int x = 1; x <= 4; x++) {
            for (int z = 1; z <= 4; z++) {
                helper.setBlock(new BlockPos(x, 0, z), Blocks.GRASS_BLOCK);
            }
        }
        TensoraEntity adult = helper.spawn(ModEntityTypes.TENSORA.get(), new BlockPos(2, 1, 2));
        adult.setForm(TensoraForm.TENSORA);
        BlockPos itemPos = helper.absolutePos(new BlockPos(2, 1, 3));
        ItemEntity item = new ItemEntity(
                helper.getLevel(),
                itemPos.getX() + 0.5D,
                itemPos.getY() + 0.2D,
                itemPos.getZ() + 0.5D,
                new ItemStack(Blocks.STONE, 2)
        );
        helper.getLevel().addFreshEntity(item);
        adult.tryPickUpNearbyItem();
        helper.assertTrue(adult.getCarriedItem().is(Blocks.STONE.asItem()), "adult picks up nearby object");
        helper.assertValueEqual(adult.getCarriedItem().getCount(), 1, "one carried object");
        TensoraEntity victim = helper.spawn(ModEntityTypes.TENSORA.get(), new BlockPos(3, 1, 2));
        victim.setForm(TensoraForm.TENSORA);
        victim.setNoAi(true);
        float before = victim.getHealth();
        helper.assertTrue(adult.doHurtTarget(victim), "carried object melee hit lands");
        helper.assertTrue(before - victim.getHealth() >= 5.0F, "carried object adds damage");
        helper.assertTrue(adult.getCarriedItem().is(Blocks.STONE.asItem()), "carried object kept after melee hit");
        helper.assertValueEqual(adult.getCarriedItem().getCount(), 1, "carried object count unchanged");

        adult.setCarriedItem(new ItemStack(Items.IRON_SWORD));
        victim.setHealth(victim.getMaxHealth());
        victim.invulnerableTime = 0;
        helper.assertTrue(adult.doHurtTarget(victim), "sword melee hit lands");
        helper.assertValueEqual(adult.getOneShotAnimation(), "sword_pair", "sword uses sword_pair animation");

        adult.setCarriedItem(new ItemStack(Items.IRON_AXE));
        victim.setHealth(victim.getMaxHealth());
        victim.invulnerableTime = 0;
        helper.assertTrue(adult.doHurtTarget(victim), "axe melee hit lands");
        helper.assertValueEqual(adult.getOneShotAnimation(), "axe_slam", "axe uses axe_slam animation");

        adult.setCarriedItem(ItemStack.EMPTY);
        victim.setHealth(victim.getMaxHealth());
        victim.invulnerableTime = 0;
        helper.assertTrue(adult.doHurtTarget(victim), "unarmed melee hit lands");
        helper.assertValueEqual(adult.getOneShotAnimation(), "swipe", "unarmed melee uses swipe animation");
        helper.succeed();
    }

    @SuppressWarnings("removal")
    @GameTest(template = TEMPLATE, batch = "tensora_bed_wake", timeoutTicks = 20)
    public static void bedWakeSpawnsTensoraFamilyOnce(GameTestHelper helper) {
        for (int x = 0; x <= 6; x++) {
            for (int z = 0; z <= 6; z++) {
                helper.setBlock(new BlockPos(x, 0, z), Blocks.GRASS_BLOCK);
                helper.setBlock(new BlockPos(x, 1, z), Blocks.AIR);
            }
        }
        BlockPos relativeBedPos = new BlockPos(3, 1, 3);
        helper.setBlock(relativeBedPos, Blocks.RED_BED);
        BlockPos bedPos = helper.absolutePos(relativeBedPos);
        AABB area = new AABB(helper.absolutePos(new BlockPos(0, 0, 0))).inflate(20.0D);
        helper.getLevel().getEntitiesOfClass(TensoraEntity.class, area, entity -> true).forEach(net.minecraft.world.entity.Entity::discard);
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        TensoraBedWakeSpawner.trySpawnAfterWake(player, bedPos);
        List<TensoraEntity> spawned = helper.getLevel().getEntitiesOfClass(TensoraEntity.class, area, entity -> true);
        helper.assertValueEqual(spawned.size(), 2, "bed wake should spawn scarf adult and little one");
        TensoraEntity adult = spawned.stream().filter(entity -> entity.getForm() == TensoraForm.TENSORA).findFirst().orElse(null);
        TensoraEntity egg = spawned.stream().filter(entity -> entity.getForm() == TensoraForm.EGG).findFirst().orElse(null);
        helper.assertTrue(adult != null, "adult present");
        helper.assertTrue(egg != null, "little one present");
        helper.assertTrue(adult.hasScarf(), "adult wake guest wears scarf form");
        helper.assertFalse(egg.hasScarf(), "egg wake guest has no scarf");
        helper.assertFalse(spawned.stream().anyMatch(entity -> entity.getForm() == TensoraForm.KING), "no king in wake pair");
        for (TensoraEntity entity : spawned) {
            helper.assertFalse(entity.hasNoFeet(), "wake family keeps feet");
            helper.assertFalse(entity.isLeftFootHidden(), "left foot intact");
            helper.assertFalse(entity.isRightFootHidden(), "right foot intact");
        }
        TensoraBedWakeSpawner.trySpawnAfterWake(player, bedPos);
        helper.assertValueEqual(
                helper.getLevel().getEntitiesOfClass(TensoraEntity.class, area, entity -> true).size(),
                2,
                "nearby tensora blocks repeated wake spawn"
        );
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, batch = "tensora_herd", timeoutTicks = 20)
    public static void herdSpawnHasAllStagesAndIntactFeet(GameTestHelper helper) {
        for (int x = 0; x <= 6; x++) {
            for (int z = 0; z <= 6; z++) {
                helper.setBlock(new BlockPos(x, 0, z), Blocks.GRASS_BLOCK);
            }
        }
        TensoraEntity seed = helper.spawn(ModEntityTypes.TENSORA.get(), new BlockPos(3, 1, 3));
        seed.setForm(TensoraForm.TENSORA);
        seed.spawnHerdMembers(helper.getLevel());
        AABB area = new AABB(helper.absolutePos(new BlockPos(0, 0, 0))).inflate(16.0D);
        List<TensoraEntity> all = helper.getLevel().getEntitiesOfClass(TensoraEntity.class, area, entity -> true);
        helper.assertTrue(all.stream().anyMatch(entity -> entity.getForm() == TensoraForm.LUANLUAN), "herd should include luanluan");
        helper.assertTrue(all.stream().anyMatch(entity -> entity.getForm() == TensoraForm.EGG), "herd should include egg");
        helper.assertTrue(all.stream().anyMatch(entity -> entity.getForm() == TensoraForm.TENSORA), "herd should include tensora");
        helper.assertTrue(all.stream().anyMatch(TensoraEntity::isSitting), "herd should include sitting pose");
        for (TensoraEntity entity : all) {
            helper.assertFalse(entity.hasNoFeet(), "herd members spawn with feet");
            helper.assertFalse(entity.isLeftFootHidden(), "left foot intact on spawn");
            helper.assertFalse(entity.isRightFootHidden(), "right foot intact on spawn");
        }
        TensoraEntity adult = all.stream()
                .filter(entity -> entity.getForm() == TensoraForm.TENSORA)
                .findFirst()
                .orElseThrow();
        helper.assertTrue(adult.dropFootBall(), "hurt should drop a foot ball");
        helper.assertTrue(adult.isLeftFootHidden() || adult.isRightFootHidden(), "one foot ball hidden");
        helper.assertTrue(adult.dropFootBall(), "second drop removes remaining foot ball");
        helper.assertTrue(adult.isLeftFootHidden() && adult.isRightFootHidden(), "both foot balls hidden");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, batch = "tensora_wild_spawn", timeoutTicks = 40)
    public static void wildSpawnSeedExpandsIntoHerd(GameTestHelper helper) {
        for (int x = 0; x <= 6; x++) {
            for (int z = 0; z <= 6; z++) {
                helper.setBlock(new BlockPos(x, 0, z), Blocks.GRASS_BLOCK);
                helper.setBlock(new BlockPos(x, 1, z), Blocks.AIR);
                helper.setBlock(new BlockPos(x, 2, z), Blocks.AIR);
            }
        }
        AABB area = new AABB(helper.absolutePos(new BlockPos(0, 0, 0))).inflate(20.0D);
        helper.getLevel().getEntitiesOfClass(TensoraEntity.class, area, entity -> true)
                .forEach(net.minecraft.world.entity.Entity::discard);
        BlockPos spawnPos = helper.absolutePos(new BlockPos(3, 1, 3));
        helper.assertTrue(TensoraWildSpawner.spawnHerdAt(helper.getLevel(), spawnPos),
                "wild spawner places a natural herd seed");
        helper.runAtTickTime(8, () -> {
            List<TensoraEntity> all = helper.getLevel().getEntitiesOfClass(
                    TensoraEntity.class, area, entity -> true);
            helper.assertTrue(all.size() >= 3, "seed expands into a herd: " + all.size());
            helper.assertTrue(all.stream().anyMatch(entity -> entity.getForm() == TensoraForm.LUANLUAN),
                    "wild herd includes luanluan");
            helper.assertTrue(all.stream().anyMatch(entity -> entity.getForm() == TensoraForm.EGG),
                    "wild herd includes egg");
            helper.assertTrue(all.stream().anyMatch(entity -> entity.getForm() == TensoraForm.TENSORA
                            || entity.getForm() == TensoraForm.KING),
                    "wild herd includes adult/king");
            for (TensoraEntity entity : all) {
                helper.assertFalse(entity.hasNoFeet(), "wild herd spawns with intact feet");
            }
            helper.succeed();
        });
    }

    @SuppressWarnings("removal")
    @GameTest(template = TEMPLATE, batch = "tensora_luanluan_pickup", timeoutTicks = 20)
    public static void luanluanCanBePickedUpAndReleased(GameTestHelper helper) {
        for (int x = 1; x <= 4; x++) {
            for (int z = 1; z <= 4; z++) {
                helper.setBlock(new BlockPos(x, 0, z), Blocks.GRASS_BLOCK);
            }
        }
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        moveOwnerNear(helper, player, 2, 1, 2);
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        TensoraEntity luanluan = helper.spawn(ModEntityTypes.TENSORA.get(), new BlockPos(2, 1, 2));
        luanluan.setForm(TensoraForm.LUANLUAN);
        luanluan.setHatchTimerTicks(1234);
        helper.assertTrue(
                luanluan.mobInteract(player, InteractionHand.MAIN_HAND) == InteractionResult.CONSUME,
                "empty hand should pick up luanluan"
        );
        helper.assertTrue(luanluan.isRemoved(), "luanluan entity removed after pickup");
        ItemStack captured = ItemStack.EMPTY;
        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            ItemStack stack = player.getInventory().getItem(slot);
            if (stack.is(ModItems.TENSORA_LUANLUAN.get())) {
                captured = stack;
                break;
            }
        }
        helper.assertFalse(captured.isEmpty(), "luanluan item stored in player inventory");
        CompoundTag storedData = captured.get(ModDataComponents.LUANLUAN_ENTITY.get());
        helper.assertTrue(storedData != null && storedData.getInt(TensoraNbt.HATCH_TIMER) == 1234, "hatch timer stored in item");
        var result = captured.getItem().use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        helper.assertTrue(result.getResult() == InteractionResult.SUCCESS, "luanluan item releases entity");
        AABB area = new AABB(helper.absolutePos(new BlockPos(0, 0, 0))).inflate(16.0D);
        TensoraEntity released = helper.getLevel().getEntitiesOfClass(
                TensoraEntity.class,
                area,
                entity -> entity.getForm() == TensoraForm.LUANLUAN
        ).stream()
                .min(java.util.Comparator.comparingDouble(entity -> entity.distanceToSqr(player)))
                .orElse(null);
        helper.assertTrue(released != null, "released luanluan exists in level");
        helper.assertTrue(released.distanceToSqr(player) < 16.0D, "released luanluan spawned near player");
        helper.assertValueEqual(released.getHatchTimerTicks(), 1234, "released luanluan keeps hatch timer");
        helper.succeed();
    }

    private static void moveOwnerNear(GameTestHelper helper, ServerPlayer owner, int x, int y, int z) {
        BlockPos center = helper.absolutePos(new BlockPos(x, y, z));
        owner.moveTo(center.getX() + 0.5D, center.getY(), center.getZ() + 0.5D, 0.0F, 0.0F);
    }

    private static void tameByFeeding(GameTestHelper helper, ServerPlayer owner, TensoraEntity tensora) {
        for (int attempt = 0; attempt < 80 && !tensora.isTame(); attempt++) {
            owner.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.CHIPS.get()));
            tensora.mobInteract(owner, InteractionHand.MAIN_HAND);
        }
        helper.assertTrue(tensora.isTame(), "tensora should be tamed by feeding");
        owner.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
    }
}
