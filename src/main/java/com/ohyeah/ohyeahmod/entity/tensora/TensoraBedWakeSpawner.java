package com.ohyeah.ohyeahmod.entity.tensora;

import com.ohyeah.ohyeahmod.advancement.ModAdvancementIds;
import com.ohyeah.ohyeahmod.advancement.ModAdvancementTracker;
import com.ohyeah.ohyeahmod.registry.ModEntityTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * 新天素罗的睡醒彩蛋：自然睡醒时，床边会出现一小家野生天素罗。
 *
 * <p>条件：床位仍是床、16 格内没有存活的任何阶段天素罗、床边存在安全落脚点。
 * 生成 1 只围巾形态的成年 TENSORA + 1 只小小 EGG（EGG 没有围巾，使用普通语音），全部脚球完整、非 KING；
 * 醒来后由围巾成年体播放一次“你是谁啊”。16 格内已有天素罗时不会重复触发。</p>
 */
public final class TensoraBedWakeSpawner {
    private static final int NEARBY_RADIUS = 16;
    private static final int SEARCH_RADIUS = 4;
    private static final int REQUIRED_SPOTS = 2;

    private TensoraBedWakeSpawner() {
    }

    public static void trySpawnAfterWake(ServerPlayer player, BlockPos bedPos) {
        if (player == null || bedPos == null) {
            return;
        }
        ServerLevel level = player.serverLevel();
        if (!(level.getBlockState(bedPos).getBlock() instanceof BedBlock)) {
            return;
        }
        AABB nearbyArea = new AABB(bedPos).inflate(NEARBY_RADIUS);
        if (!level.getEntitiesOfClass(TensoraEntity.class, nearbyArea, TensoraEntity::isAlive).isEmpty()) {
            return;
        }
        List<BlockPos> spots = findSpawnPositions(level, bedPos, SEARCH_RADIUS, REQUIRED_SPOTS);
        if (spots.size() < REQUIRED_SPOTS) {
            return;
        }
        TensoraForm[] forms = {TensoraForm.TENSORA, TensoraForm.EGG};
        boolean spawnedAny = false;
        for (int i = 0; i < forms.length; i++) {
            TensoraForm form = forms[i];
            BlockPos pos = spots.get(i);
            TensoraEntity member = ModEntityTypes.TENSORA.get().create(level);
            if (member == null) {
                continue;
            }
            Vec3 spawnPos = Vec3.atBottomCenterOf(pos);
            member.moveTo(
                    spawnPos.x,
                    spawnPos.y,
                    spawnPos.z,
                    level.getRandom().nextFloat() * 360.0F,
                    0.0F
            );
            member.setForm(form);
            member.finalizeSpawn(
                    level,
                    level.getCurrentDifficultyAt(pos),
                    MobSpawnType.EVENT,
                    null
            );
            member.setForm(form);
            TensoraEntity.configureWildMember(member, i + 1, level.getRandom(), i == 0);
            if (form == TensoraForm.TENSORA) {
                member.setScarf(true);
            } else {
                member.setScarf(false);
                member.setSitting(true);
            }
            if (!level.addFreshEntity(member)) {
                member.discard();
            } else {
                spawnedAny = true;
                if (form == TensoraForm.TENSORA) {
                    member.requestWakeGreeting();
                } else {
                    member.silencePlayerNotice();
                }
            }
        }
        if (spawnedAny) {
            ModAdvancementTracker.trigger(player, ModAdvancementIds.TENSORA_ROOT);
            ModAdvancementTracker.trigger(player, ModAdvancementIds.TENSORA_SCARF_FORM);
            ModAdvancementTracker.trigger(player, ModAdvancementIds.TENSORA_BEDSIDE_PAIR);
        }
    }

    private static List<BlockPos> findSpawnPositions(ServerLevel level, BlockPos bedPos, int radius, int needed) {
        List<BlockPos> positions = new ArrayList<>();
        BlockPos.MutableBlockPos mutable = new BlockPos.MutableBlockPos();
        for (int distance = 1; distance <= radius && positions.size() < needed; distance++) {
            for (int dx = -distance; dx <= distance && positions.size() < needed; dx++) {
                for (int dz = -distance; dz <= distance && positions.size() < needed; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != distance) {
                        continue;
                    }
                    for (int dy = 0; dy >= -2; dy--) {
                        mutable.set(bedPos.getX() + dx, bedPos.getY() + dy, bedPos.getZ() + dz);
                        if (!isSafeSpawnPos(level, mutable, bedPos)) {
                            continue;
                        }
                        BlockPos candidate = mutable.immutable();
                        if (!positions.contains(candidate)) {
                            positions.add(candidate);
                            break;
                        }
                    }
                }
            }
        }
        return positions;
    }

    private static boolean isSafeSpawnPos(ServerLevel level, BlockPos pos, BlockPos bedPos) {
        return level.isEmptyBlock(pos)
                && level.isEmptyBlock(pos.above())
                && level.getBlockState(pos.below()).blocksMotion()
                && level.getBlockState(pos.below()).getFluidState().isEmpty()
                && pos.distSqr(bedPos) > 1.0D;
    }
}
