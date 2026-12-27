package com.unknown.projectunknown;

import com.unknown.projectunknown.registry.ModEntities;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(ProjectUnknown.MODID)
public class ProjectUnknown {
    public static final String MODID = "projectunknown";

    public ProjectUnknown() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModEntities.ENTITY_TYPES.register(modBus);
        modBus.addListener(this::createAttributes);
        MinecraftForge.EVENT_BUS.register(new SpawnHandler());
        MinecraftForge.EVENT_BUS.register(new HorrorEventHandler());\n        MinecraftForge.EVENT_BUS.register(new AttackCommand());
    }

    private void createAttributes(EntityAttributeCreationEvent event) {
        event.put(ModEntities.CREATURE.get(), com.unknown.projectunknown.entity.CreatureEntity.createAttributes().build());
    }
}
