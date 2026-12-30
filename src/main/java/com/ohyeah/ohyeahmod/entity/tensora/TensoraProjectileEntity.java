package com.ohyeah.ohyeahmod.entity.tensora;

import com.ohyeah.ohyeahmod.advancement.ModAdvancementIds;
import com.ohyeah.ohyeahmod.advancement.ModAdvancementTracker;
import com.ohyeah.ohyeahmod.registry.ModEntityTypes;
import com.ohyeah.ohyeahmod.registry.ModItems;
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

/** 新天素罗的投射物：栾栾喷射与叼物/方块投掷共用。 */
public class TensoraProjectileEntity extends ThrowableItemProjectile {
    private float damage = 2.0F;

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
    protected Item getDefaultItem() {
        return ModItems.TENSORA_LUANLUAN.get();
    }

    public void setDamage(float damage) {
        this.damage = Math.max(0.0F, damage);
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
            ModAdvancementTracker.award(serverPlayer, ModAdvancementIds.TENSORA_LUANLUAN_HIT);
        }
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (!this.level().isClientSide) {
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
