package com.unknown.projectunknown.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.OpenDoorGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class CreatureEntity extends PathfinderMob {
    private int attackSequenceDelay = 0;
    private int glassBreakCooldown = 0;
    private int watcherDuration = 0;
    private int huntTicks = 0;
    private Player huntedPlayer = null;
    private boolean huntStarted = false;

    public CreatureEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.xpReward = 0;
        if (this.getNavigation() instanceof GroundPathNavigation navigation) {
            navigation.setCanOpenDoors(true);
            navigation.setCanPassDoors(true);
        }
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 40.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.34D)
                .add(Attributes.ATTACK_DAMAGE, 7.0D)
                .add(Attributes.FOLLOW_RANGE, 64.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.35D);
    }

    public void setAttackSequenceDelay(int ticks) {
        this.attackSequenceDelay = Math.max(0, ticks);
        this.setNoAi(this.attackSequenceDelay > 0);
    }

    public void setWatcherDuration(int ticks) {
        this.watcherDuration = Math.max(1, ticks);
        this.setNoAi(true);
        this.setSilent(true);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.28D, true));
        this.goalSelector.addGoal(2, new OpenDoorGoal(this, true));
        this.goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, 0.9D));
        this.goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 32.0F));
        this.goalSelector.addGoal(5, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) return;

        // When badly wounded and actively hunting, the creature drops into its crawl stance.
        this.setShiftKeyDown(this.getTarget() != null && this.getHealth() <= this.getMaxHealth() * 0.5F);

        if (!this.huntStarted && this.getTarget() instanceof Player player) {
            this.huntStarted = true;
            this.huntedPlayer = player;
        }

        if (this.huntStarted) {
            // 40 seconds at 20 game ticks per second. Keep counting even if the player is temporarily lost.
            if (this.huntedPlayer != null && !this.huntedPlayer.isAlive()) {
                this.discard();
                return;
            }
            this.huntTicks++;
            if (this.huntTicks >= 800) {
                this.discard();
                return;
            }
        }

        if (this.watcherDuration > 0) {
            this.watcherDuration--;
            if (this.watcherDuration == 0) this.discard();
            return;
        }

        if (this.attackSequenceDelay > 0) {
            this.attackSequenceDelay--;
            if (this.attackSequenceDelay == 0) {
                this.setNoAi(false);
                if (this.getTarget() == null) {
                    Player nearest = this.level().getNearestPlayer(this, 96.0D);
                    if (nearest != null) this.setTarget(nearest);
                }
            }
        }

        if (this.horizontalCollision && this.onGround() && this.attackSequenceDelay == 0) {
            this.getJumpControl().jump();
        }

        if (this.glassBreakCooldown > 0) {
            this.glassBreakCooldown--;
        } else if (this.getTarget() != null && this.attackSequenceDelay == 0) {
            this.breakGlassInFront();
            this.glassBreakCooldown = 8;
        }
    }

    private void breakGlassInFront() {
        var target = this.getTarget();
        if (target == null) return;

        double dx = target.getX() - this.getX();
        double dy = target.getEyeY() - this.getEyeY();
        double dz = target.getZ() - this.getZ();
        double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (distance < 1.0D || distance > 5.0D) return;

        double stepX = dx / distance * 0.6D;
        double stepY = dy / distance * 0.6D;
        double stepZ = dz / distance * 0.6D;

        for (double d = 0.8D; d <= Math.min(distance, 4.8D); d += 0.6D) {
            BlockPos pos = BlockPos.containing(this.getX() + stepX * (d / 0.6D),
                    this.getEyeY() + stepY * (d / 0.6D),
                    this.getZ() + stepZ * (d / 0.6D));
            BlockState state = this.level().getBlockState(pos);
            if (state.is(Blocks.GLASS) || state.is(Blocks.GLASS_PANE)
                    || state.is(Blocks.TINTED_GLASS)
                    || state.getBlock() instanceof net.minecraft.world.level.block.StainedGlassBlock
                    || state.getBlock() instanceof net.minecraft.world.level.block.StainedGlassPaneBlock) {
                this.level().destroyBlock(pos, true, this);
                return;
            }
        }
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }
}
