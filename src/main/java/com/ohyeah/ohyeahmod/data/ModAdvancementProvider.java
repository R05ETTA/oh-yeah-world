package com.ohyeah.ohyeahmod.data;

import com.ohyeah.ohyeahmod.advancement.ModAdvancementIds;
import com.ohyeah.ohyeahmod.registry.ModItems;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.advancements.critereon.ImpossibleTrigger;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.data.AdvancementProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import java.util.function.Consumer;

/** 生成新天素罗进度树。 */
public final class ModAdvancementProvider implements AdvancementProvider.AdvancementGenerator {
    private static final ResourceLocation BACKGROUND = ResourceLocation.withDefaultNamespace(
            "textures/gui/advancements/backgrounds/adventure.png"
    );

    @Override
    public void generate(
            HolderLookup.Provider registries,
            Consumer<AdvancementHolder> saver,
            ExistingFileHelper existingFileHelper
    ) {
        AdvancementHolder root = Advancement.Builder.advancement()
                .display(
                        ModItems.TENSORA_SPAWN_EGG.get(),
                        title(ModAdvancementIds.TENSORA_ROOT),
                        description(ModAdvancementIds.TENSORA_ROOT),
                        BACKGROUND,
                        AdvancementType.TASK,
                        true,
                        true,
                        false
                )
                .addCriterion("complete", impossible())
                .save(saver, ModAdvancementIds.id(ModAdvancementIds.TENSORA_ROOT), existingFileHelper);
        AdvancementHolder tame = saveTask(
                saver, existingFileHelper, root,
                ModAdvancementIds.TENSORA_TAME, ModItems.CHIPS.get()
        );
        saveTask(saver, existingFileHelper, root, ModAdvancementIds.TENSORA_FEED_GROW, ModItems.TENSORA_LUANLUAN.get());
        saveTask(saver, existingFileHelper, tame, ModAdvancementIds.TENSORA_BREED, ModItems.TENSORA_LUANLUAN.get());
        saveTask(saver, existingFileHelper, root, ModAdvancementIds.TENSORA_LUANLUAN_STORAGE, ModItems.TENSORA_LUANLUAN.get());
        saveTask(saver, existingFileHelper, root, ModAdvancementIds.TENSORA_SCARF_FORM, ModItems.TENSORA_SCARF.get());
        saveTask(saver, existingFileHelper, root, ModAdvancementIds.TENSORA_BEDSIDE_PAIR, Items.RED_BED);
        saveTask(saver, existingFileHelper, tame, ModAdvancementIds.TENSORA_FOOT_BALL, ModItems.TENSORA_FOOT_BALL.get());
        saveTask(saver, existingFileHelper, tame, ModAdvancementIds.TENSORA_DEFEAT_KING, ModItems.TENSORA_SPAWN_EGG.get());
        saveTask(saver, existingFileHelper, root, ModAdvancementIds.TENSORA_SHEAR_CAT_EARS, Items.SHEARS);
        saveTask(saver, existingFileHelper, root, ModAdvancementIds.TENSORA_SCARF_DROP, ModItems.TENSORA_SCARF.get());
        saveTask(saver, existingFileHelper, tame, ModAdvancementIds.TENSORA_RIDE, Items.SADDLE);
        saveTask(saver, existingFileHelper, tame, ModAdvancementIds.TENSORA_RAM_HIT, ModItems.TENSORA_SPAWN_EGG.get());
        saveTask(saver, existingFileHelper, tame, ModAdvancementIds.TENSORA_LUANLUAN_HIT, ModItems.TENSORA_LUANLUAN.get());
    }

    private static AdvancementHolder saveTask(
            Consumer<AdvancementHolder> saver,
            ExistingFileHelper existingFileHelper,
            AdvancementHolder parent,
            String id,
            ItemLike icon
    ) {
        return Advancement.Builder.advancement()
                .parent(parent)
                .display(
                        icon,
                        title(id),
                        description(id),
                        null,
                        AdvancementType.TASK,
                        true,
                        true,
                        false
                )
                .addCriterion("complete", impossible())
                .save(saver, ModAdvancementIds.id(id), existingFileHelper);
    }

    private static Component title(String id) {
        return Component.translatable("advancements." + com.ohyeah.ohyeahmod.OhYeah.MODID + "." + id + ".title");
    }

    private static Component description(String id) {
        return Component.translatable("advancements." + com.ohyeah.ohyeahmod.OhYeah.MODID + "." + id + ".description");
    }

    private static net.minecraft.advancements.Criterion<ImpossibleTrigger.TriggerInstance> impossible() {
        return CriteriaTriggers.IMPOSSIBLE.createCriterion(new ImpossibleTrigger.TriggerInstance());
    }
}
