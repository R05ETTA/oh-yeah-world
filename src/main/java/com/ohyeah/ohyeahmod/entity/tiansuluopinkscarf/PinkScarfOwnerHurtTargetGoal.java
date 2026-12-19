package com.ohyeah.ohyeahmod.entity.tiansuluopinkscarf;

import com.ohyeah.ohyeahmod.advancement.ModAdvancementIds;
import com.ohyeah.ohyeahmod.advancement.ModAdvancementTracker;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtTargetGoal;

/** 将主人最近直接攻击的目标交给粉围巾自己的远程反击链。 */
public final class PinkScarfOwnerHurtTargetGoal extends OwnerHurtTargetGoal {
    private final TiansuluoPinkScarfEntity pinkScarf;

    public PinkScarfOwnerHurtTargetGoal(TiansuluoPinkScarfEntity pinkScarf) {
        super(pinkScarf);
        this.pinkScarf = pinkScarf;
    }

    @Override
    public boolean canUse() {
        if (this.pinkScarf.isRiddenByOwner()
                || this.pinkScarf.isRetaliating()
                || !super.canUse()) {
            return false;
        }
        LivingEntity owner = this.pinkScarf.getOwner();
        return owner != null && this.pinkScarf.canRetaliateAgainst(owner.getLastHurtMob());
    }

    @Override
    public void start() {
        super.start();
        LivingEntity target = this.pinkScarf.getTarget();
        if (target != null) {
            this.pinkScarf.beginOwnerRetaliation(target);
            if (this.pinkScarf.getOwner() instanceof ServerPlayer owner) {
                ModAdvancementTracker.award(owner, ModAdvancementIds.OWNER_COMBAT);
            }
        }
    }
}
