package com.ohyeah.ohyeahmod.item.pinkscarf;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.neoforged.neoforge.common.util.INBTSerializable;

/** 玩家首件区肠围巾保底。 */
public final class PinkScarfPlayerData implements INBTSerializable<CompoundTag> {
    private static final String TAG_ELIGIBLE_WILD_KILLS = "EligibleWildKills";
    private static final String TAG_FIRST_DROP_RESOLVED = "FirstDropResolved";

    private int eligibleWildKills;
    private boolean firstDropResolved;

    public int eligibleWildKills() {
        return this.eligibleWildKills;
    }

    public boolean firstDropResolved() {
        return this.firstDropResolved;
    }

    public void recordEligibleKill() {
        this.eligibleWildKills++;
    }

    public void resolveFirstDrop() {
        this.firstDropResolved = true;
        this.eligibleWildKills = 0;
    }

    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        CompoundTag tag = new CompoundTag();
        tag.putInt(TAG_ELIGIBLE_WILD_KILLS, this.eligibleWildKills);
        tag.putBoolean(TAG_FIRST_DROP_RESOLVED, this.firstDropResolved);
        return tag;
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag tag) {
        this.eligibleWildKills = tag.getInt(TAG_ELIGIBLE_WILD_KILLS);
        this.firstDropResolved = tag.getBoolean(TAG_FIRST_DROP_RESOLVED);
    }
}
