package com.ohyeah.ohyeahmod.data;

import com.ohyeah.ohyeahmod.entity.tensora.TensoraNbt;
import com.ohyeah.ohyeahmod.registry.ModEntityTypes;
import com.ohyeah.ohyeahmod.registry.ModItems;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.NbtPredicate;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.EntityLootSubProvider;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemEntityPropertyCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;

import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;

/**
 * 战利品表数据生成器。
 */
public final class ModLootTableProvider {
    public static LootTableProvider create(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        return new LootTableProvider(output, Set.of(), List.of(
                new LootTableProvider.SubProviderEntry(ModEntityLoot::new, LootContextParamSets.ENTITY)
        ), registries);
    }

    public static class ModEntityLoot extends EntityLootSubProvider {
        protected ModEntityLoot(HolderLookup.Provider registries) {
            super(FeatureFlags.REGISTRY.allFlags(), registries);
        }

        @Override
        public void generate() {
            this.add(ModEntityTypes.TENSORA.get(), buildTensoraLoot());
        }

        private static LootTable.Builder buildTensoraLoot() {
            LootPool.Builder common = LootPool.lootPool().setRolls(ConstantValue.exactly(1.0F));
            common.add(LootItem.lootTableItem(ModItems.TENSORA_LUANLUAN.get())
                    .when(nbtCondition("luanluan")));
            common.add(LootItem.lootTableItem(ModItems.CHIPS.get())
                    .when(nbtCondition("egg"))
                    .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 2.0F))));
            common.add(LootItem.lootTableItem(ModItems.CHIPS.get())
                    .when(nbtCondition("tensora"))
                    .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 2.0F))));
            common.add(LootItem.lootTableItem(ModItems.CHIPS.get())
                    .when(nbtCondition("king"))
                    .apply(SetItemCountFunction.setCount(UniformGenerator.between(3.0F, 5.0F))));

            CompoundTag battleFaceTag = new CompoundTag();
            battleFaceTag.putString(TensoraNbt.FORM, "king");
            battleFaceTag.putInt(TensoraNbt.KING_VARIANT, 1);
            LootPool.Builder battleFace = LootPool.lootPool().setRolls(ConstantValue.exactly(1.0F));
            battleFace.add(LootItem.lootTableItem(ModItems.XIAMI_HUHU.get())
                    .when(nbtCondition(battleFaceTag)));

            CompoundTag scarfTag = new CompoundTag();
            scarfTag.putBoolean(TensoraNbt.SCARF, true);
            LootPool.Builder scarf = LootPool.lootPool().setRolls(ConstantValue.exactly(1.0F));
            scarf.add(LootItem.lootTableItem(ModItems.TENSORA_SCARF.get())
                    .when(nbtCondition(scarfTag)));

            return LootTable.lootTable()
                    .withPool(common)
                    .withPool(battleFace)
                    .withPool(scarf);
        }

        private static LootItemCondition.Builder nbtCondition(String form) {
            CompoundTag tag = new CompoundTag();
            tag.putString(TensoraNbt.FORM, form);
            return nbtCondition(tag);
        }

        private static LootItemCondition.Builder nbtCondition(CompoundTag tag) {
            return LootItemEntityPropertyCondition.hasProperties(
                    LootContext.EntityTarget.THIS,
                    EntityPredicate.Builder.entity().nbt(new NbtPredicate(tag))
            );
        }

        @Override
        protected Stream<EntityType<?>> getKnownEntityTypes() {
            return Stream.of(ModEntityTypes.TENSORA.get());
        }
    }
}
