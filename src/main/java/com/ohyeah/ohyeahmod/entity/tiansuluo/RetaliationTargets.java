package com.ohyeah.ohyeahmod.entity.tiansuluo;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/** 天素罗物种反击的友方过滤与有效目标判断。 */
public final class RetaliationTargets {
    private RetaliationTargets() {
    }

    public static boolean canTarget(TamableAnimal self, @Nullable LivingEntity target) {
        if (target == null || target == self || !target.isAlive() || target.isSpectator()) {
            return false;
        }
        if (self.isAlliedTo(target)) {
            return false;
        }
        UUID ownerUuid = self.getOwnerUUID();
        if (ownerUuid == null) {
            return true;
        }
        if (ownerUuid.equals(target.getUUID())) {
            return false;
        }
        return !(target instanceof TamableAnimal other && ownerUuid.equals(other.getOwnerUUID()));
    }
}
