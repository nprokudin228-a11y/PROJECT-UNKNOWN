package com.unknown.projectunknown;

import com.unknown.projectunknown.registry.ModEntities;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.List;

public class SpawnHandler {
    private static final String NEXT_SPAWN = "projectunknown_next_spawn";

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;
        if (player.isCreative() || player.isSpectator() || player.isDeadOrDying()) return;
        if (!(player.level() instanceof ServerLevel level)) return;

        long now = level.getGameTime();
        if (!player.getPersistentData().contains(NEXT_SPAWN)) {
            player.getPersistentData().putLong(NEXT_SPAWN, now + 6000L);
            return;
        }
        if (now < player.getPersistentData().getLong(NEXT_SPAWN)) return;

        AABB nearby = player.getBoundingBox().inflate(64.0D);
        List<Entity> existing = level.getEntities(player, nearby,
                e -> e.getType() == ModEntities.CREATURE.get() && e.isAlive());
        if (!existing.isEmpty()) {
            player.getPersistentData().putLong(NEXT_SPAWN, now + 1200L);
            return;
        }

        for (int attempt = 0; attempt < 12; attempt++) {
            double angle = player.getRandom().nextDouble() * Math.PI * 2.0D;
            int radius = 13 + player.getRandom().nextInt(8);
            int x = player.blockPosition().getX() + (int)Math.round(Math.cos(angle) * radius);
            int z = player.blockPosition().getZ() + (int)Math.round(Math.sin(angle) * radius);
            int y = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            BlockPos pos = new BlockPos(x, y, z);
            if (!level.getBlockState(pos.below()).isSolid() || !level.getBlockState(pos).getCollisionShape(level, pos).isEmpty()) continue;

            var creature = ModEntities.CREATURE.get().create(level);
            if (creature == null) continue;
            creature.moveTo(x + 0.5D, y, z + 0.5D, player.getYRot(), 0.0F);
            if (!level.noCollision(creature)) {
                creature.discard();
                continue;
            }
            if (level.addFreshEntity(creature)) {
                player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 1200, 0, false, false, true));
                player.displayClientMessage(Component.literal("RUN").withStyle(ChatFormatting.RED, ChatFormatting.BOLD), true);
                player.getPersistentData().putLong(NEXT_SPAWN, now + 12000L);
                return;
            }
        }
        player.getPersistentData().putLong(NEXT_SPAWN, now + 1200L);
    }
}
