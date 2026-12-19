package com.ohyeah.ohyeahmod.entity.tiansuluo;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

/** 反击触发、扑击命中与落地的公共反馈。 */
public final class RetaliationFeedback {
    private RetaliationFeedback() {
    }

    public static void spawnAnger(Level level, LivingEntity entity, int count) {
        if (level instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(
                    ParticleTypes.ANGRY_VILLAGER,
                    entity.getX(),
                    entity.getY() + entity.getBbHeight() * 0.9D,
                    entity.getZ(),
                    count,
                    0.25D,
                    0.2D,
                    0.25D,
                    0.0D
            );
        }
    }

    public static void spawnShotMuzzle(Level level, double x, double y, double z) {
        if (level instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.CRIT, x, y, z, 3, 0.05D, 0.05D, 0.05D, 0.05D);
        }
    }

    public static void spawnImpact(Level level, LivingEntity target) {
        if (level instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(
                    ParticleTypes.CRIT,
                    target.getX(),
                    target.getY() + target.getBbHeight() * 0.5D,
                    target.getZ(),
                    10,
                    0.3D,
                    0.3D,
                    0.3D,
                    0.1D
            );
            serverLevel.playSound(
                    null,
                    target.getX(),
                    target.getY(),
                    target.getZ(),
                    SoundEvents.PLAYER_ATTACK_STRONG,
                    SoundSource.NEUTRAL,
                    0.75F,
                    1.0F
            );
        }
    }

    public static void spawnLaunchDust(Level level, LivingEntity entity) {
        if (level instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(
                    ParticleTypes.CLOUD,
                    entity.getX(),
                    entity.getY() + 0.1D,
                    entity.getZ(),
                    5,
                    0.2D,
                    0.05D,
                    0.2D,
                    0.02D
            );
        }
    }

    public static void spawnLandingDust(Level level, LivingEntity entity) {
        if (level instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(
                    ParticleTypes.CLOUD,
                    entity.getX(),
                    entity.getY() + 0.1D,
                    entity.getZ(),
                    4,
                    0.18D,
                    0.04D,
                    0.18D,
                    0.02D
            );
            serverLevel.playSound(
                    null,
                    entity.getX(),
                    entity.getY(),
                    entity.getZ(),
                    SoundEvents.PLAYER_ATTACK_WEAK,
                    SoundSource.NEUTRAL,
                    0.45F,
                    0.9F
            );
        }
    }
}
