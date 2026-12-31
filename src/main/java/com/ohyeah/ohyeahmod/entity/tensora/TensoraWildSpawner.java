package com.ohyeah.ohyeahmod.entity.tensora;

import com.ohyeah.ohyeahmod.OhYeah;
import com.ohyeah.ohyeahmod.registry.ModEntityTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.level.GameRules;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;

import java.util.List;

/**
 * 野生天素罗群落的持续补充刷新。
 *
 * <p>原版被动生物只在区块生成时集中生成，已有存档和常驻区块几乎看不到新群落。
 * 这里在服务端周期检查玩家周围：位于可生成群系、附近没有天素罗群落且数量未达上限时，
 * 在 18–42 格内的草地表面放置一个自然群落种子，由实体的群落逻辑展开 3–7 只成员。</p>
 */
public final class TensoraWildSpawner {
    public static final TagKey<Biome> SPAWN_BIOME_TAG = TagKey.create(
            Registries.BIOME,
            ResourceLocation.fromNamespaceAndPath(OhYeah.MODID, "has_spawn_tensora")
    );
    private static final int MIN_DISTANCE = 18;
    private static final int MAX_DISTANCE = 42;
    private static final int NEARBY_HERD_RADIUS = 24;
    private static final int NEARBY_TOTAL_RADIUS = 64;
    private static final int MAX_NEARBY_TENSORA = 24;
    private static final int SPAWN_ATTEMPTS = 10;

    private TensoraWildSpawner() {
    }

    public static boolean trySpawnAround(ServerLevel level, ServerPlayer player) {
        if (player == null || !player.isAlive() || player.isSpectator()) {
            return false;
        }
        if (!level.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING)) {
            return false;
        }
        BlockPos center = player.blockPosition();
        if (!level.getBiome(center).is(SPAWN_BIOME_TAG)) {
            return false;
        }
        AABB totalArea = player.getBoundingBox().inflate(NEARBY_TOTAL_RADIUS);
        List<TensoraEntity> nearby = level.getEntitiesOfClass(
                TensoraEntity.class,
                totalArea,
                TensoraEntity::isAlive
        );
        if (nearby.size() >= MAX_NEARBY_TENSORA) {
            return false;
        }
        double herdRadiusSqr = NEARBY_HERD_RADIUS * NEARBY_HERD_RADIUS;
        if (nearby.stream().anyMatch(entity -> entity.distanceToSqr(player) <= herdRadiusSqr)) {
            return false;
        }
        RandomSource random = level.getRandom();
        for (int attempt = 0; attempt < SPAWN_ATTEMPTS; attempt++) {
            double angle = random.nextDouble() * Math.PI * 2.0D;
            int distance = MIN_DISTANCE + random.nextInt(MAX_DISTANCE - MIN_DISTANCE + 1);
            BlockPos base = center.offset(
                    (int) Math.round(Math.cos(angle) * distance),
                    0,
                    (int) Math.round(Math.sin(angle) * distance)
            );
            if (!level.hasChunkAt(base)) {
                continue;
            }
            BlockPos surface = level.getHeightmapPos(
                    Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    base
            );
            if (surface.distSqr(center) < (double) (MIN_DISTANCE * MIN_DISTANCE)) {
                continue;
            }
            if (!level.getBiome(surface).is(SPAWN_BIOME_TAG)) {
                continue;
            }
            if (!TensoraEntity.canSpawn(
                    ModEntityTypes.TENSORA.get(),
                    level,
                    MobSpawnType.NATURAL,
                    surface,
                    random
            )) {
                continue;
            }
            return spawnSeed(level, surface, random);
        }
        return false;
    }

    /** 在指定位置生成一个自然群落种子；种子的首个服务端 tick 会展开 3–7 只群落成员。 */
    public static boolean spawnHerdAt(ServerLevel level, BlockPos pos) {
        return spawnSeed(level, pos, level.getRandom());
    }

    private static boolean spawnSeed(ServerLevel level, BlockPos pos, RandomSource random) {
        TensoraEntity seed = ModEntityTypes.TENSORA.get().create(level);
        if (seed == null) {
            return false;
        }
        seed.moveTo(
                pos.getX() + 0.5D,
                pos.getY(),
                pos.getZ() + 0.5D,
                random.nextFloat() * 360.0F,
                0.0F
        );
        seed.finalizeSpawn(
                level,
                level.getCurrentDifficultyAt(pos),
                MobSpawnType.NATURAL,
                null
        );
        if (!level.addFreshEntity(seed)) {
            seed.discard();
            return false;
        }
        return true;
    }
}
