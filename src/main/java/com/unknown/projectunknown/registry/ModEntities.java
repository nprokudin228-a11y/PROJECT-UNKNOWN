package com.unknown.projectunknown.registry;

import com.unknown.projectunknown.ProjectUnknown;
import com.unknown.projectunknown.entity.CreatureEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, ProjectUnknown.MODID);

    public static final RegistryObject<EntityType<CreatureEntity>> CREATURE =
            ENTITY_TYPES.register("creature", () -> EntityType.Builder
                    .of(CreatureEntity::new, MobCategory.MONSTER)
                    .sized(0.85F, 2.35F)
                    .clientTrackingRange(12)
                    .build("projectunknown:creature"));

    private ModEntities() {}
}
