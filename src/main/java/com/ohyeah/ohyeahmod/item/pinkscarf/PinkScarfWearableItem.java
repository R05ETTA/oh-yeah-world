package com.ohyeah.ohyeahmod.item.pinkscarf;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/** 区肠围巾；底层占头部槽，外形由独立玩家渲染层绘制。 */
public final class PinkScarfWearableItem extends ArmorItem {
    public PinkScarfWearableItem(Holder<ArmorMaterial> material, Item.Properties properties) {
        super(material, ArmorItem.Type.HELMET, properties);
    }

    static boolean isActive(ItemStack stack) {
        return stack.getItem() instanceof PinkScarfWearableItem
                && stack.getMaxDamage() - stack.getDamageValue() > PinkScarfWearableProfile.DORMANT_REMAINING_DURABILITY;
    }

    static boolean isDormant(ItemStack stack) {
        return stack.getItem() instanceof PinkScarfWearableItem && !isActive(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        String id = this.getDescriptionId();
        tooltip.add(Component.translatable(id + ".desc").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
        tooltip.add(Component.translatable(id + ".warmth").withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.translatable(id + ".wear").withStyle(ChatFormatting.DARK_GRAY));
        if (isDormant(stack)) {
            tooltip.add(Component.translatable(id + ".dormant").withStyle(ChatFormatting.RED));
        }
    }
}
