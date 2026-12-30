package com.ohyeah.ohyeahmod.item;

import com.ohyeah.ohyeahmod.entity.tensora.TensoraEntity;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** 把掉落的脚球装回新天素罗。 */
public class TensoraFootBallItem extends Item {
    public TensoraFootBallItem() {
        super(new Item.Properties().stacksTo(16));
    }

    @Override
    public InteractionResult interactLivingEntity(
            ItemStack stack,
            Player player,
            LivingEntity target,
            InteractionHand hand
    ) {
        if (!(target instanceof TensoraEntity tensora)) {
            return InteractionResult.PASS;
        }
        boolean restored = false;
        if (tensora.hasNoFeet()) {
            tensora.setNoFeet(false);
            restored = true;
        } else if (tensora.isLeftFootHidden()) {
            tensora.setLeftFootHidden(false);
            restored = true;
        } else if (tensora.isRightFootHidden()) {
            tensora.setRightFootHidden(false);
            restored = true;
        }
        if (!restored) {
            return InteractionResult.PASS;
        }
        if (!player.level().isClientSide) {
            stack.shrink(1);
            player.level().playSound(
                    null,
                    tensora,
                    SoundEvents.ITEM_PICKUP,
                    SoundSource.PLAYERS,
                    0.8F,
                    1.0F
            );
        }
        return InteractionResult.sidedSuccess(player.level().isClientSide);
    }
}
