package com.ohyeah.ohyeahmod.entity.tensora;

import com.ohyeah.ohyeahmod.advancement.ModAdvancementIds;
import com.ohyeah.ohyeahmod.advancement.ModAdvancementTracker;
import com.ohyeah.ohyeahmod.TensoraClientHooks;
import com.ohyeah.ohyeahmod.registry.ModDataComponents;
import com.ohyeah.ohyeahmod.registry.ModEntityTypes;
import com.ohyeah.ohyeahmod.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.tags.ItemTags;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PlayerRideableJumping;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtTargetGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.nbt.Tag;
import net.neoforged.neoforge.common.IShearable;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.ClipContext;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * 独立天素罗物种实体。
 *
 * <p>生命周期：栾栾（活卵）→ 欧耶蛋（幼体）→ 天素罗（可驯服、可繁殖）；肥肥天素罗大王为野生首领，
 * 其中的具名个体「战斗脸」是野生 Boss 变体。</p>
 */
public class TensoraEntity extends TamableAnimal implements IShearable, PlayerRideableJumping {
    public static final EntityDataAccessor<Integer> FORM =
            SynchedEntityData.defineId(TensoraEntity.class, EntityDataSerializers.INT);
    public static final EntityDataAccessor<String> ANIMATION =
            SynchedEntityData.defineId(TensoraEntity.class, EntityDataSerializers.STRING);
    public static final EntityDataAccessor<String> EXPRESSION =
            SynchedEntityData.defineId(TensoraEntity.class, EntityDataSerializers.STRING);
    public static final EntityDataAccessor<Boolean> CAT_EARS =
            SynchedEntityData.defineId(TensoraEntity.class, EntityDataSerializers.BOOLEAN);
    public static final EntityDataAccessor<Boolean> SCARF =
            SynchedEntityData.defineId(TensoraEntity.class, EntityDataSerializers.BOOLEAN);
    public static final EntityDataAccessor<Boolean> NO_FEET =
            SynchedEntityData.defineId(TensoraEntity.class, EntityDataSerializers.BOOLEAN);
    public static final EntityDataAccessor<Boolean> NO_LEFT_FOOT =
            SynchedEntityData.defineId(TensoraEntity.class, EntityDataSerializers.BOOLEAN);
    public static final EntityDataAccessor<Boolean> NO_RIGHT_FOOT =
            SynchedEntityData.defineId(TensoraEntity.class, EntityDataSerializers.BOOLEAN);
    public static final EntityDataAccessor<String> ONE_SHOT_ANIMATION =
            SynchedEntityData.defineId(TensoraEntity.class, EntityDataSerializers.STRING);
    public static final EntityDataAccessor<Integer> ONE_SHOT_START =
            SynchedEntityData.defineId(TensoraEntity.class, EntityDataSerializers.INT);
    public static final EntityDataAccessor<Integer> KING_VARIANT =
            SynchedEntityData.defineId(TensoraEntity.class, EntityDataSerializers.INT);
    public static final EntityDataAccessor<ItemStack> CARRIED_ITEM =
            SynchedEntityData.defineId(TensoraEntity.class, EntityDataSerializers.ITEM_STACK);
    public static final EntityDataAccessor<Float> ROLL_ANGLE =
            SynchedEntityData.defineId(TensoraEntity.class, EntityDataSerializers.FLOAT);
    public static final EntityDataAccessor<Integer> LUANLUAN_AMMO =
            SynchedEntityData.defineId(TensoraEntity.class, EntityDataSerializers.INT);
    public static final EntityDataAccessor<Integer> LUANLUAN_AMMO_REGEN =
            SynchedEntityData.defineId(TensoraEntity.class, EntityDataSerializers.INT);
    public static final EntityDataAccessor<Integer> RAM_TICKS =
            SynchedEntityData.defineId(TensoraEntity.class, EntityDataSerializers.INT);
    public static final EntityDataAccessor<Integer> RAM_TARGET_ID =
            SynchedEntityData.defineId(TensoraEntity.class, EntityDataSerializers.INT);
    public static final EntityDataAccessor<Integer> DASH_CHARGES =
            SynchedEntityData.defineId(TensoraEntity.class, EntityDataSerializers.INT);
    public static final EntityDataAccessor<Integer> DASH_RECHARGE =
            SynchedEntityData.defineId(TensoraEntity.class, EntityDataSerializers.INT);
    public static final EntityDataAccessor<Integer> DASH_TICKS =
            SynchedEntityData.defineId(TensoraEntity.class, EntityDataSerializers.INT);
    public static final EntityDataAccessor<Integer> DASH_TARGET_ID =
            SynchedEntityData.defineId(TensoraEntity.class, EntityDataSerializers.INT);
    public static final EntityDataAccessor<Float> DASH_DIR_X =
            SynchedEntityData.defineId(TensoraEntity.class, EntityDataSerializers.FLOAT);
    public static final EntityDataAccessor<Float> DASH_DIR_Z =
            SynchedEntityData.defineId(TensoraEntity.class, EntityDataSerializers.FLOAT);

    private static final int KING_VARIANT_NORMAL = 0;
    private static final int KING_VARIANT_BATTLE_FACE = 1;

    private int hatchTimer;
    private int lastHurtTick = -1000;
    private int lastAggroTargetId = -1;
    private boolean noticedPlayer;
    private boolean herdSpawnPending;
    private boolean wakeGreetingPending;
    private int shotCooldown;
    private int ramCooldown;
    private int objectThrowCooldown;
    private int blockThrowCooldown;
    private int ramTicks;
    private boolean ramHitDone;
    private int dashTicks;
    private boolean dashHitDone;
    private int dashTargetId = -1;
    private double dashDirX;
    private double dashDirZ;
    private int dashCharges = TensoraProfile.DASH_MAX_CHARGES;
    private int dashRechargeTimer;
    private int dashCooldown;
    private boolean dashClientActive;
    private int temptedVoiceCooldown;
    private int carryScanCooldown;
    private int luanluanAmmo = TensoraProfile.LUANLUAN_MAGAZINE_SIZE;
    private int luanluanAmmoRegenTimer;
    private int shotBurstRemaining;
    private int shotBurstTimer;
    private int shotBurstTargetId = -1;
    private float shotBurstDamage;
    @Nullable
    private Vec3 shotBurstAim;

    public TensoraEntity(EntityType<? extends TensoraEntity> entityType, Level level) {
        super(entityType, level);
        this.registerGoals();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, TensoraProfile.HEALTH_TENSORA)
                .add(Attributes.MOVEMENT_SPEED, TensoraProfile.BASE_MOVEMENT_SPEED)
                .add(Attributes.FOLLOW_RANGE, TensoraProfile.BASE_FOLLOW_RANGE)
                .add(Attributes.ATTACK_DAMAGE, TensoraProfile.ATTACK_TENSORA)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.0D);
    }

    public static boolean canSpawn(
            EntityType<? extends Animal> type,
            LevelAccessor level,
            MobSpawnType spawnType,
            BlockPos pos,
            RandomSource random
    ) {
        return Animal.checkAnimalSpawnRules(type, level, spawnType, pos, random);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new SitWhenOrderedToGoal(this));
        this.goalSelector.addGoal(2, new TensoraGoals.AdultMelee(this, 1.2D, true));
        this.goalSelector.addGoal(3, new TensoraGoals.FollowOwner(this, 1.1D, 10.0F, 2.0F));
        this.goalSelector.addGoal(4, new BreedGoal(this, 1.0D));
        this.goalSelector.addGoal(5, new TensoraGoals.Tempt(this, 1.1D));
        this.goalSelector.addGoal(6, new FollowParentGoal(this, 1.15D));
        this.goalSelector.addGoal(7, new TensoraGoals.Panic(this, 1.25D));
        this.goalSelector.addGoal(8, new TensoraGoals.Stroll(this, 1.0D));
        this.goalSelector.addGoal(7, new TensoraGoals.FollowHerd(this));
        this.goalSelector.addGoal(9, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(10, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new TensoraGoals.KingHurtByTarget(this));
        this.targetSelector.addGoal(2, new OwnerHurtByTargetGoal(this));
        this.targetSelector.addGoal(3, new OwnerHurtTargetGoal(this));
        this.targetSelector.addGoal(4, new TensoraGoals.AttackMonsters(this));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(FORM, TensoraForm.TENSORA.ordinal());
        builder.define(ANIMATION, "auto");
        builder.define(EXPRESSION, "auto");
        builder.define(CAT_EARS, false);
        builder.define(SCARF, false);
        builder.define(NO_FEET, false);
        builder.define(NO_LEFT_FOOT, false);
        builder.define(NO_RIGHT_FOOT, false);
        builder.define(CARRIED_ITEM, ItemStack.EMPTY);
        builder.define(ROLL_ANGLE, 0.0F);
        builder.define(ONE_SHOT_ANIMATION, "");
        builder.define(ONE_SHOT_START, -1000);
        builder.define(KING_VARIANT, KING_VARIANT_NORMAL);
        builder.define(LUANLUAN_AMMO, TensoraProfile.LUANLUAN_MAGAZINE_SIZE);
        builder.define(LUANLUAN_AMMO_REGEN, 0);
        builder.define(RAM_TICKS, 0);
        builder.define(RAM_TARGET_ID, -1);
        builder.define(DASH_CHARGES, TensoraProfile.DASH_MAX_CHARGES);
        builder.define(DASH_RECHARGE, 0);
        builder.define(DASH_TICKS, 0);
        builder.define(DASH_TARGET_ID, -1);
        builder.define(DASH_DIR_X, 0.0F);
        builder.define(DASH_DIR_Z, 0.0F);
    }

    public TensoraForm getForm() {
        int index = this.getEntityData().get(FORM);
        return index >= 0 && index < TensoraForm.values().length
                ? TensoraForm.values()[index]
                : TensoraForm.TENSORA;
    }

    public void setForm(TensoraForm form) {
        this.setForm(form, true);
    }

    private void setForm(TensoraForm form, boolean heal) {
        this.getEntityData().set(FORM, form.ordinal());
        if (form != TensoraForm.KING) {
            this.clearKingVariant();
        }
        this.applyStage(form, heal);
        this.refreshDimensions();
    }

    private void applyStage(TensoraForm form, boolean heal) {
        if (form == TensoraForm.LUANLUAN) {
            if (this.getAge() != 0) {
                this.setAge(0);
            }
            if (this.hatchTimer <= 0) {
                this.hatchTimer = TensoraProfile.LUANLUAN_HATCH_TICKS;
            }
            this.setOrderedToSit(false);
            this.setInSittingPose(false);
        } else if (form == TensoraForm.EGG) {
            if (this.getAge() >= 0) {
                this.setAge(AgeableMob.BABY_START_AGE);
            }
            this.setOrderedToSit(false);
            this.setInSittingPose(false);
        } else {
            if (this.getAge() < 0) {
                this.setAge(0);
            } else if (form == TensoraForm.KING && this.getAge() != 0) {
                this.setAge(0);
            }
        }
        this.applyStageAttributes(form, heal);
    }

    private void applyStageAttributes(TensoraForm form, boolean heal) {
        boolean battleFace = this.isBattleFace();
        AttributeInstance maxHealth = this.getAttribute(Attributes.MAX_HEALTH);
        if (maxHealth != null) {
            double max = TensoraProfile.maxHealth(form, battleFace);
            maxHealth.setBaseValue(max);
            if (heal || this.getHealth() > max) {
                this.setHealth((float) max);
            }
        }
        AttributeInstance attack = this.getAttribute(Attributes.ATTACK_DAMAGE);
        if (attack != null) {
            attack.setBaseValue(TensoraProfile.attackDamage(form, battleFace));
        }
        this.refreshFootSpeed();
        AttributeInstance follow = this.getAttribute(Attributes.FOLLOW_RANGE);
        if (follow != null) {
            follow.setBaseValue(form == TensoraForm.KING
                    ? TensoraProfile.KING_FOLLOW_RANGE
                    : TensoraProfile.BASE_FOLLOW_RANGE);
        }
        AttributeInstance knockback = this.getAttribute(Attributes.KNOCKBACK_RESISTANCE);
        if (knockback != null) {
            knockback.setBaseValue(form == TensoraForm.KING ? TensoraProfile.KING_KNOCKBACK_RESISTANCE : 0.0D);
        }
    }

    /** 测试与调试用：设置孵化倒计时 tick。 */
    void setHatchTimerTicks(int ticks) {
        this.hatchTimer = Math.max(1, ticks);
    }

    int getHatchTimerTicks() {
        return this.hatchTimer;
    }

    public int getKingVariant() {
        return this.getEntityData().get(KING_VARIANT);
    }

    public boolean isBattleFace() {
        return this.getKingVariant() == KING_VARIANT_BATTLE_FACE;
    }

    private void applyKingVariant(int variant) {
        this.getEntityData().set(KING_VARIANT, variant);
        if (variant == KING_VARIANT_BATTLE_FACE) {
            this.setCustomName(Component.translatable("entity.ohyeah.tensora.battle_face"));
            this.setCustomNameVisible(true);
        }
    }

    private void clearKingVariant() {
        if (this.getKingVariant() != KING_VARIANT_NORMAL) {
            this.getEntityData().set(KING_VARIANT, KING_VARIANT_NORMAL);
        }
        if (this.getCustomName() != null) {
            this.setCustomName(null);
            this.setCustomNameVisible(false);
        }
    }

    public String getAnimation() {
        return this.getEntityData().get(ANIMATION);
    }

    public void setAnimation(String animation) {
        this.getEntityData().set(ANIMATION, animation == null || animation.isBlank() ? "auto" : animation);
    }

    public String getExpression() {
        String stored = this.getEntityData().get(EXPRESSION);
        if (stored != null && !stored.isBlank() && !"auto".equalsIgnoreCase(stored)) {
            return stored;
        }
        return this.autoExpression();
    }

    private String autoExpression() {
        TensoraForm form = this.getForm();
        if (form == TensoraForm.LUANLUAN) {
            return "default";
        }
        if (form == TensoraForm.KING) {
            return "angry";
        }
        if (form == TensoraForm.EGG) {
            if (this.getHealth() < this.getMaxHealth() * 0.35F) {
                return "cry";
            }
            if (this.hurtTime > 0) {
                return "tears";
            }
            return "default";
        }
        if (this.hurtTime > 0) {
            return "near_cry";
        }
        if (this.isInLove()) {
            return "joy";
        }
        return "smile";
    }

    public void setExpression(String expression) {
        this.getEntityData().set(EXPRESSION, expression == null || expression.isBlank() ? "auto" : expression);
    }

    public boolean hasCatEars() {
        return this.getEntityData().get(CAT_EARS);
    }

    public void setCatEars(boolean enabled) {
        this.getEntityData().set(CAT_EARS, enabled);
    }

    public boolean hasScarf() {
        return this.getEntityData().get(SCARF);
    }

    public void setScarf(boolean enabled) {
        this.getEntityData().set(SCARF, enabled);
    }

    public boolean hasNoFeet() {
        return this.getEntityData().get(NO_FEET);
    }

    public void setNoFeet(boolean enabled) {
        this.getEntityData().set(NO_FEET, enabled);
        this.refreshFootSpeed();
    }

    public boolean isLeftFootHidden() {
        return this.getEntityData().get(NO_LEFT_FOOT);
    }

    public void setLeftFootHidden(boolean hidden) {
        this.getEntityData().set(NO_LEFT_FOOT, hidden);
        this.refreshFootSpeed();
    }

    public boolean isRightFootHidden() {
        return this.getEntityData().get(NO_RIGHT_FOOT);
    }

    public void setRightFootHidden(boolean hidden) {
        this.getEntityData().set(NO_RIGHT_FOOT, hidden);
        this.refreshFootSpeed();
    }

    public int missingFootBalls() {
        if (this.hasNoFeet()) {
            return 2;
        }
        return (this.isLeftFootHidden() ? 1 : 0) + (this.isRightFootHidden() ? 1 : 0);
    }

    private void refreshFootSpeed() {
        AttributeInstance speed = this.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed == null) {
            return;
        }
        double base = this.getForm() == TensoraForm.KING
                ? TensoraProfile.KING_MOVEMENT_SPEED
                : TensoraProfile.BASE_MOVEMENT_SPEED;
        speed.setBaseValue(base * Math.max(0.5D, 1.0D - 0.10D * this.missingFootBalls()));
    }

    public float getRollAngle() {
        return this.getEntityData().get(ROLL_ANGLE);
    }

    public int getLuanluanAmmo() {
        return this.getEntityData().get(LUANLUAN_AMMO);
    }

    public int getLuanluanAmmoRegen() {
        return this.getEntityData().get(LUANLUAN_AMMO_REGEN);
    }

    public int getDashCharges() {
        return this.getEntityData().get(DASH_CHARGES);
    }

    public int getDashRecharge() {
        return this.getEntityData().get(DASH_RECHARGE);
    }

    public int getDashTicks() {
        return this.getEntityData().get(DASH_TICKS);
    }

    private void setRollAngle(float angle) {
        this.getEntityData().set(ROLL_ANGLE, angle);
    }

    public boolean isSitting() {
        return this.isInSittingPose();
    }

    public void setSitting(boolean sitting) {
        this.setOrderedToSit(sitting);
        this.setInSittingPose(sitting);
        if (sitting) {
            this.getNavigation().stop();
        }
    }

    @Override
    public void setInSittingPose(boolean sitting) {
        boolean changed = this.isInSittingPose() != sitting;
        super.setInSittingPose(sitting);
        if (changed && !this.level().isClientSide && this.tickCount > 0) {
            this.playOneShot(sitting ? "sit_down" : "stand_up");
            this.level().broadcastEntityEvent(this, sitting ? TensoraProfile.EVENT_SIT : TensoraProfile.EVENT_STAND_UP);
        }
    }

    public String getOneShotAnimation() {
        return this.getEntityData().get(ONE_SHOT_ANIMATION);
    }

    public int getOneShotStartTick() {
        return this.getEntityData().get(ONE_SHOT_START);
    }

    public void playOneShot(String animation) {
        this.getEntityData().set(ONE_SHOT_ANIMATION, animation == null ? "" : animation);
        this.getEntityData().set(ONE_SHOT_START, this.tickCount);
    }

    private void setOneShotAnimation(String animation) {
        this.getEntityData().set(ONE_SHOT_ANIMATION, animation == null ? "" : animation);
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return TensoraProfile.isFood(stack)
                && (this.getForm() == TensoraForm.EGG || this.getForm() == TensoraForm.TENSORA);
    }

    public boolean isFavoriteFood(ItemStack stack) {
        return TensoraProfile.isFavoriteFood(stack);
    }

    @Override
    public boolean shouldShowName() {
        return this.isTame() || super.shouldShowName();
    }

    @Override
    public boolean shouldTryTeleportToOwner() {
        return false;
    }

    @Override
    public boolean isPushable() {
        return this.getForm() != TensoraForm.LUANLUAN && super.isPushable();
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        TensoraForm form = this.getForm();
        if (form == TensoraForm.LUANLUAN || form == TensoraForm.KING || this.isTame()) {
            return false;
        }
        return super.removeWhenFarAway(distance);
    }

    @Override
    public @Nullable SpawnGroupData finalizeSpawn(
            ServerLevelAccessor level,
            DifficultyInstance difficulty,
            MobSpawnType spawnType,
            @Nullable SpawnGroupData spawnGroupData
    ) {
        SpawnGroupData result = super.finalizeSpawn(level, difficulty, spawnType, spawnGroupData);
        if (spawnType == MobSpawnType.SPAWN_EGG) {
            this.setForm(TensoraForm.TENSORA);
        } else if (spawnType == MobSpawnType.NATURAL || spawnType == MobSpawnType.CHUNK_GENERATION) {
            RandomSource random = level.getRandom();
            if (random.nextDouble() < TensoraProfile.KING_SPAWN_CHANCE) {
                this.setForm(TensoraForm.KING);
                if (random.nextDouble() < TensoraProfile.BATTLE_FACE_SPAWN_CHANCE) {
                    this.applyKingVariant(KING_VARIANT_BATTLE_FACE);
                }
                this.applyStageAttributes(TensoraForm.KING, true);
            } else {
                this.setForm(TensoraForm.TENSORA);
            }
            configureWildMember(this, 0, random, true);
            this.herdSpawnPending = true;
        }
        return result;
    }

    @Override
    protected void ageBoundaryReached() {
        super.ageBoundaryReached();
        if (!this.level().isClientSide && this.getForm() == TensoraForm.EGG && !this.isBaby()) {
            this.setForm(TensoraForm.TENSORA);
            this.playOneShot("delight");
            this.level().broadcastEntityEvent(this, TensoraProfile.EVENT_GROW_UP);
            if (this.isTame() && this.getOwner() instanceof Player owner) {
                this.enforceSingleCompanion(owner, false);
            }
        }
    }

    @Override
    public void setBaby(boolean baby) {
        if (this.getForm() == TensoraForm.LUANLUAN) {
            return;
        }
        if (baby) {
            if (this.getForm() == TensoraForm.TENSORA) {
                this.setForm(TensoraForm.EGG, false);
            } else if (this.getAge() >= 0) {
                this.setAge(AgeableMob.BABY_START_AGE);
            }
        } else if (this.getForm() == TensoraForm.EGG) {
            this.setForm(TensoraForm.TENSORA);
        } else if (this.getAge() < 0) {
            this.setAge(0);
        }
    }

    @Override
    public void spawnChildFromBreeding(ServerLevel level, Animal partner) {
        if (!(partner instanceof TensoraEntity)) {
            return;
        }
        ServerPlayer player = this.getLoveCause();
        if (player == null && partner instanceof TensoraEntity mate) {
            player = mate.getLoveCause();
        }
        super.spawnChildFromBreeding(level, partner);
        level.broadcastEntityEvent(this, TensoraProfile.EVENT_BREED_SUCCESS);
        if (player != null) {
            ModAdvancementTracker.trigger(player, ModAdvancementIds.TENSORA_ROOT);
            ModAdvancementTracker.trigger(player, ModAdvancementIds.TENSORA_BREED);
        }
    }

    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob other) {
        TensoraEntity child = ModEntityTypes.TENSORA.get().create(level);
        if (child == null) {
            return null;
        }
        child.setForm(TensoraForm.LUANLUAN);
        if (this.isTame() && this.getOwnerUUID() != null) {
            child.setTame(true, false);
            child.setOwnerUUID(this.getOwnerUUID());
        }
        boolean catEars = this.hasCatEars() || (other instanceof TensoraEntity mate && mate.hasCatEars());
        child.setCatEars(catEars);
        return child;
    }

    @Override
    public boolean canMate(Animal other) {
        if (!(other instanceof TensoraEntity mate)) {
            return false;
        }
        return this.getForm() == TensoraForm.TENSORA
                && mate.getForm() == TensoraForm.TENSORA
                && this.isTame()
                && mate.isTame()
                && super.canMate(other);
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        TensoraForm form = this.getForm();
        boolean client = this.level().isClientSide;

        if (form == TensoraForm.LUANLUAN) {
            if (!stack.isEmpty()) {
                return InteractionResult.PASS;
            }
            if (!client) {
                ItemStack captured = new ItemStack(ModItems.TENSORA_LUANLUAN.get());
                CompoundTag tag = new CompoundTag();
                this.addAdditionalSaveData(tag);
                captured.set(ModDataComponents.LUANLUAN_ENTITY.get(), tag);
                if (!player.getInventory().add(captured)) {
                    player.drop(captured, false);
                }
                this.playSound(SoundEvents.ITEM_PICKUP, 0.8F, 1.0F);
                awardAdvancement(player, ModAdvancementIds.TENSORA_ROOT);
                awardAdvancement(player, ModAdvancementIds.TENSORA_LUANLUAN_STORAGE);
                this.discard();
            }
            return InteractionResult.sidedSuccess(client);
        }
        if (hand != InteractionHand.MAIN_HAND || form == TensoraForm.KING) {
            return InteractionResult.PASS;
        }

        boolean favorite = TensoraProfile.isFavoriteFood(stack);
        if (TensoraProfile.isFood(stack)) {
            if (form == TensoraForm.EGG) {
                if (!client) {
                    this.usePlayerItem(player, hand, stack);
                    if (favorite) {
                        int seconds = Math.max(1, Mth.ceil(-this.getAge() / 20.0D));
                        this.ageUp(seconds, true);
                    } else {
                        this.ageUp(TensoraProfile.LIKED_FOOD_GROWTH_SECONDS, true);
                    }
                    this.playOneShot(this.isSitting() ? "soothe_sit" : "soothe");
                    this.level().broadcastEntityEvent(
                            this,
                            favorite ? TensoraProfile.EVENT_EAT_FAVORITE : TensoraProfile.EVENT_EAT
                    );
                    awardAdvancement(player, ModAdvancementIds.TENSORA_ROOT);
                    awardAdvancement(player, ModAdvancementIds.TENSORA_FEED_GROW);
                }
                return InteractionResult.sidedSuccess(client);
            }
            if (!this.isTame()) {
                if (!favorite) {
                    return InteractionResult.PASS;
                }
                if (!client) {
                    this.usePlayerItem(player, hand, stack);
                    awardAdvancement(player, ModAdvancementIds.TENSORA_ROOT);
                    boolean tamed = this.random.nextFloat() < TensoraProfile.TAME_CHANCE;
                    if (tamed) {
                        this.tame(player);
                        this.spawnTamingParticles(true);
                        this.enforceSingleCompanion(player, true);
                        awardAdvancement(player, ModAdvancementIds.TENSORA_TAME);
                    } else {
                        this.spawnTamingParticles(false);
                    }
                    this.level().broadcastEntityEvent(
                            this,
                            tamed ? TensoraProfile.EVENT_TAME_SUCCESS : TensoraProfile.EVENT_EAT_FAVORITE
                    );
                }
                return InteractionResult.sidedSuccess(client);
            }
            if (!client && this.getHealth() < this.getMaxHealth()) {
                this.usePlayerItem(player, hand, stack);
                this.heal(favorite ? TensoraProfile.FEED_HEAL_AMOUNT : TensoraProfile.FEED_HEAL_AMOUNT * 0.5F);
                this.level().broadcastEntityEvent(
                        this,
                        favorite ? TensoraProfile.EVENT_EAT_FAVORITE : TensoraProfile.EVENT_EAT
                );
                return InteractionResult.SUCCESS;
            }
            if (!client && this.getAge() == 0 && this.canFallInLove()) {
                this.usePlayerItem(player, hand, stack);
                this.setInLove(player);
                this.playOneShot("delight");
                this.level().broadcastEntityEvent(
                        this,
                        favorite ? TensoraProfile.EVENT_EAT_FAVORITE : TensoraProfile.EVENT_EAT
                );
                return InteractionResult.SUCCESS;
            }
            return InteractionResult.PASS;
        }

        if (form == TensoraForm.TENSORA && stack.isEmpty()) {
            if (!this.isTame() || !this.isOwnedBy(player)) {
                return InteractionResult.PASS;
            }
            if (!client) {
                if (player.isShiftKeyDown()) {
                    boolean sit = !this.isOrderedToSit();
                    this.setOrderedToSit(sit);
                    if (sit) {
                        this.setInSittingPose(true);
                        this.getNavigation().stop();
                    } else {
                        this.setInSittingPose(false);
                        this.enforceSingleCompanion(player, true);
                    }
                } else if (player.startRiding(this)) {
                    this.setOrderedToSit(false);
                    this.setInSittingPose(false);
                    this.setTarget(null);
                    this.getNavigation().stop();
                    awardAdvancement(player, ModAdvancementIds.TENSORA_RIDE);
                }
                awardAdvancement(player, ModAdvancementIds.TENSORA_ROOT);
            }
            return InteractionResult.sidedSuccess(client);
        }
        return InteractionResult.PASS;
    }

    public boolean hasCarriedObject() {
        return !this.getCarriedItem().isEmpty();
    }

    public ItemStack getCarriedItem() {
        return this.getEntityData().get(CARRIED_ITEM);
    }

    void setCarriedItem(ItemStack stack) {
        this.getEntityData().set(CARRIED_ITEM, stack == null ? ItemStack.EMPTY : stack);
    }

    /** 冲撞（AI/野生）：与 dash 完全独立；参考蜘蛛/狼的单次扑击，以 ramTicks 作为最长滞空窗口。 */
    private void tickRam(ServerLevel level) {
        if (this.ramTicks <= 0) {
            return;
        }
        if (this.isOrderedToSit() || this.isVehicle()) {
            this.ramTicks = 0;
            this.setDeltaMovement(this.getDeltaMovement().scale(0.2D));
            return;
        }
        this.ramTicks--;
        LivingEntity target = this.getTarget();
        if (this.ramHitDone || target == null || !target.isAlive()) {
            this.ramTicks = 0;
            this.setDeltaMovement(this.getDeltaMovement().scale(0.2D));
            return;
        }
        if (this.ramTouches(target)) {
            this.finishRam(level, target);
            return;
        }
        boolean landed = this.ramTicks < TensoraProfile.RAM_DURATION_TICKS - 2 && this.onGround();
        if (this.ramTicks <= 0 || landed) {
            this.ramTicks = 0;
            this.setDeltaMovement(this.getDeltaMovement().scale(0.2D));
        }
    }

    private void tickAdultCombat(ServerLevel level) {
        if (this.shotCooldown > 0) this.shotCooldown--;
        if (this.ramCooldown > 0) this.ramCooldown--;
        if (this.objectThrowCooldown > 0) this.objectThrowCooldown--;
        if (this.blockThrowCooldown > 0) this.blockThrowCooldown--;
        if (this.carryScanCooldown > 0) this.carryScanCooldown--;
        TensoraForm form = this.getForm();
        if (form == TensoraForm.EGG) {
            // 欧耶蛋只做受击反击：不主动索敌，也不使用远程/叼物
            if (this.isOrderedToSit() || this.isVehicle() || this.ramCooldown > 0) {
                return;
            }
            LivingEntity target = this.getTarget();
            if (target == null || !target.isAlive() || target == this) {
                return;
            }
            double distanceSq = this.distanceToSqr(target);
            if (distanceSq <= 36.0D
                    && this.missingFootBalls() == 0
                    && this.onGround()
                    && this.hasLineOfSight(target)
                    && this.startRam(target)) {
                this.ramCooldown = TensoraProfile.RAM_COOLDOWN_TICKS;
            }
            return;
        }
        if (form != TensoraForm.TENSORA && form != TensoraForm.KING) {
            return;
        }
        if (this.isOrderedToSit()) {
            return;
        }
        if (this.isVehicle()) {
            // 被玩家骑乘时由玩家技能控制（R/V），不自动发动 AI 攻击或冲撞
            return;
        }
        if (!this.hasCarriedObject() && this.carryScanCooldown <= 0) {
            this.carryScanCooldown = 20;
            this.tryPickUpNearbyItem();
        }
        LivingEntity target = this.getTarget();
        if (target == null || !target.isAlive() || target == this) {
            return;
        }
        double distanceSq = this.distanceToSqr(target);
        if (!this.hasLineOfSight(target)) {
            return;
        }
        if (this.objectThrowCooldown <= 0
                && this.hasCarriedObject()
                && distanceSq >= 25.0D
                && distanceSq <= 256.0D) {
            this.throwCarriedObject(level, target);
            this.objectThrowCooldown = TensoraProfile.OBJECT_THROW_COOLDOWN_TICKS;
            return;
        }
        if (this.shotCooldown <= 0
                && this.shotBurstRemaining <= 0
                && this.luanluanAmmo > 0
                && distanceSq >= 16.0D
                && distanceSq <= 256.0D) {
            if (!this.hasCarriedObject()
                    && this.blockThrowCooldown <= 0
                    && this.tryGrabAndThrowBlock(level, target)) {
                this.blockThrowCooldown = TensoraProfile.BLOCK_THROW_COOLDOWN_TICKS;
                return;
            }
            this.fireLuanluanShot(level, target);
            this.shotCooldown = TensoraProfile.LUANLUAN_BURST_COOLDOWN_TICKS;
            return;
        }
        if (this.ramCooldown <= 0
                && this.missingFootBalls() == 0
                && this.onGround()
                && distanceSq >= 4.0D
                && distanceSq <= 36.0D
                && this.startRam(target)) {
            this.ramCooldown = TensoraProfile.RAM_COOLDOWN_TICKS;
        }
    }

    void tryPickUpNearbyItem() {
        List<ItemEntity> items = this.level().getEntitiesOfClass(
                ItemEntity.class,
                this.getBoundingBox().inflate(6.0D),
                item -> item.isAlive() && !item.getItem().isEmpty()
        );
        if (items.isEmpty()) {
            return;
        }
        ItemEntity itemEntity = items.get(0);
        ItemStack stack = itemEntity.getItem();
        ItemStack carried = stack.copyWithCount(1);
        stack.shrink(1);
        if (stack.isEmpty()) {
            itemEntity.discard();
        }
        this.setCarriedItem(carried);
    }

    void fireLuanluanShot(ServerLevel level, LivingEntity target) {
        TensoraForm form = this.getForm();
        if (form != TensoraForm.TENSORA && form != TensoraForm.KING) {
            return;
        }
        if (this.luanluanAmmo <= 0 || this.shotBurstRemaining > 0) {
            return;
        }
        float damage = form == TensoraForm.KING
                ? TensoraProfile.LUANLUAN_SHOT_DAMAGE_KING
                : TensoraProfile.LUANLUAN_SHOT_DAMAGE_TENSORA;
        this.shotBurstTargetId = target.getId();
        this.shotBurstAim = null;
        this.startLuanluanBurst(level, damage);
    }

    /** 骑乘无锁定目标时以准星落点为瞄准点高抛连发。 */
    private void fireLuanluanBurstAlong(ServerLevel level, Vec3 aim, float damage) {
        if (this.luanluanAmmo <= 0 || this.shotBurstRemaining > 0) {
            return;
        }
        this.shotBurstTargetId = -1;
        this.shotBurstAim = aim;
        this.startLuanluanBurst(level, damage);
    }

    private void startLuanluanBurst(ServerLevel level, float damage) {
        this.shotBurstRemaining = Math.min(TensoraProfile.LUANLUAN_BURST_COUNT, this.luanluanAmmo);
        this.shotBurstTimer = 0;
        this.shotBurstDamage = damage;
        this.tickLuanluanBurst(level);
    }

    private void tickLuanluanBurst(ServerLevel level) {
        if (this.shotBurstRemaining <= 0) {
            return;
        }
        if (this.shotBurstTimer > 0) {
            this.shotBurstTimer--;
            if (this.shotBurstTimer > 0) {
                return;
            }
        }
        boolean fired = false;
        if (this.luanluanAmmo > 0) {
            if (this.shotBurstAim != null) {
                fired = this.spawnLuanluanLob(level, this.shotBurstAim, null, this.shotBurstDamage);
            } else {
                Entity target = level.getEntity(this.shotBurstTargetId);
                if (target instanceof LivingEntity living && living.isAlive()) {
                    fired = this.spawnLuanluanLob(
                            level,
                            living.getBoundingBox().getCenter(),
                            living,
                            this.shotBurstDamage
                    );
                }
            }
        }
        if (fired) {
            this.luanluanAmmo--;
            this.luanluanAmmoRegenTimer = 0;
            this.syncAmmo();
        }
        this.shotBurstRemaining--;
        this.shotBurstTimer = TensoraProfile.LUANLUAN_BURST_INTERVAL_TICKS;
        if (!fired || this.shotBurstRemaining <= 0 || this.luanluanAmmo <= 0) {
            this.shotBurstRemaining = 0;
            this.shotBurstTargetId = -1;
            this.shotBurstAim = null;
        }
    }

    /** 弹匣恢复：未满时每 {@link TensoraProfile#LUANLUAN_AMMO_REGEN_TICKS} tick 恢复 1 发。 */
    private void tickLuanluanAmmo() {
        if (this.luanluanAmmo < TensoraProfile.LUANLUAN_MAGAZINE_SIZE) {
            if (++this.luanluanAmmoRegenTimer >= TensoraProfile.LUANLUAN_AMMO_REGEN_TICKS) {
                this.luanluanAmmoRegenTimer = 0;
                this.luanluanAmmo++;
            }
        } else if (this.luanluanAmmoRegenTimer != 0) {
            this.luanluanAmmoRegenTimer = 0;
        }
        this.syncAmmo();
    }

    private void syncAmmo() {
        if (this.getEntityData().get(LUANLUAN_AMMO) != this.luanluanAmmo) {
            this.getEntityData().set(LUANLUAN_AMMO, this.luanluanAmmo);
        }
        if (this.getEntityData().get(LUANLUAN_AMMO_REGEN) != this.luanluanAmmoRegenTimer) {
            this.getEntityData().set(LUANLUAN_AMMO_REGEN, this.luanluanAmmoRegenTimer);
        }
    }

    /** dash 充能自动恢复：上限 3 格，每 30 tick 恢复 1 格。 */
    private void tickDashCharges() {
        if (this.dashCooldown > 0) {
            this.dashCooldown--;
        }
        if (this.dashCharges < TensoraProfile.DASH_MAX_CHARGES) {
            if (++this.dashRechargeTimer >= TensoraProfile.DASH_RECHARGE_TICKS) {
                this.dashRechargeTimer = 0;
                this.dashCharges++;
            }
        } else if (this.dashRechargeTimer != 0) {
            this.dashRechargeTimer = 0;
        }
        this.syncDash();
    }

    private void syncDash() {
        if (this.getEntityData().get(DASH_CHARGES) != this.dashCharges) {
            this.getEntityData().set(DASH_CHARGES, this.dashCharges);
        }
        if (this.getEntityData().get(DASH_RECHARGE) != this.dashRechargeTimer) {
            this.getEntityData().set(DASH_RECHARGE, this.dashRechargeTimer);
        }
    }

    /** 从身体下方以高抛弧线砸向瞄准点（可锁定目标做轻度追踪修正）。 */
    private boolean spawnLuanluanLob(
            ServerLevel level,
            Vec3 aim,
            @Nullable LivingEntity lockTarget,
            float damage
    ) {
        Vec3 start = this.lowShotOrigin(aim.x, aim.z);
        double dx = aim.x - start.x;
        double dy = aim.y - start.y;
        double dz = aim.z - start.z;
        double horizontal = Math.hypot(dx, dz);
        double gravity = 0.03D;
        // 上抛初速本身有上限（0.62 → 最高约 6.4 格）；水平速度按飞行时间反推，落点始终为瞄准点
        double vy = Math.min(0.62D, 0.34D + horizontal * 0.022D);
        double discriminant = vy * vy + 2.0D * gravity * dy;
        if (!(discriminant > 0.0D)) {
            // 目标低于当前初速能达到的范围时提高上抛初速，避免 sqrt(负数) 产生 NaN
            vy = Math.sqrt(Math.max(0.01D, -2.0D * gravity * dy + 0.04D)) + 0.05D;
            discriminant = vy * vy + 2.0D * gravity * dy;
        }
        double flightTicks = (vy + Math.sqrt(Math.max(0.0D, discriminant))) / gravity;
        if (!Double.isFinite(flightTicks) || flightTicks < 8.0D) {
            flightTicks = 8.0D;
        }
        double vx = dx / flightTicks;
        double vz = dz / flightTicks;
        double speed = Math.sqrt(vx * vx + vy * vy + vz * vz);
        if (!Double.isFinite(speed) || speed < 1.0E-4D) {
            return false;
        }
        TensoraProjectileEntity projectile = new TensoraProjectileEntity(level, this);
        projectile.setPos(start.x, start.y, start.z);
        projectile.setItem(new ItemStack(ModItems.TENSORA_LUANLUAN.get()));
        projectile.setDamage(damage);
        projectile.lockTarget(lockTarget);
        projectile.shoot(vx, vy, vz, (float) speed, 0.0F);
        level.addFreshEntity(projectile);
        this.playOneShot("swipe");
        level.broadcastEntityEvent(this, TensoraProfile.EVENT_ATTACK_RAPID_BURST_SHOTS);
        return true;
    }

    /** 发射点位于身体下方（贴地下腹），向瞄准方向前移一小段以免擦到自身。 */
    private Vec3 lowShotOrigin(double towardX, double towardZ) {
        Vec3 origin = new Vec3(this.getX(), this.getY() + 0.12D, this.getZ());
        Vec3 horizontal = new Vec3(towardX - this.getX(), 0.0D, towardZ - this.getZ());
        if (horizontal.lengthSqr() > 1.0E-4D) {
            origin = origin.add(horizontal.normalize().scale(0.45D));
        }
        return origin;
    }

    private void throwCarriedObject(ServerLevel level, LivingEntity target) {
        ItemStack carried = this.getCarriedItem();
        if (carried.isEmpty()) {
            return;
        }
        ItemStack projectileStack = carried.copyWithCount(1);
        int remainingCount = carried.getCount() - 1;
        this.setCarriedItem(remainingCount > 0 ? carried.copyWithCount(remainingCount) : ItemStack.EMPTY);
        float damage = 2.0F + (projectileStack.getMaxStackSize() == 1 ? 2.0F : 0.5F);
        this.spawnProjectile(level, target, projectileStack, damage);
    }

    private void spawnProjectile(ServerLevel level, LivingEntity target, ItemStack stack, float damage) {
        Vec3 start = new Vec3(this.getX(), this.getEyeY() - 0.15D, this.getZ());
        Vec3 direction = target.getEyePosition(0.5F).subtract(start);
        if (direction.lengthSqr() < 0.001D) {
            return;
        }
        this.spawnProjectileAlong(level, direction.normalize(), stack, damage);
    }

    private void spawnProjectileAlong(ServerLevel level, Vec3 direction, ItemStack stack, float damage) {
        Vec3 start = new Vec3(this.getX(), this.getEyeY() - 0.15D, this.getZ());
        TensoraProjectileEntity projectile = new TensoraProjectileEntity(level, this);
        projectile.setPos(start.x + direction.x * 0.6D, start.y + direction.y * 0.6D, start.z + direction.z * 0.6D);
        projectile.setItem(stack);
        projectile.setDamage(damage);
        projectile.setDropItemOnHit(true);
        projectile.shoot(direction.x, direction.y + 0.08D, direction.z, 1.6F, 1.0F);
        level.addFreshEntity(projectile);
        this.playOneShot("swipe");
        level.broadcastEntityEvent(this, TensoraProfile.EVENT_ATTACK_RAPID_BURST_SHOTS);
    }

    private boolean tryGrabAndThrowBlock(ServerLevel level, LivingEntity target) {
        if (!level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) {
            return false;
        }
        BlockPos origin = this.blockPosition();
        for (int attempt = 0; attempt < 18; attempt++) {
            BlockPos pos = origin.offset(
                    this.random.nextInt(7) - 3,
                    this.random.nextInt(3) - 1,
                    this.random.nextInt(7) - 3
            );
            if (pos.equals(origin) || pos.equals(origin.above())) {
                continue;
            }
            BlockState state = level.getBlockState(pos);
            if (state.isAir() || !state.getFluidState().isEmpty()) {
                continue;
            }
            if (level.getBlockEntity(pos) != null || state.getDestroySpeed(level, pos) < 0.0F) {
                continue;
            }
            if (!state.isSolidRender(level, pos)) {
                continue;
            }
            ItemStack blockStack = new ItemStack(state.getBlock());
            if (blockStack.isEmpty()) {
                continue;
            }
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
            this.spawnProjectile(level, target, blockStack, 2.5F);
            return true;
        }
        return false;
    }

    /** 参考蜘蛛/狼的单次扑击：起跳时一次性给速度，之后只由物理与碰撞决定轨迹。 */
    private boolean startRam(LivingEntity target) {
        if (this.missingFootBalls() > 0 || !this.onGround()) {
            return false;
        }
        Vec3 delta = new Vec3(target.getX() - this.getX(), 0.0D, target.getZ() - this.getZ());
        double distance = Math.sqrt(delta.lengthSqr());
        if (distance < 0.1D) {
            return false;
        }
        delta = delta.scale(1.0D / distance);
        this.setTarget(target);
        this.getLookControl().setLookAt(target, 30.0F, 30.0F);
        this.getNavigation().stop();
        double horizontalSpeed = Mth.clamp(
                distance / TensoraProfile.RAM_LEAP_DISTANCE_FACTOR,
                TensoraProfile.RAM_LEAP_MIN_HORIZONTAL_SPEED,
                TensoraProfile.RAM_LEAP_MAX_HORIZONTAL_SPEED
        );
        this.setDeltaMovement(
                delta.x * horizontalSpeed,
                TensoraProfile.RAM_LEAP_VERTICAL_SPEED,
                delta.z * horizontalSpeed
        );
        this.hasImpulse = true;
        this.ramTicks = TensoraProfile.RAM_DURATION_TICKS;
        this.ramHitDone = false;
        this.getEntityData().set(RAM_TICKS, this.ramTicks);
        this.getEntityData().set(RAM_TARGET_ID, target.getId());
        this.playOneShot(this.getForm() == TensoraForm.EGG ? "startle" : "ram");
        this.level().broadcastEntityEvent(this, TensoraProfile.EVENT_RAM_START);
        return true;
    }

    public boolean isRamming() {
        return this.ramTicks > 0;
    }

    /** 服务端同步冲撞状态（AI/野生冲撞使用，与骑乘 dash 无关）。 */
    private void syncRamState() {
        int ticks = this.ramTicks;
        int targetId = ticks > 0 && this.getTarget() != null ? this.getTarget().getId() : -1;
        if (this.getEntityData().get(RAM_TICKS) != ticks) {
            this.getEntityData().set(RAM_TICKS, ticks);
        }
        if (this.getEntityData().get(RAM_TARGET_ID) != targetId) {
            this.getEntityData().set(RAM_TARGET_ID, targetId);
        }
    }

    /** 用碰撞箱扫掠判定命中，避免高速冲撞穿过目标。 */
    private boolean ramTouches(LivingEntity target) {
        return this.getBoundingBox()
                .expandTowards(this.getDeltaMovement())
                .inflate(TensoraProfile.RAM_HIT_MARGIN)
                .intersects(target.getBoundingBox().inflate(0.25D));
    }

    private void finishRam(ServerLevel level, LivingEntity target) {
        this.applyRamDamage(level, target);
        this.ramHitDone = true;
        this.ramTicks = 0;
        this.setDeltaMovement(this.getDeltaMovement().scale(0.2D));
    }

    private void applyRamDamage(ServerLevel level, LivingEntity target) {
        float damage = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE)
                * TensoraProfile.RAM_DAMAGE_MULTIPLIER;
        target.invulnerableTime = 0;
        if (target.hurt(this.damageSources().mobAttack(this), damage)) {
            target.knockback(0.85D, this.getX() - target.getX(), this.getZ() - target.getZ());
            level.broadcastEntityEvent(this, TensoraProfile.EVENT_ATTACK_SINGLE_SHOT);
            if (this.getControllingPassenger() instanceof ServerPlayer rider) {
                ModAdvancementTracker.trigger(rider, ModAdvancementIds.TENSORA_RAM_HIT);
            }
        }
    }

    // ------------------------------------------------------------------
    // 骑乘 dash：独立于 ram 的充能 / 状态 / 同步 / 命中系统
    // ------------------------------------------------------------------

    /** 服务端 dash 推进：每 tick 必定递减（不依赖坐姿/骑乘/目标状态）。 */
    private void tickDash(ServerLevel level) {
        if (this.dashTicks <= 0) {
            return;
        }
        if (this.isOrderedToSit()) {
            this.endDash();
            return;
        }
        this.dashTicks--;
        LivingEntity target = this.resolveDashTarget(level);
        if (target != null) {
            Vec3 to = new Vec3(target.getX() - this.getX(), 0.0D, target.getZ() - this.getZ());
            if (to.lengthSqr() > 1.0E-4D) {
                to = to.normalize();
                this.dashDirX = to.x;
                this.dashDirZ = to.z;
            }
        }
        if (this.dashDirX != 0.0D || this.dashDirZ != 0.0D) {
            this.steerDash(this.dashDirX, this.dashDirZ);
        }
        if (!this.dashHitDone) {
            LivingEntity victim = this.findDashVictim();
            if (victim != null) {
                this.applyRamDamage(level, victim);
                this.dashHitDone = true;
                this.endDash();
                return;
            }
        }
        if (this.dashTicks <= 0) {
            this.endDash();
        }
    }

    /** 骑乘客户端：按独立同步的 dash 状态本地驱动位移（骑乘实体由客户端主导移动）。 */
    private void tickClientDash() {
        if (!this.isControlledByLocalInstance()) {
            return;
        }
        if (this.getEntityData().get(DASH_TICKS) <= 0) {
            if (this.dashClientActive) {
                // 服务端结束 dash（命中/超时）后客户端立即停位，避免惯性滑行
                this.dashClientActive = false;
                this.setDeltaMovement(Vec3.ZERO);
            }
            return;
        }
        this.dashClientActive = true;
        double dirX = this.getEntityData().get(DASH_DIR_X);
        double dirZ = this.getEntityData().get(DASH_DIR_Z);
        int targetId = this.getEntityData().get(DASH_TARGET_ID);
        if (targetId >= 0) {
            Entity entity = this.level().getEntity(targetId);
            if (entity instanceof LivingEntity living && living.isAlive()) {
                Vec3 to = new Vec3(living.getX() - this.getX(), 0.0D, living.getZ() - this.getZ());
                if (to.lengthSqr() > 1.0E-4D) {
                    to = to.normalize();
                    dirX = to.x;
                    dirZ = to.z;
                }
            }
        }
        if (dirX * dirX + dirZ * dirZ > 1.0E-4D) {
            this.steerDash(dirX, dirZ);
        }
    }

    /** 骑乘 dash 键 / 近距技能：消耗 1 格 dash 充能；无充能时消耗 1 发栾栾弹药强行 dash 并补满充能。 */
    private boolean tryStartDash(ServerPlayer rider, @Nullable LivingEntity target) {
        if (this.dashTicks > 0 || this.dashCooldown > 0 || this.missingFootBalls() > 0) {
            return false;
        }
        boolean useCharge = this.dashCharges > 0;
        if (!useCharge && this.luanluanAmmo <= 0) {
            return false;
        }
        Vec3 flat = Vec3.ZERO;
        int targetId = -1;
        if (target != null && target.isAlive()) {
            Vec3 to = new Vec3(target.getX() - this.getX(), 0.0D, target.getZ() - this.getZ());
            if (to.lengthSqr() > 1.0E-4D) {
                flat = to.normalize();
                targetId = target.getId();
                this.getLookControl().setLookAt(target, 30.0F, 30.0F);
            }
        }
        if (flat.lengthSqr() < 1.0E-4D) {
            Vec3 look = rider.getLookAngle();
            Vec3 d = new Vec3(look.x, 0.0D, look.z);
            if (d.lengthSqr() < 1.0E-4D) {
                return false;
            }
            flat = d.normalize();
            targetId = -1;
        }
        this.dashTicks = TensoraProfile.DASH_DURATION_TICKS;
        this.dashHitDone = false;
        this.dashTargetId = targetId;
        this.dashDirX = flat.x;
        this.dashDirZ = flat.z;
        this.getNavigation().stop();
        double vertical = this.onGround() ? 0.18D : Math.max(this.getDeltaMovement().y, -0.05D);
        this.setDeltaMovement(flat.x * TensoraProfile.DASH_SPEED, vertical, flat.z * TensoraProfile.DASH_SPEED);
        this.getEntityData().set(DASH_TICKS, this.dashTicks);
        this.getEntityData().set(DASH_TARGET_ID, targetId);
        this.getEntityData().set(DASH_DIR_X, (float) flat.x);
        this.getEntityData().set(DASH_DIR_Z, (float) flat.z);
        this.playOneShot("ram");
        this.level().broadcastEntityEvent(this, TensoraProfile.EVENT_DASH_START);
        if (useCharge) {
            this.dashCharges--;
            this.dashRechargeTimer = 0;
        } else {
            // 消耗 1 发栾栾弹药强行 dash，并补满 dash 充能（本次消耗 1 格，剩余可多次 dash）
            this.luanluanAmmo--;
            this.luanluanAmmoRegenTimer = 0;
            this.dashCharges = Math.max(0, TensoraProfile.DASH_MAX_CHARGES - 1);
            this.dashRechargeTimer = 0;
            this.syncAmmo();
        }
        this.dashCooldown = TensoraProfile.DASH_TRIGGER_COOLDOWN_TICKS;
        this.syncDash();
        return true;
    }

    private @Nullable LivingEntity resolveDashTarget(ServerLevel level) {
        if (this.dashTargetId < 0) {
            return null;
        }
        Entity entity = level.getEntity(this.dashTargetId);
        return entity instanceof LivingEntity living && living.isAlive() ? living : null;
    }

    private void steerDash(double dirX, double dirZ) {
        this.dashDirX = dirX;
        this.dashDirZ = dirZ;
        int remaining = Math.max(0, this.level().isClientSide
                ? this.getEntityData().get(DASH_TICKS)
                : this.dashTicks);
        // 权重随剩余 tick 从 100% 衰减到 25%，合计位移由 DASH_SPEED 调成约 10 格
        double factor = 0.25D + 0.75D * remaining / (double) TensoraProfile.DASH_DURATION_TICKS;
        double speed = TensoraProfile.DASH_SPEED * factor;
        double vertical = this.onGround()
                ? Math.max(this.getDeltaMovement().y, 0.06D)
                : this.getDeltaMovement().y;
        this.setDeltaMovement(dirX * speed, vertical, dirZ * speed);
        this.getNavigation().stop();
    }

    private void endDash() {
        this.dashTicks = 0;
        this.dashHitDone = true;
        this.dashTargetId = -1;
        this.setDeltaMovement(this.getDeltaMovement().scale(0.2D));
        this.getEntityData().set(DASH_TICKS, 0);
        this.getEntityData().set(DASH_TARGET_ID, -1);
    }

    private void syncDashState() {
        int ticks = this.dashTicks;
        int targetId = ticks > 0 ? this.dashTargetId : -1;
        if (this.getEntityData().get(DASH_TICKS) != ticks) {
            this.getEntityData().set(DASH_TICKS, ticks);
        }
        if (this.getEntityData().get(DASH_TARGET_ID) != targetId) {
            this.getEntityData().set(DASH_TARGET_ID, targetId);
        }
    }

    private @Nullable LivingEntity findDashVictim() {
        AABB sweep = this.getBoundingBox()
                .expandTowards(this.getDeltaMovement())
                .inflate(TensoraProfile.RAM_HIT_MARGIN);
        return this.level().getEntitiesOfClass(
                        LivingEntity.class,
                        sweep.inflate(1.0D),
                        living -> this.isValidRidingAttackTarget(living)
                                && sweep.intersects(living.getBoundingBox().inflate(0.25D))
                ).stream()
                .min(Comparator.comparingDouble(this::distanceToSqr))
                .orElse(null);
    }

    /** 骑乘攻击可命中：非友方、非骑手/乘客的存活生物。 */
    private boolean isValidRidingAttackTarget(LivingEntity living) {
        if (living == this || !living.isAlive() || this.isAlliedTo(living)) {
            return false;
        }
        if (living.getVehicle() == this || this.hasPassenger(living)) {
            return false;
        }
        if (living instanceof Player player
                && (this.isOwnedBy(player) || this.getControllingPassenger() == player)) {
            return false;
        }
        return !(living instanceof TensoraEntity other) || other.getForm() == TensoraForm.KING;
    }

    private void dropCarriedItem() {
        ItemStack carried = this.getCarriedItem();
        if (!carried.isEmpty()) {
            this.setCarriedItem(ItemStack.EMPTY);
            this.spawnAtLocation(carried);
        }
    }

    boolean dropFootBall() {
        boolean leftHidden = this.isLeftFootHidden();
        boolean rightHidden = this.isRightFootHidden();
        if (leftHidden && rightHidden) {
            return false;
        }
        if (!leftHidden && !rightHidden) {
            if (this.random.nextBoolean()) {
                this.setLeftFootHidden(true);
            } else {
                this.setRightFootHidden(true);
            }
        } else if (!leftHidden) {
            this.setLeftFootHidden(true);
        } else {
            this.setRightFootHidden(true);
        }
        if (!this.level().isClientSide) {
            this.spawnAtLocation(new ItemStack(ModItems.TENSORA_FOOT_BALL.get()));
        }
        return true;
    }

    static void configureWildMember(TensoraEntity entity, int variantIndex, RandomSource random, boolean leader) {
        entity.setNoFeet(false);
        entity.setLeftFootHidden(false);
        entity.setRightFootHidden(false);
        TensoraForm form = entity.getForm();
        if (form == TensoraForm.LUANLUAN || form == TensoraForm.EGG) {
            entity.setAnimation(wildEggPose(variantIndex, leader));
            entity.setExpression(wildEggExpression(variantIndex, leader));
            entity.setCatEars(false);
            entity.setScarf(false);
            return;
        }
        entity.setAnimation(wildAdultPose(variantIndex, leader));
        entity.setExpression(wildAdultExpression(form, variantIndex, leader));
        entity.setCatEars(random.nextDouble() < TensoraProfile.HERD_CAT_EARS_CHANCE);
        entity.setScarf(random.nextDouble() < TensoraProfile.HERD_SCARF_CHANCE);
    }

    private static String wildEggExpression(int variantIndex, boolean leader) {
        String[] pool = {"default", "joy", "pout", "near_cry", "tears", "cry"};
        return leader ? "default" : pool[Math.floorMod(variantIndex, pool.length)];
    }

    private static String wildAdultExpression(TensoraForm form, int variantIndex, boolean leader) {
        if (leader) {
            return form == TensoraForm.KING ? "angry" : "smile";
        }
        String[] pool = {"smile", "joy", "pout", "near_cry", "annoyed", "angry"};
        return pool[Math.floorMod(variantIndex, pool.length)];
    }

    private static String wildEggPose(int variantIndex, boolean leader) {
        if (leader) {
            return "auto";
        }
        return switch (Math.floorMod(variantIndex, 4)) {
            case 1 -> "idle_bn";
            case 2 -> "idle_bo";
            default -> "auto";
        };
    }

    private static String wildAdultPose(int variantIndex, boolean leader) {
        if (leader) {
            return "auto";
        }
        return switch (Math.floorMod(variantIndex, 5)) {
            case 1 -> "nibble";
            case 2 -> "lay";
            default -> "auto";
        };
    }

    void spawnHerdMembers(ServerLevel level) {
        boolean kingLeader = this.getForm() == TensoraForm.KING;
        int adultExtras = kingLeader
                ? 1 + this.random.nextInt(2)
                : this.random.nextInt(TensoraProfile.HERD_MAX_EXTRA_ADULTS + 1);
        int eggCount = TensoraProfile.HERD_MIN_EGG
                + this.random.nextInt(TensoraProfile.HERD_MAX_EGG - TensoraProfile.HERD_MIN_EGG + 1);
        int luanluanCount = TensoraProfile.HERD_MIN_LUANLUAN
                + this.random.nextInt(TensoraProfile.HERD_MAX_LUANLUAN - TensoraProfile.HERD_MIN_LUANLUAN + 1);
        List<TensoraForm> members = new ArrayList<>();
        for (int i = 0; i < adultExtras; i++) {
            members.add(TensoraForm.TENSORA);
        }
        for (int i = 0; i < eggCount; i++) {
            members.add(TensoraForm.EGG);
        }
        for (int i = 0; i < luanluanCount; i++) {
            members.add(TensoraForm.LUANLUAN);
        }
        if (members.isEmpty()) {
            return;
        }
        boolean sitAssigned = false;
        boolean layAssigned = false;
        boolean nibbleAssigned = false;
        for (int i = 0; i < members.size(); i++) {
            TensoraForm form = members.get(i);
            double angle = (Math.PI * 2.0D * i / members.size()) + (this.random.nextDouble() - 0.5D) * 0.35D;
            double radius = switch (form) {
                case LUANLUAN -> 0.9D + this.random.nextDouble() * 0.6D;
                case EGG -> 1.4D + this.random.nextDouble() * 0.7D;
                case TENSORA -> 2.2D + this.random.nextDouble() * 1.0D;
                case KING -> 2.5D;
            };
            double x = this.getX() + Math.cos(angle) * radius;
            double z = this.getZ() + Math.sin(angle) * radius;
            float yaw = (float) (Math.toDegrees(Math.atan2(this.getZ() - z, this.getX() - x)) - 90.0D);
            TensoraEntity member = this.createHerdMember(level, form, x, z, yaw);
            if (member == null) {
                continue;
            }
            this.configureWildMember(member, i + 1, this.random, false);
            if (form != TensoraForm.LUANLUAN) {
                if (!sitAssigned) {
                    member.setAnimation("auto");
                    member.setSitting(true);
                    sitAssigned = true;
                } else if (!layAssigned) {
                    member.setAnimation("lay");
                    layAssigned = true;
                } else if (!nibbleAssigned && form != TensoraForm.EGG) {
                    member.setAnimation("nibble");
                    nibbleAssigned = true;
                }
            }
            if (form == TensoraForm.LUANLUAN) {
                member.setHatchTimerTicks(1200 + this.random.nextInt(2401));
            }
            if (!level.addFreshEntity(member)) {
                member.discard();
            }
        }
    }

    private @Nullable TensoraEntity createHerdMember(
            ServerLevel level,
            TensoraForm form,
            double baseX,
            double baseZ,
            float yaw
    ) {
        for (int attempt = 0; attempt < 4; attempt++) {
            double x = baseX + (attempt == 0 ? 0.0D : (this.random.nextDouble() - 0.5D) * 0.8D);
            double z = baseZ + (attempt == 0 ? 0.0D : (this.random.nextDouble() - 0.5D) * 0.8D);
            BlockPos pos = findHerdSpawnPos(level, x, this.getY(), z);
            if (pos == null) {
                continue;
            }
            TensoraEntity member = ModEntityTypes.TENSORA.get().create(level);
            if (member == null) {
                return null;
            }
            member.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, yaw, 0.0F);
            member.setForm(form);
            member.finalizeSpawn(
                    level,
                    level.getCurrentDifficultyAt(pos),
                    MobSpawnType.MOB_SUMMONED,
                    null
            );
            member.setForm(form);
            return member;
        }
        return null;
    }

    static @Nullable BlockPos findHerdSpawnPos(ServerLevel level, double x, double baseY, double z) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(
                Mth.floor(x),
                Mth.floor(baseY) + 2,
                Mth.floor(z)
        );
        for (int step = 0; step <= 6; step++) {
            BlockPos below = pos.below();
            if (level.getBlockState(pos).isAir()
                    && level.getBlockState(pos.above()).isAir()
                    && level.getBlockState(below).blocksMotion()
                    && level.getBlockState(below).getFluidState().isEmpty()) {
                return pos.immutable();
            }
            pos.move(0, -1, 0);
        }
        return null;
    }

    private void enforceSingleCompanion(Player owner, boolean preferSelf) {
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        List<TensoraEntity> others = serverLevel.getEntitiesOfClass(
                TensoraEntity.class,
                owner.getBoundingBox().inflate(128.0D),
                other -> other != this
                        && other.isAlive()
                        && other.isTame()
                        && other.getForm() == TensoraForm.TENSORA
                        && owner.getUUID().equals(other.getOwnerUUID())
                        && !other.isOrderedToSit()
                        && !other.isPassenger()
        );
        if (preferSelf) {
            for (TensoraEntity other : others) {
                other.setOrderedToSit(true);
                other.setInSittingPose(true);
                other.getNavigation().stop();
            }
        } else if (!others.isEmpty()) {
            this.setOrderedToSit(true);
            this.setInSittingPose(true);
            this.getNavigation().stop();
        }
    }

    @Override
    public void aiStep() {
        TensoraForm form = this.getForm();
        super.aiStep();
        if (this.level().isClientSide) {
            TensoraClientHooks.tickClient(this);
            this.tickClientDash();
            return;
        }
        if (form == TensoraForm.LUANLUAN) {
            this.tickLuanluanRolling();
        }
        if (this.herdSpawnPending) {
            this.herdSpawnPending = false;
            if (this.level() instanceof ServerLevel serverLevel) {
                this.spawnHerdMembers(serverLevel);
            }
        }
        if (this.wakeGreetingPending) {
            this.wakeGreetingPending = false;
            this.noticedPlayer = true;
            this.level().broadcastEntityEvent(this, TensoraProfile.EVENT_NOTICE_PLAYER);
        }
        this.tickNoticePlayer();
        if (this.level() instanceof ServerLevel combatLevel) {
            if (this.temptedVoiceCooldown > 0) {
                this.temptedVoiceCooldown--;
            }
            this.tickLuanluanAmmo();
            this.tickDashCharges();
            this.tickLuanluanBurst(combatLevel);
            this.tickRam(combatLevel);
            this.tickDash(combatLevel);
            this.syncDashState();
            this.tickAdultCombat(combatLevel);
            this.syncRamState();
        }
        if (form == TensoraForm.KING) {
            this.tickKingAggroSound();
        } else {
            this.lastAggroTargetId = -1;
        }
        if (form == TensoraForm.LUANLUAN) {
            if (--this.hatchTimer <= 0) {
                this.setForm(TensoraForm.EGG, true);
                this.playOneShot("startle");
                this.level().broadcastEntityEvent(this, TensoraProfile.EVENT_HATCH);
            }
        } else if (form == TensoraForm.KING) {
            if (this.tickCount - this.lastHurtTick > TensoraProfile.KING_REGENERATION_DELAY_TICKS
                    && this.getHealth() < this.getMaxHealth()
                    && this.tickCount % TensoraProfile.KING_REGENERATION_INTERVAL_TICKS == 0) {
                this.heal(TensoraProfile.KING_REGENERATION_AMOUNT);
            }
        } else if (form == TensoraForm.TENSORA && this.isTame() && !this.isOrderedToSit()
                && !this.isPassenger() && this.tickCount % 20 == 0
                && this.level() instanceof ServerLevel serverLevel
                && this.getOwner() instanceof Player owner) {
            List<TensoraEntity> others = serverLevel.getEntitiesOfClass(
                    TensoraEntity.class,
                    owner.getBoundingBox().inflate(128.0D),
                    other -> other != this
                            && other.isAlive()
                            && other.isTame()
                            && other.getForm() == TensoraForm.TENSORA
                            && owner.getUUID().equals(other.getOwnerUUID())
                            && !other.isOrderedToSit()
                            && !other.isPassenger()
                            && other.getId() < this.getId()
            );
            if (!others.isEmpty()) {
                this.setOrderedToSit(true);
                this.setInSittingPose(true);
                this.getNavigation().stop();
            }
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        TensoraForm form = this.getForm();
        boolean hurt = super.hurt(source, amount);
        if (hurt && !this.level().isClientSide) {
            this.lastHurtTick = this.tickCount;
            if (this.isAlive()) {
                this.level().broadcastEntityEvent(
                        this,
                        form == TensoraForm.LUANLUAN ? TensoraProfile.EVENT_STARTLE : TensoraProfile.EVENT_HURT
                );
                if (form != TensoraForm.LUANLUAN
                        && this.random.nextFloat() < TensoraProfile.FOOT_LOSS_CHANCE
                        && this.dropFootBall()) {
                    if (source.getEntity() instanceof Player player) {
                        awardAdvancement(player, ModAdvancementIds.TENSORA_ROOT);
                        awardAdvancement(player, ModAdvancementIds.TENSORA_FOOT_BALL);
                    }
                }
            }
            switch (form) {
                case EGG -> this.playOneShot(this.isSitting() ? "hurt_sit" : "hurt");
                case TENSORA, KING -> this.playOneShot("rock_40");
                case LUANLUAN -> this.playOneShot("startle");
            }
        }
        return hurt;
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit && !this.level().isClientSide) {
            TensoraForm form = this.getForm();
            if (form == TensoraForm.TENSORA || form == TensoraForm.KING) {
                this.playOneShot(this.selectMeleeAttackAnimation(form));
                this.level().broadcastEntityEvent(this, TensoraProfile.EVENT_ATTACK_SINGLE_SHOT);
            }
            if ((form == TensoraForm.TENSORA || form == TensoraForm.KING)
                    && this.hasCarriedObject()) {
                ItemStack carried = this.getCarriedItem();
                float bonus = 2.0F + (carried.getMaxStackSize() == 1 ? 2.0F : 0.0F);
                if (target instanceof LivingEntity living) {
                    living.invulnerableTime = 0;
                }
                target.hurt(this.damageSources().mobAttack(this), bonus);
                // 近战只享受叼物加成，不消耗叼着的物品
            }
        }
        return hit;
    }

    /** 叼着剑/斧时优先做对应武器动画；未叼武器时用啃咬或撞击。 */
    private String selectMeleeAttackAnimation(TensoraForm form) {
        ItemStack carried = this.getCarriedItem();
        if (!carried.isEmpty()) {
            if (carried.is(ItemTags.SWORDS)) {
                return "sword_pair";
            }
            if (carried.is(ItemTags.AXES)) {
                return "axe_slam";
            }
        }
        if (form == TensoraForm.KING) {
            return this.random.nextBoolean() ? "ram" : "swipe";
        }
        return "swipe";
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return this.getForm() == TensoraForm.TENSORA
                && this.isTame()
                && passenger instanceof Player player
                && this.isOwnedBy(player)
                && !this.isVehicle();
    }

    @Override
    public LivingEntity getControllingPassenger() {
        Entity passenger = this.getFirstPassenger();
        return passenger instanceof Player player && this.isOwnedBy(player) ? player : null;
    }

    @Override
    public Vec3 getPassengerRidingPosition(Entity passenger) {
        return new Vec3(this.getX(), this.getY() + this.getBbHeight() * 0.9D, this.getZ());
    }

    @Override
    protected void tickRidden(Player rider, Vec3 input) {
        super.tickRidden(rider, input);
        if (this.getEntityData().get(DASH_TICKS) > 0) {
            int targetId = this.getEntityData().get(DASH_TARGET_ID);
            if (targetId >= 0) {
                Entity locked = this.level().getEntity(targetId);
                if (locked instanceof LivingEntity target && target.isAlive()) {
                    double dx = target.getX() - this.getX();
                    double dz = target.getZ() - this.getZ();
                    if (dx * dx + dz * dz > 1.0E-4D) {
                        float yaw = (float) (Mth.atan2(dz, dx) * (180.0D / Math.PI)) - 90.0F;
                        this.setRot(yaw, 0.0F);
                        this.yRotO = this.getYRot();
                        this.yHeadRot = this.getYRot();
                        this.yBodyRot = this.getYRot();
                        return;
                    }
                }
            }
        }
        this.setRot(rider.getYRot(), rider.getXRot() * 0.5F);
        this.yRotO = this.getYRot();
        this.yHeadRot = this.getYRot();
        this.yBodyRot = this.getYRot();
    }

    @Override
    protected Vec3 getRiddenInput(Player rider, Vec3 input) {
        float strafe = rider.xxa * 0.5F;
        float forward = rider.zza;
        if (forward <= 0.0F) {
            forward *= 0.25F;
        }
        return new Vec3(strafe, 0.0D, forward);
    }

    @Override
    protected float getRiddenSpeed(Player rider) {
        return (float) this.getAttributeValue(Attributes.MOVEMENT_SPEED);
    }

    @Override
    public void onPlayerJump(int jumpStrength) {
        if (!this.canJump()) {
            return;
        }
        float charge = Mth.clamp(jumpStrength, 0, 90) / 90.0F;
        double jumpVelocity = 0.42D + 0.4D * charge;
        Vec3 movement = this.getDeltaMovement();
        this.setDeltaMovement(movement.x, jumpVelocity, movement.z);
        this.hasImpulse = true;
    }

    @Override
    public boolean canJump() {
        return this.getControllingPassenger() != null;
    }

    @Override
    public void handleStartJump(int jumpStrength) {
    }

    @Override
    public void handleStopJump() {
    }

    private void tickLuanluanRolling() {
        Vec3 motion = this.getDeltaMovement();
        double horizontal = Math.hypot(motion.x, motion.z);
        if (this.onGround() && horizontal > 0.02D) {
            Vec3 dir = new Vec3(motion.x / horizontal, 0.0D, motion.z / horizontal);
            BlockPos ahead = this.blockPosition().offset(
                    Mth.floor(dir.x * 1.5D),
                    0,
                    Mth.floor(dir.z * 1.5D)
            );
            boolean downhill = !this.level().getBlockState(ahead.below()).blocksMotion();
            motion = downhill
                    ? motion.add(dir.x * 0.035D, 0.0D, dir.z * 0.035D)
                    : motion.scale(0.99D);
            if (horizontal > 0.45D) {
                motion = motion.scale(0.45D / horizontal);
            }
            this.setDeltaMovement(motion.x, motion.y, motion.z);
            this.setRollAngle((this.getRollAngle() + (float) (horizontal * 110.0D)) % 360.0F);
        }
        if (this.horizontalCollision && horizontal > 0.06D) {
            this.setDeltaMovement(-motion.x * 0.55D, motion.y, -motion.z * 0.55D);
        }
    }

    /** 骑乘喷射键：自动锁定目标发射栾栾喷射，无目标时朝准星落点喷射。 */
    public void triggerRidingDash(ServerPlayer rider) {
        if (!(this.level() instanceof ServerLevel)
                || this.getForm() != TensoraForm.TENSORA
                || !this.isTame()
                || !this.isOwnedBy(rider)
                || this.getControllingPassenger() != rider) {
            return;
        }
        this.tryStartDash(rider, this.findRidingTarget(rider));
    }

    public void triggerRidingShot(ServerPlayer rider) {
        if (!(this.level() instanceof ServerLevel level)
                || this.getForm() != TensoraForm.TENSORA
                || !this.isTame()
                || !this.isOwnedBy(rider)
                || this.getControllingPassenger() != rider) {
            return;
        }
        if (this.shotCooldown > 0 || this.shotBurstRemaining > 0 || this.luanluanAmmo <= 0) {
            return;
        }
        LivingEntity target = this.findRidingTarget(rider);
        if (target != null) {
            this.fireLuanluanShot(level, target);
            this.shotCooldown = TensoraProfile.LUANLUAN_BURST_COOLDOWN_TICKS;
            return;
        }
        Vec3 look = rider.getLookAngle();
        if (look.lengthSqr() > 0.001D) {
            this.fireLuanluanBurstAlong(
                    level,
                    this.resolveRiderAim(level, rider, look),
                    TensoraProfile.LUANLUAN_SHOT_DAMAGE_TENSORA
            );
            this.shotCooldown = TensoraProfile.LUANLUAN_BURST_COOLDOWN_TICKS;
        }
    }

    /** 准星落点：射线命中方块/实体时取命中点，否则取射线 24 格处。 */
    private Vec3 resolveRiderAim(ServerLevel level, ServerPlayer rider, Vec3 look) {
        Vec3 from = rider.getEyePosition();
        Vec3 to = from.add(look.scale(24.0D));
        BlockHitResult hit = level.clip(new ClipContext(
                from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, rider
        ));
        return hit.getType() == HitResult.Type.MISS ? to : hit.getLocation();
    }

    private @Nullable LivingEntity findRidingTarget(ServerPlayer rider) {
        Vec3 eye = rider.getEyePosition();
        Vec3 look = rider.getLookAngle();
        LivingEntity best = null;
        double bestDot = 0.55D;
        for (LivingEntity candidate : this.level().getEntitiesOfClass(
                LivingEntity.class,
                rider.getBoundingBox().inflate(32.0D),
                living -> this.isAutoRidingTarget(living) && rider.hasLineOfSight(living)
        )) {
            Vec3 to = candidate.getBoundingBox().getCenter().subtract(eye);
            double distance = to.length();
            if (distance < 0.5D || distance > 32.0D) {
                continue;
            }
            double dot = to.scale(1.0D / distance).dot(look);
            if (dot > bestDot) {
                bestDot = dot;
                best = candidate;
            }
        }
        return best;
    }

    private boolean isAutoRidingTarget(LivingEntity living) {
        if (!this.isValidRidingAttackTarget(living)) {
            return false;
        }
        return living instanceof Monster
                || (living instanceof TensoraEntity other
                && other.getForm() == TensoraForm.KING
                && !other.isTame());
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        if (this.getForm() == TensoraForm.KING && source.getEntity() instanceof ServerPlayer serverPlayer) {
            ModAdvancementTracker.trigger(serverPlayer, ModAdvancementIds.TENSORA_ROOT);
            ModAdvancementTracker.trigger(serverPlayer, ModAdvancementIds.TENSORA_DEFEAT_KING);
        }
        if (this.hasScarf() && source.getEntity() instanceof ServerPlayer serverPlayer) {
            ModAdvancementTracker.trigger(serverPlayer, ModAdvancementIds.TENSORA_ROOT);
            ModAdvancementTracker.trigger(serverPlayer, ModAdvancementIds.TENSORA_SCARF_DROP);
        }
    }

    @Override
    public boolean isShearable(@Nullable Player player, ItemStack item, Level level, BlockPos pos) {
        return this.isAlive()
                && (this.getForm() == TensoraForm.TENSORA || this.getForm() == TensoraForm.KING)
                && (this.hasCatEars() || this.hasScarf());
    }

    @Override
    public List<ItemStack> onSheared(@Nullable Player player, ItemStack item, Level level, BlockPos pos) {
        if (this.hasCatEars()) {
            if (!level.isClientSide) {
                this.setCatEars(false);
                level.playSound(null, this, SoundEvents.SHEEP_SHEAR, SoundSource.PLAYERS, 1.0F, 1.0F);
                if (player != null) {
                    awardAdvancement(player, ModAdvancementIds.TENSORA_SHEAR_CAT_EARS);
                }
            }
            return List.of(new ItemStack(ModItems.TENSORA_CAT_EARS.get()));
        }
        if (this.hasScarf()) {
            if (!level.isClientSide) {
                this.setScarf(false);
                level.playSound(null, this, SoundEvents.SHEEP_SHEAR, SoundSource.PLAYERS, 1.0F, 1.0F);
            }
            return List.of(new ItemStack(ModItems.TENSORA_SCARF.get()));
        }
        return List.of();
    }

    private static void awardAdvancement(Player player, String advancementId) {
        if (player instanceof ServerPlayer serverPlayer) {
            ModAdvancementTracker.trigger(serverPlayer, advancementId);
        }
    }

    @Override
    public void die(DamageSource source) {
        if (!this.level().isClientSide) {
            this.dropCarriedItem();
        }
        super.die(source);
        if (!this.level().isClientSide && this.isDeadOrDying()) {
            this.level().broadcastEntityEvent(this, TensoraProfile.EVENT_DEATH);
        }
    }

    @Override
    public void handleEntityEvent(byte status) {
        if (status >= TensoraProfile.EVENT_ATTACK_RAPID_BURST_SHOTS && status <= TensoraProfile.EVENT_TEMPTED) {
            if (this.level().isClientSide) {
                TensoraClientHooks.handleEntityEvent(this, status);
            }
            return;
        }
        super.handleEntityEvent(status);
    }

    void requestWakeGreeting() {
        this.wakeGreetingPending = true;
    }

    void silencePlayerNotice() {
        this.noticedPlayer = true;
    }

    /** 被最爱食物吸引并开始跟随时触发一次发现食物语音。 */
    void onTemptedByFood() {
        if (this.level().isClientSide || this.temptedVoiceCooldown > 0) {
            return;
        }
        this.temptedVoiceCooldown = TensoraProfile.TEMPT_VOICE_COOLDOWN_TICKS;
        this.level().broadcastEntityEvent(this, TensoraProfile.EVENT_TEMPTED);
    }

    private void tickNoticePlayer() {
        if (this.noticedPlayer || this.getForm() == TensoraForm.LUANLUAN || this.tickCount % 5 != 0) {
            return;
        }
        AABB searchArea = this.getBoundingBox().inflate(12.0D);
        boolean seesPlayer = !this.level().getEntitiesOfClass(
                Player.class,
                searchArea,
                player -> player.isAlive() && !player.isSpectator()
        ).isEmpty();
        if (seesPlayer) {
            this.noticedPlayer = true;
            this.level().broadcastEntityEvent(this, TensoraProfile.EVENT_NOTICE_PLAYER);
        }
    }

    private void tickKingAggroSound() {
        Entity target = this.getTarget();
        int targetId = target != null && target.isAlive() ? target.getId() : -1;
        if (targetId == this.lastAggroTargetId) {
            return;
        }
        if (targetId != -1) {
            this.level().broadcastEntityEvent(this, TensoraProfile.EVENT_ATTACK_DECLARE);
        } else if (this.lastAggroTargetId != -1) {
            this.level().broadcastEntityEvent(this, TensoraProfile.EVENT_ATTACK_END);
        }
        this.lastAggroTargetId = targetId;
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return null;
    }

    @Override
    protected @Nullable SoundEvent getHurtSound(DamageSource source) {
        return null;
    }

    @Override
    protected @Nullable SoundEvent getDeathSound() {
        return null;
    }

    @Override
    protected EntityDimensions getDefaultDimensions(Pose pose) {
        return switch (this.getForm()) {
            case LUANLUAN -> EntityDimensions.fixed(0.5F, 0.5F);
            case EGG -> EntityDimensions.fixed(0.7F, 0.7F);
            case TENSORA -> EntityDimensions.fixed(1.0F, 1.6F);
            case KING -> EntityDimensions.fixed(1.4F, 2.2F);
        };
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> accessor) {
        super.onSyncedDataUpdated(accessor);
        if (FORM.equals(accessor)) {
            this.refreshDimensions();
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putString(TensoraNbt.FORM, this.getForm().id());
        tag.putString(TensoraNbt.ANIMATION, this.getAnimation());
        tag.putString(TensoraNbt.EXPRESSION, this.getEntityData().get(EXPRESSION));
        tag.putBoolean(TensoraNbt.CAT_EARS, this.hasCatEars());
        tag.putBoolean(TensoraNbt.SCARF, this.hasScarf());
        tag.putBoolean(TensoraNbt.NO_FEET, this.hasNoFeet());
        tag.putBoolean(TensoraNbt.NO_LEFT_FOOT, this.isLeftFootHidden());
        tag.putBoolean(TensoraNbt.NO_RIGHT_FOOT, this.isRightFootHidden());
        tag.putString(TensoraNbt.ONE_SHOT, this.getOneShotAnimation());
        tag.putInt(TensoraNbt.ONE_SHOT_START, this.getOneShotStartTick());
        tag.putInt(TensoraNbt.KING_VARIANT, this.getKingVariant());
        tag.putInt(TensoraNbt.HATCH_TIMER, this.hatchTimer);
        tag.putBoolean(TensoraNbt.SITTING_LEGACY, this.isOrderedToSit());
        tag.putBoolean(TensoraNbt.NOTICED_PLAYER, this.noticedPlayer);
        tag.putBoolean(TensoraNbt.HERD_PENDING, this.herdSpawnPending);
        ItemStack carried = this.getCarriedItem();
        if (!carried.isEmpty()) {
            tag.put(TensoraNbt.CARRIED_ITEM, carried.save(this.level().registryAccess()));
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        TensoraForm form = TensoraForm.fromId(tag.getString(TensoraNbt.FORM));
        this.getEntityData().set(FORM, form.ordinal());
        int variant = tag.getInt(TensoraNbt.KING_VARIANT);
        this.getEntityData().set(KING_VARIANT, variant);
        if (form == TensoraForm.KING && variant == KING_VARIANT_BATTLE_FACE) {
            this.setCustomName(Component.translatable("entity.ohyeah.tensora.battle_face"));
            this.setCustomNameVisible(true);
        }
        this.applyStageAttributes(form, false);
        super.readAdditionalSaveData(tag);
        this.setAnimation(tag.getString(TensoraNbt.ANIMATION));
        this.setExpression(tag.getString(TensoraNbt.EXPRESSION));
        this.setCatEars(tag.getBoolean(TensoraNbt.CAT_EARS));
        this.setScarf(tag.getBoolean(TensoraNbt.SCARF));
        this.setNoFeet(tag.getBoolean(TensoraNbt.NO_FEET));
        this.setLeftFootHidden(tag.getBoolean(TensoraNbt.NO_LEFT_FOOT));
        this.setRightFootHidden(tag.getBoolean(TensoraNbt.NO_RIGHT_FOOT));
        this.setOneShotAnimation(tag.getString(TensoraNbt.ONE_SHOT));
        this.getEntityData().set(ONE_SHOT_START, tag.getInt(TensoraNbt.ONE_SHOT_START));
        this.hatchTimer = tag.getInt(TensoraNbt.HATCH_TIMER);
        this.noticedPlayer = tag.getBoolean(TensoraNbt.NOTICED_PLAYER);
        this.herdSpawnPending = tag.getBoolean(TensoraNbt.HERD_PENDING);
        if (tag.contains(TensoraNbt.CARRIED_ITEM, Tag.TAG_COMPOUND)) {
            this.setCarriedItem(ItemStack.parseOptional(
                    this.level().registryAccess(),
                    tag.getCompound(TensoraNbt.CARRIED_ITEM)
            ));
        }
        if (tag.contains(TensoraNbt.SITTING_LEGACY)) {
            this.setOrderedToSit(tag.getBoolean(TensoraNbt.SITTING_LEGACY));
        }
        if (form == TensoraForm.LUANLUAN) {
            if (this.hatchTimer <= 0) {
                this.hatchTimer = TensoraProfile.LUANLUAN_HATCH_TICKS;
            }
            if (this.getAge() != 0) {
                this.setAge(0);
            }
            this.setOrderedToSit(false);
            this.setInSittingPose(false);
        } else if (form == TensoraForm.EGG) {
            if (this.getAge() >= 0) {
                this.setAge(AgeableMob.BABY_START_AGE);
            }
            this.setOrderedToSit(false);
            this.setInSittingPose(false);
        } else {
            if (this.getAge() < 0 || (form == TensoraForm.KING && this.getAge() != 0)) {
                this.setAge(0);
            }
        }
        this.applyStageAttributes(form, false);
        if (!tag.contains("Health")) {
            this.setHealth(this.getMaxHealth());
        } else if (this.getHealth() <= 0.0F) {
            this.setHealth(1.0F);
        }
        this.refreshDimensions();
    }
}
