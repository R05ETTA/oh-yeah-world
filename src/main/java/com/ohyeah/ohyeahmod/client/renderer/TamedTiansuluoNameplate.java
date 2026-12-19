package com.ohyeah.ohyeahmod.client.renderer;

import com.ohyeah.ohyeahmod.entity.tiansuluobattleface.TiansuluoBattleFaceEntity;
import com.ohyeah.ohyeahmod.entity.tiansuluopinkscarf.TiansuluoPinkScarfEntity;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;

import java.util.UUID;

/** 已驯化天素罗头顶名称牌的统一内容格式。 */
final class TamedTiansuluoNameplate {
    /** 未自定义命名时的暂用名池，依据设定中的形象、喜好和口癖取名。 */
    private static final String[] TEMP_NAMES = {
            "肥肥", "胖胖", "黄黄", "花花", "米米", "黑心棉", "掉棉", "补丁",
            "清仓", "绝版", "怕死鬼", "吞金兽", "拆家", "储备粮", "肥蛆", "肥区"
    };
    private static final String[] ORDINAL_SUFFIXES = {
            "", "二号", "三号", "四号", "五号", "六号", "七号", "八号", "九号", "十号"
    };
    private static final double DUPLICATE_SEARCH_RADIUS = 128.0D;

    private TamedTiansuluoNameplate() {
    }

    static Component content(TamableAnimal entity) {
        Component customName = entity.getCustomName();
        Component petName = customName != null
                ? customName
                : Component.literal(tempName(entity));
        LivingEntity owner = entity.getOwner();
        if (owner == null) {
            return petName;
        }
        return Component.empty()
                .append(owner.getName())
                .append(Component.literal(" 的 "))
                .append(petName);
    }

    private static String tempName(TamableAnimal entity) {
        UUID selfUuid = entity.getUUID();
        String baseName = baseTempName(selfUuid);
        LivingEntity owner = entity.getOwner();
        if (owner == null) {
            return baseName;
        }

        UUID ownerUuid = owner.getUUID();
        int rank = entity.level().getEntitiesOfClass(
                TamableAnimal.class,
                entity.getBoundingBox().inflate(DUPLICATE_SEARCH_RADIUS),
                other -> isTiansuluo(other)
                        && other.isAlive()
                        && other.isTame()
                        && ownerUuid.equals(other.getOwnerUUID())
                        && other.getCustomName() == null
                        && baseTempName(other.getUUID()).equals(baseName)
                        && other.getUUID().compareTo(selfUuid) < 0
        ).size();
        String suffix = rank < ORDINAL_SUFFIXES.length
                ? ORDINAL_SUFFIXES[rank]
                : (rank + 1) + "号";
        return baseName + suffix;
    }

    private static boolean isTiansuluo(TamableAnimal animal) {
        return animal instanceof TiansuluoPinkScarfEntity || animal instanceof TiansuluoBattleFaceEntity;
    }

    private static String baseTempName(UUID uuid) {
        return TEMP_NAMES[Math.floorMod(uuid.hashCode(), TEMP_NAMES.length)];
    }
}
