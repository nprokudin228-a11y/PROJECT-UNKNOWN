package com.unknown.projectunknown;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class HorrorEventHandler {
    private static final String NEXT_EVENT = "projectunknown_next_event";

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;
        if (player.isCreative() || player.isSpectator() || player.isDeadOrDying()) return;

        long now = player.level().getGameTime();
        if (now < player.getPersistentData().getLong(NEXT_EVENT)) return;
        player.getPersistentData().putLong(NEXT_EVENT, now + 600 + player.getRandom().nextInt(600));

        // Keep events occasional, not constantly disruptive.
        if (player.getRandom().nextInt(4) != 0) return;
        switch (player.getRandom().nextInt(6)) {
            case 0 -> openNearbyDoor(player);
            case 1 -> applyEffect(player);
            case 2 -> breakNearbyBed(player);
            case 3 -> falseMessage(player);
            case 4 -> flickerVision(player);
            case 5 -> strangeParticles(player);
        }
    }

    private void openNearbyDoor(ServerPlayer player) {
        BlockPos origin = player.blockPosition();
        for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-7, -2, -7), origin.offset(7, 2, 7))) {
            BlockState state = player.level().getBlockState(pos);
            if (state.getBlock() instanceof DoorBlock && state.hasProperty(DoorBlock.OPEN)) {
                player.level().setBlock(pos, state.setValue(DoorBlock.OPEN, !state.getValue(DoorBlock.OPEN)), 10);
                player.displayClientMessage(Component.literal("...").withStyle(ChatFormatting.DARK_GRAY), true);
                return;
            }
        }
        player.displayClientMessage(Component.literal("SOMETHING IS MOVING").withStyle(ChatFormatting.DARK_RED), true);
    }

    private void applyEffect(ServerPlayer player) {
        switch (player.getRandom().nextInt(3)) {
            case 0 -> player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 80, 0, false, false, true));
            case 1 -> player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 160, 0, false, false, true));
            default -> player.addEffect(new MobEffectInstance(MobEffects.POISON, 60, 0, false, false, true));
        }
    }

    private void breakNearbyBed(ServerPlayer player) {
        BlockPos origin = player.blockPosition();
        for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-8, -3, -8), origin.offset(8, 3, 8))) {
            if (player.level().getBlockState(pos).is(BlockTags.BEDS)) {
                player.level().destroyBlock(pos, false);
                BlockPos other = pos.above();
                if (player.level().getBlockState(other).is(BlockTags.BEDS)) player.level().destroyBlock(other, false);
                player.displayClientMessage(Component.literal("YOUR REST IS OVER").withStyle(ChatFormatting.DARK_RED), true);
                return;
            }
        }
        player.displayClientMessage(Component.literal("YOU ARE NOT SAFE HERE").withStyle(ChatFormatting.DARK_RED), true);
    }

    private void falseMessage(ServerPlayer player) {
        String[] lines = {"DON'T LOOK BACK", "IT IS HERE", "I CAN SEE YOU", "WAKE UP"};
        String line = lines[player.getRandom().nextInt(lines.length)];
        player.displayClientMessage(Component.literal(line).withStyle(ChatFormatting.RED, ChatFormatting.BOLD), false);
    }

    private void flickerVision(ServerPlayer player) {
        player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 50, 0, false, false, true));
    }

    private void strangeParticles(ServerPlayer player) {
        var level = player.serverLevel();
        level.sendParticles(ParticleTypes.SMOKE, player.getX(), player.getY() + 1.0D, player.getZ(),
                18, 2.5D, 1.0D, 2.5D, 0.01D);
        player.displayClientMessage(Component.literal("...").withStyle(ChatFormatting.DARK_GRAY), true);
    }
}
