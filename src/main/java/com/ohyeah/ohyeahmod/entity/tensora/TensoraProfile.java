package com.ohyeah.ohyeahmod.entity.tensora;

import com.ohyeah.ohyeahmod.registry.ModItems;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;

/** 独立天素罗物种参数：阶段尺寸、属性、孵化、驯服、繁殖、首领生成。 */
public final class TensoraProfile {
    public static final String SPECIES_ID = "tensora";

    // 自然生成
    public static final int SPAWN_WEIGHT = 6;
    public static final int SPAWN_MIN_GROUP = 1;
    public static final int SPAWN_MAX_GROUP = 1;
    public static final List<String> SPAWN_BIOMES = List.of(
            "minecraft:plains",
            "minecraft:sunflower_plains",
            "minecraft:snowy_plains",
            "minecraft:meadow",
            "minecraft:forest",
            "minecraft:flower_forest",
            "minecraft:birch_forest",
            "minecraft:dark_forest",
            "minecraft:taiga",
            "minecraft:snowy_taiga",
            "minecraft:cherry_grove",
            "#minecraft:is_savanna"
    );
    /** 自然生成群落中有多少比例由野生首领 KING 带领。 */
    public static final double KING_SPAWN_CHANCE = 0.25D;
    /** 野生首领中有多少比例是具名 Boss「战斗脸」。 */
    public static final double BATTLE_FACE_SPAWN_CHANCE = 0.25D;
    /** 自然生成群落保底包含的栾栾数量范围。 */
    public static final int HERD_MIN_LUANLUAN = 1;
    public static final int HERD_MAX_LUANLUAN = 2;
    /** 自然生成群落保底包含的欧耶蛋数量范围。 */
    public static final int HERD_MIN_EGG = 1;
    public static final int HERD_MAX_EGG = 2;
    /** 无 KING 时有概率额外跟随的成年天素罗上限。 */
    public static final int HERD_MAX_EXTRA_ADULTS = 1;
    /** 群落中随机出现的猫耳、围巾配饰概率。 */
    public static final double HERD_CAT_EARS_CHANCE = 0.25D;
    public static final double HERD_SCARF_CHANCE = 0.15D;

    // 生命周期
    public static final int LUANLUAN_HATCH_TICKS = 2400;
    public static final float TAME_CHANCE = 0.33F;
    /** 被最爱食物吸引时的发现语音冷却。 */
    public static final int TEMPT_VOICE_COOLDOWN_TICKS = 200;
    public static final float FEED_HEAL_AMOUNT = 4.0F;
    public static final int LIKED_FOOD_GROWTH_SECONDS = 300;

    // 属性
    public static final double HEALTH_LUANLUAN = 8.0D;
    public static final double HEALTH_EGG = 12.0D;
    public static final double HEALTH_TENSORA = 24.0D;
    public static final double HEALTH_KING = 80.0D;
    public static final double HEALTH_BATTLE_FACE = 120.0D;

    public static final double ATTACK_LUANLUAN = 0.0D;
    public static final double ATTACK_EGG = 1.0D;
    public static final double ATTACK_TENSORA = 4.0D;
    public static final double ATTACK_KING = 6.0D;
    public static final double ATTACK_BATTLE_FACE = 9.0D;

    public static final double BASE_MOVEMENT_SPEED = 0.28D;
    public static final double BASE_FOLLOW_RANGE = 24.0D;
    public static final double KING_MOVEMENT_SPEED = 0.30D;
    public static final double KING_FOLLOW_RANGE = 32.0D;
    public static final double KING_KNOCKBACK_RESISTANCE = 0.6D;

    public static final int KING_REGENERATION_INTERVAL_TICKS = 20;
    public static final int KING_REGENERATION_DELAY_TICKS = 80;
    public static final float KING_REGENERATION_AMOUNT = 1.0F;
    /** 受击后脚球掉落的概率；脚球不会作为正常生成状态缺失。 */
    public static final float FOOT_LOSS_CHANCE = 0.25F;

    // 战斗系统
    public static final int RAM_COOLDOWN_TICKS = 80;
    public static final int RAM_DURATION_TICKS = 12;
    /** 骑乘 dash（与冲撞独立）：时长、初速、充能上限/恢复时间、触发冷却。 */
    public static final int DASH_DURATION_TICKS = 8;
    public static final double DASH_SPEED = 1.845D;
    public static final int DASH_MAX_CHARGES = 3;
    public static final int DASH_RECHARGE_TICKS = 30;
    public static final int DASH_TRIGGER_COOLDOWN_TICKS = 12;
    /** 冲撞参考原版 LeapAtTargetGoal：起跳时一次性给速度，不再逐 tick 转向。 */
    public static final double RAM_LEAP_VERTICAL_SPEED = 0.4D;
    public static final double RAM_LEAP_MIN_HORIZONTAL_SPEED = 0.35D;
    public static final double RAM_LEAP_MAX_HORIZONTAL_SPEED = 0.95D;
    public static final double RAM_LEAP_DISTANCE_FACTOR = 7.0D;
    /** 冲撞命中的额外包围盒余量。 */
    public static final double RAM_HIT_MARGIN = 0.35D;
    /** 栾栾喷射每轮连发数量、间隔与喷射间隔（弹匣恢复需时间）。 */
    public static final int LUANLUAN_BURST_COUNT = 3;
    public static final int LUANLUAN_BURST_INTERVAL_TICKS = 4;
    public static final int LUANLUAN_BURST_COOLDOWN_TICKS = 25;
    /** 弹匣容量 18 发，每 10 tick 自动恢复 1 发。 */
    public static final int LUANLUAN_MAGAZINE_SIZE = 18;
    public static final int LUANLUAN_AMMO_REGEN_TICKS = 10;
    /** 锁定弹的轻度追踪转向强度与最长持续时间。 */
    public static final double LUANLUAN_HOMING_TURN = 0.08D;
    public static final int LUANLUAN_HOMING_TICKS = 100;
    public static final int OBJECT_THROW_COOLDOWN_TICKS = 60;
    public static final int BLOCK_THROW_COOLDOWN_TICKS = 100;
    public static final float LUANLUAN_SHOT_DAMAGE_TENSORA = 2.0F;
    public static final float LUANLUAN_SHOT_DAMAGE_KING = 4.0F;
    public static final float RAM_DAMAGE_MULTIPLIER = 1.15F;

    // 客户端声音事件（事件名按内容命名）
    public static final byte EVENT_ATTACK_RAPID_BURST_SHOTS = -81;
    public static final byte EVENT_ATTACK_DECLARE = -80;
    public static final byte EVENT_ATTACK_SINGLE_SHOT = -79;
    public static final byte EVENT_ATTACK_END = -78;
    public static final byte EVENT_EAT = -77;
    public static final byte EVENT_EAT_FAVORITE = -76;
    public static final byte EVENT_BREED_SUCCESS = -75;
    public static final byte EVENT_GROW_UP = -74;
    public static final byte EVENT_NOTICE_PLAYER = -73;
    public static final byte EVENT_HURT = -72;
    public static final byte EVENT_DEATH = -71;
    public static final byte EVENT_STARTLE = -70;
    public static final byte EVENT_HATCH = -69;
    public static final byte EVENT_TAME_SUCCESS = -68;
    public static final byte EVENT_DASH_START = -67;
    public static final byte EVENT_RAM_START = -66;
    public static final byte EVENT_SIT = -65;
    public static final byte EVENT_STAND_UP = -64;
    public static final byte EVENT_TEMPTED = -63;

    private TensoraProfile() {
    }

    public static boolean isFood(ItemStack stack) {
        return stack.is(Items.WHEAT)
                || stack.is(Items.CARROT)
                || stack.is(Items.BEETROOT)
                || stack.is(Items.POTATO)
                || isFavoriteFood(stack);
    }

    public static boolean isFavoriteFood(ItemStack stack) {
        return stack.is(ModItems.CHIPS.get()) || stack.is(ModItems.XIAMI_HUHU.get());
    }

    public static double maxHealth(TensoraForm form, boolean battleFace) {
        return switch (form) {
            case LUANLUAN -> HEALTH_LUANLUAN;
            case EGG -> HEALTH_EGG;
            case TENSORA -> HEALTH_TENSORA;
            case KING -> battleFace ? HEALTH_BATTLE_FACE : HEALTH_KING;
        };
    }

    public static double attackDamage(TensoraForm form, boolean battleFace) {
        return switch (form) {
            case LUANLUAN -> ATTACK_LUANLUAN;
            case EGG -> ATTACK_EGG;
            case TENSORA -> ATTACK_TENSORA;
            case KING -> battleFace ? ATTACK_BATTLE_FACE : ATTACK_KING;
        };
    }
}
