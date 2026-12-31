package com.ohyeah.ohyeahmod.registry;

import com.ohyeah.ohyeahmod.OhYeah;
import com.ohyeah.ohyeahmod.entity.tensora.TensoraEntity;
import com.ohyeah.ohyeahmod.entity.tensora.TensoraProjectileEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModEntityTypes {
    private static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(Registries.ENTITY_TYPE, OhYeah.MODID);

    /** 独立天素罗物种实体。 */
    public static final DeferredHolder<EntityType<?>, EntityType<TensoraEntity>> TENSORA = ENTITY_TYPES.register(
            "tensora",
            () -> EntityType.Builder.of(TensoraEntity::new, MobCategory.CREATURE)
                    .sized(1.0F, 1.6F)
                    .clientTrackingRange(10)
                    .build("tensora")
    );

    public static final DeferredHolder<EntityType<?>, EntityType<TensoraProjectileEntity>> TENSORA_PROJECTILE =
            ENTITY_TYPES.register(
                    "tensora_projectile",
                    () -> EntityType.Builder.<TensoraProjectileEntity>of(TensoraProjectileEntity::new, MobCategory.MISC)
                            .sized(0.25F, 0.25F)
                            .clientTrackingRange(4)
                            .updateInterval(10)
                            .build("tensora_projectile")
            );

    private ModEntityTypes() {
    }

    public static void register(IEventBus modEventBus) {
        ENTITY_TYPES.register(modEventBus);
        modEventBus.addListener(ModEntityTypes::onEntityAttributeCreation);
        modEventBus.addListener(ModEntityTypes::onSpawnPlacementRegister);
    }

    private static void onEntityAttributeCreation(EntityAttributeCreationEvent event) {
        event.put(TENSORA.get(), TensoraEntity.createAttributes().build());
    }

    private static void onSpawnPlacementRegister(RegisterSpawnPlacementsEvent event) {
        // NeoForge 1.21.1 的 Operation 仅有 AND/OR/REPLACE，且只有 REPLACE 允许同时指定 placementType 与 heightmap
        event.register(
                TENSORA.get(),
                SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                TensoraEntity::canSpawn,
                RegisterSpawnPlacementsEvent.Operation.REPLACE
        );
    }
}
