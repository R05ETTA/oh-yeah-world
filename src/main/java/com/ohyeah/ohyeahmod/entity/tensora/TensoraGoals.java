package com.ohyeah.ohyeahmod.entity.tensora;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.phys.AABB;

import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;

/** 独立天素罗的 AI Goal 包装：按阶段与驯服状态决定是否生效。 */
public final class TensoraGoals {
    private TensoraGoals() {
    }

    public static final class FollowOwner extends FollowOwnerGoal {
        private final TensoraEntity tensora;

        public FollowOwner(TensoraEntity tensora, double speed, float startDistance, float stopDistance) {
            super(tensora, speed, startDistance, stopDistance);
            this.tensora = tensora;
        }

        @Override
        public boolean canUse() {
            return this.tensora.getForm() == TensoraForm.TENSORA
                    && !this.tensora.isRamming()
                    && !this.tensora.isVehicle()
                    && super.canUse();
        }

        @Override
        public boolean canContinueToUse() {
            return this.tensora.getForm() == TensoraForm.TENSORA
                    && !this.tensora.isRamming()
                    && !this.tensora.isVehicle()
                    && super.canContinueToUse();
        }
    }

    public static final class Tempt extends TemptGoal {
        private final TensoraEntity tensora;

        public Tempt(TensoraEntity tensora, double speed) {
            super(tensora, speed, tensora::isFavoriteFood, false);
            this.tensora = tensora;
        }

        @Override
        public boolean canUse() {
            TensoraForm form = this.tensora.getForm();
            boolean allowed = !this.tensora.isOrderedToSit()
                    && !this.tensora.isRamming()
                    && (form == TensoraForm.EGG
                    || (form == TensoraForm.TENSORA && !this.tensora.isTame()));
            return allowed && super.canUse();
        }

        @Override
        public void start() {
            super.start();
            this.tensora.onTemptedByFood();
        }
    }

    public static final class Panic extends PanicGoal {
        private final TensoraEntity tensora;

        public Panic(TensoraEntity tensora, double speed) {
            super(tensora, speed);
            this.tensora = tensora;
        }

        @Override
        public boolean canUse() {
            TensoraForm form = this.tensora.getForm();
            boolean allowed = !this.tensora.isOrderedToSit()
                    && !this.tensora.isRamming()
                    && !(form == TensoraForm.EGG && this.tensora.getTarget() != null)
                    && (form == TensoraForm.EGG
                    || (form == TensoraForm.TENSORA && !this.tensora.isTame()));
            return allowed && super.canUse();
        }
    }

    public static final class Stroll extends WaterAvoidingRandomStrollGoal {
        private final TensoraEntity tensora;

        public Stroll(TensoraEntity tensora, double speed) {
            super(tensora, speed);
            this.tensora = tensora;
        }

        @Override
        public boolean canUse() {
            return !this.tensora.isOrderedToSit()
                    && !this.tensora.isRamming()
                    && !this.tensora.isVehicle()
                    && super.canUse();
        }
    }

    /** 成年与首领共用的近战目标（按阶段/驯服状态决定是否生效）。 */
    public static final class AdultMelee extends MeleeAttackGoal {
        private final TensoraEntity tensora;

        public AdultMelee(TensoraEntity tensora, double speed, boolean followTarget) {
            super(tensora, speed, followTarget);
            this.tensora = tensora;
        }

        @Override
        public boolean canUse() {
            TensoraForm form = this.tensora.getForm();
            return (form == TensoraForm.TENSORA || form == TensoraForm.KING)
                    && !this.tensora.isOrderedToSit()
                    && !this.tensora.isRamming()
                    && !this.tensora.isVehicle()
                    && super.canUse();
        }

        @Override
        public boolean canContinueToUse() {
            TensoraForm form = this.tensora.getForm();
            return (form == TensoraForm.TENSORA || form == TensoraForm.KING)
                    && !this.tensora.isOrderedToSit()
                    && !this.tensora.isRamming()
                    && !this.tensora.isVehicle()
                    && super.canContinueToUse();
        }
    }

    public static final class KingHurtByTarget extends HurtByTargetGoal {
        private final TensoraEntity tensora;

        public KingHurtByTarget(TensoraEntity tensora) {
            super(tensora);
            this.tensora = tensora;
        }

        @Override
        public boolean canUse() {
            TensoraForm form = this.tensora.getForm();
            return (form == TensoraForm.TENSORA || form == TensoraForm.KING || form == TensoraForm.EGG)
                    && !this.tensora.isVehicle()
                    && super.canUse();
        }
    }

    public static final class AttackMonsters extends NearestAttackableTargetGoal<Monster> {
        private final TensoraEntity tensora;

        public AttackMonsters(TensoraEntity tensora) {
            super(tensora, Monster.class, true);
            this.tensora = tensora;
        }

        @Override
        public boolean canUse() {
            TensoraForm form = this.tensora.getForm();
            return (form == TensoraForm.TENSORA || form == TensoraForm.KING)
                    && !this.tensora.isOrderedToSit()
                    && !this.tensora.isVehicle()
                    && this.tensora.getTarget() == null
                    && super.canUse();
        }

        @Override
        public boolean canContinueToUse() {
            TensoraForm form = this.tensora.getForm();
            return (form == TensoraForm.TENSORA || form == TensoraForm.KING)
                    && !this.tensora.isVehicle()
                    && super.canContinueToUse();
        }
    }

    public static final class FollowHerd extends Goal {
        private final TensoraEntity tensora;
        private TensoraEntity leader;
        private int scanCooldown;

        public FollowHerd(TensoraEntity tensora) {
            this.tensora = tensora;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            TensoraForm form = this.tensora.getForm();
            if (form == TensoraForm.KING || this.tensora.isOrderedToSit() || this.tensora.isPassenger()
                    || this.tensora.isRamming()
                    || this.tensora.getTarget() != null || this.tensora.level().isClientSide) {
                return false;
            }
            if (form == TensoraForm.TENSORA && this.tensora.isTame()) {
                return false;
            }
            if (this.scanCooldown > 0) {
                this.scanCooldown--;
                return false;
            }
            this.scanCooldown = 20;
            this.leader = this.findLeader();
            return this.leader != null && this.tensora.distanceToSqr(this.leader) > 9.0D;
        }

        @Override
        public boolean canContinueToUse() {
            if (this.leader == null || !this.leader.isAlive() || this.tensora.getTarget() != null
                    || this.tensora.isOrderedToSit() || this.tensora.isPassenger() || this.tensora.isRamming()) {
                return false;
            }
            return this.tensora.distanceToSqr(this.leader) > 4.0D;
        }

        @Override
        public void start() {
            if (this.leader != null) {
                this.tensora.getNavigation().moveTo(this.leader, 1.0D);
            }
        }

        @Override
        public void tick() {
            if (this.leader != null && this.tensora.tickCount % 10 == 0) {
                this.tensora.getNavigation().moveTo(this.leader, 1.0D);
            }
        }

        @Override
        public void stop() {
            this.leader = null;
            this.tensora.getNavigation().stop();
        }

        private TensoraEntity findLeader() {
            AABB area = this.tensora.getBoundingBox().inflate(12.0D);
            List<TensoraEntity> nearby = this.tensora.level().getEntitiesOfClass(
                    TensoraEntity.class,
                    area,
                    candidate -> candidate != this.tensora
                            && candidate.isAlive()
                            && (candidate.getForm() == TensoraForm.KING
                            || candidate.getForm() == TensoraForm.TENSORA)
            );
            TensoraEntity king = nearby.stream()
                    .filter(candidate -> candidate.getForm() == TensoraForm.KING)
                    .min(Comparator.comparingDouble(this.tensora::distanceToSqr))
                    .orElse(null);
            if (king != null) {
                return king;
            }
            if (this.tensora.getForm() == TensoraForm.TENSORA) {
                return null;
            }
            return nearby.stream()
                    .filter(candidate -> candidate.getForm() == TensoraForm.TENSORA)
                    .min(Comparator.comparingDouble(this.tensora::distanceToSqr))
                    .orElse(null);
        }
    }
}
