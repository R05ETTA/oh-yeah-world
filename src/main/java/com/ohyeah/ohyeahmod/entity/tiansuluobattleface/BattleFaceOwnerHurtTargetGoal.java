package com.ohyeah.ohyeahmod.entity.tiansuluobattleface;

import com.ohyeah.ohyeahmod.advancement.ModAdvancementIds;
import com.ohyeah.ohyeahmod.advancement.ModAdvancementTracker;
import com.ohyeah.ohyeahmod.entity.tiansuluo.RetaliationTargets;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtTargetGoal;

/** 将主人最近直接攻击的目标交给战颜自己的扑击反击链。 */
public final class BattleFaceOwnerHurtTargetGoal extends OwnerHurtTargetGoal {
    private final TiansuluoBattleFaceEntity battleFace;

    public BattleFaceOwnerHurtTargetGoal(TiansuluoBattleFaceEntity battleFace) {
        super(battleFace);
        this.battleFace = battleFace;
    }

    @Override
    public boolean canUse() {
        if (this.battleFace.state().getRetaliationTicksRemaining() > 0 || !super.canUse()) {
            return false;
        }
        LivingEntity owner = this.battleFace.getOwner();
        return owner != null && RetaliationTargets.canTarget(this.battleFace, owner.getLastHurtMob());
    }

    @Override
    public void start() {
        super.start();
        LivingEntity target = this.battleFace.getTarget();
        if (target != null) {
            this.battleFace.beginOwnerRetaliation(target);
            if (this.battleFace.getOwner() instanceof ServerPlayer owner) {
                ModAdvancementTracker.award(owner, ModAdvancementIds.OWNER_COMBAT);
            }
        }
    }
}
