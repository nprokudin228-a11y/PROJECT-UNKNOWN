package com.unknown.projectunknown.client;

import com.unknown.projectunknown.ProjectUnknown;
import com.unknown.projectunknown.registry.ModEntities;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.io.IOException;

@Mod.EventBusSubscriber(modid = ProjectUnknown.MODID, value = Dist.CLIENT)
public final class WorldPerceptionHandler {
    private static final ResourceLocation EFFECT =
            new ResourceLocation(ProjectUnknown.MODID, "shaders/post/world_perception.json");
    private static boolean active;

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) {
            disable(mc);
            return;
        }

        double rangeSqr = 32.0D * 32.0D;
        boolean threatened = mc.level.entitiesForRendering().stream()
                .anyMatch(entity -> entity.getType() == ModEntities.CREATURE.get()
                        && entity.distanceToSqr(mc.player) <= rangeSqr);

        if (threatened && !active) {
            try {
                mc.gameRenderer.loadEffect(EFFECT);
                active = true;
            } catch (IOException | RuntimeException exception) {
                ProjectUnknown.LOGGER.error("Could not load the world perception shader", exception);
            }
        } else if (!threatened && active) {
            disable(mc);
        }
    }

    private static void disable(Minecraft mc) {
        if (!active) return;
        mc.gameRenderer.shutdownEffect();
        active = false;
    }
}
