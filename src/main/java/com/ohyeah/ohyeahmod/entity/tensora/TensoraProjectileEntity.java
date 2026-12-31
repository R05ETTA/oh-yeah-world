package com.ohyeah.ohyeahmod.entity.tensora;

import com.ohyeah.ohyeahmod.advancement.ModAdvancementIds;
import com.ohyeah.ohyeahmod.advancement.ModAdvancementTracker;
import com.ohyeah.ohyeahmod.registry.ModEntityTypes;
import com.ohyeah.ohyeahmod.registry.ModItems;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** 新天素罗的投射物：栾栾喷射与叼物/方块投掷共用。 */
public class TensoraProjectileEntity extends ThrowableItemProjectile {
    /** 锁定的目标实体 ID；-1 表示无锁定普通弹道。 */
    private static final EntityDataAccessor<Integer> LOCK_TARGET =
            SynchedEntityData.defineId(TensoraProjectileEntity.class, EntityDataSerializers.INT);
    private float damage = 2.0F;
    /** 叼物/方块投掷物命中或落地时，是否把携带的物品掉在攻击点。 */
    private boolean dropItemOnHit;

    public TensoraProjectileEntity(EntityType<? extends TensoraProjectileEntity> type, Level level) {
        super(type, level);
    }

    public TensoraProjectileEntity(Level level, LivingEntity owner) {
        super(ModEntityTypes.TENSORA_PROJECTILE.get(), owner, level);
    }

    public TensoraProjectileEntity(Level level, double x, double y, double z) {
        super(ModEntityTypes.TENSORA_PROJECTILE.get(), x, y, z, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(LOCK_TARGET, -1);
    }

    /** 锁定追踪目标；传 null 取消锁定。 */
    public void lockTarget(@Nullable Entity target) {
        this.entityData.set(LOCK_TARGET, target == null ? -1 : target.getId());
    }

    public int getLockTargetId() {
        return this.entityData.get(LOCK_TARGET);
    }

    private boolean homingActive() {
        return this.getLockTargetId() >= 0
                && this.tickCount <= TensoraProfile.LUANLUAN_HOMING_TICKS;
    }

    @Override
    public void tick() {
        if (!Double.isFinite(this.getX()) || !Double.isFinite(this.getY()) || !Double.isFinite(this.getZ())
                || !Double.isFinite(this.getDeltaMovement().x)
                || !Double.isFinite(this.getDeltaMovement().y)
                || !Double.isFinite(this.getDeltaMovement().z)) {
            this.discard();
            return;
        }
        if (this.homingActive()) {
            this.steerTowardLockedTarget();
        }
        super.tick();
    }

    /** 每 tick 将速度方向向锁定目标缓弯（保持当前速度大小，保留高抛重力弧线）。 */
    private void steerTowardLockedTarget() {
        Entity target = this.level().getEntity(this.getLockTargetId());
        if (target == null || !target.isAlive()) {
            return;
        }
        Vec3 aim = target.getBoundingBox().getCenter().subtract(this.position());
        Vec3 current = this.getDeltaMovement();
        double speed = current.length();
        if (aim.lengthSqr() < 1.0E-4D || speed < 1.0E-4D) {
            return;
        }
        double turn = TensoraProfile.LUANLUAN_HOMING_TURN;
        Vec3 blended = current.scale(1.0D / speed).scale(1.0D - turn)
                .add(aim.normalize().scale(turn));
        if (blended.lengthSqr() < 1.0E-8D) {
            return;
        }
        this.setDeltaMovement(blended.normalize().scale(speed));
    }

    @Override
    protected Item getDefaultItem() {
        return ModItems.TENSORA_LUANLUAN.get();
    }

    public void setDamage(float damage) {
        this.damage = Math.max(0.0F, damage);
    }

    public void setDropItemOnHit(boolean dropItemOnHit) {
        this.dropItemOnHit = dropItemOnHit;
    }

    @Override
    public void handleEntityEvent(byte status) {
        if (status == 3) {
            ItemStack stack = this.getItem();
            ItemParticleOption particle = new ItemParticleOption(
                    ParticleTypes.ITEM,
                    stack.isEmpty() ? new ItemStack(this.getDefaultItem()) : stack
            );
            for (int i = 0; i < 8; i++) {
                this.level().addParticle(particle, this.getX(), this.getY(), this.getZ(), 0.0D, 0.0D, 0.0D);
            }
            for (int i = 0; i < 4; i++) {
                this.level().addParticle(ParticleTypes.CRIT, this.getX(), this.getY(), this.getZ(), 0.0D, 0.0D, 0.0D);
            }
            return;
        }
        super.handleEntityEvent(status);
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        Entity target = result.getEntity();
        if (target.hurt(this.damageSources().thrown(this, this.getOwner()), this.damage)
                && this.getOwner() instanceof ServerPlayer serverPlayer
                && this.getItem().is(ModItems.TENSORA_LUANLUAN.get())) {
            ModAdvancementTracker.trigger(serverPlayer, ModAdvancementIds.TENSORA_LUANLUAN_HIT);
        }
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (!this.level().isClientSide) {
            if (this.dropItemOnHit) {
                ItemStack drop = this.getItem();
                if (!drop.isEmpty()) {
                    this.spawnAtLocation(drop.copy());
                }
            }
            this.level().playSound(
                    null,
                    this.getX(),
                    this.getY(),
                    this.getZ(),
                    SoundEvents.ARROW_HIT,
                    SoundSource.NEUTRAL,
                    0.65F,
                    1.2F
            );
            this.level().broadcastEntityEvent(this, (byte) 3);
            this.discard();
        }
    }
}
