package com.unknown.projectunknown;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.unknown.projectunknown.entity.CreatureEntity;
import com.unknown.projectunknown.registry.ModEntities;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public final class AttackCommand {
    @SubscribeEvent
    public void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("GRT")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("Attach")
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(context -> launch(context.getSource().getPlayerOrException(),
                                        EntityArgument.getPlayer(context, "player"))))));
    }

    private int launch(ServerPlayer executor, ServerPlayer target) {
        var level = target.serverLevel();
        var look = target.getLookAngle();
        var horizontal = look.multiply(1.0D, 0.0D, 1.0D);
        if (horizontal.lengthSqr() < 1.0E-6D) horizontal = target.getForward();
        horizontal = horizontal.normalize();

        double x = target.getX() + horizontal.x * 50.0D;
        double z = target.getZ() + horizontal.z * 50.0D;
        BlockPos ground = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, BlockPos.containing(x, target.getY(), z));

        CreatureEntity creature = ModEntities.CREATURE.get().create(level);
        if (creature == null) {
            executor.sendSystemMessage(Component.literal("Не удалось создать монстра.").withStyle(ChatFormatting.RED));
            return 0;
        }

        creature.moveTo(x, ground.getY(), z, target.getYRot() + 180.0F, 0.0F);
        creature.setTarget(target);
        creature.setAttackSequenceDelay(120);
        var speed = creature.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null) speed.setBaseValue(0.20D);
        level.addFreshEntity(creature);

        target.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                net.minecraft.world.effect.MobEffects.BLINDNESS, 100, 0, false, false, true));
        target.connection.send(new ClientboundSetTitlesAnimationPacket(5, 80, 10));
        target.connection.send(new ClientboundSetTitleTextPacket(
                Component.literal("RUUUUUN").withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD)));

        executor.sendSystemMessage(Component.literal("Атака запущена на игроке " + target.getGameProfile().getName() + ".")
                .withStyle(ChatFormatting.DARK_RED));
        return 1;
    }
}
