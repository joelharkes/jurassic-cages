package com.jurassiccages.entity;

import com.jurassiccages.Balance;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.Holder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;

import java.util.List;

/**
 * The Spinosaurus: the biggest hunter, with a sail on its back. Lives by rivers and in swamps.
 * It walks on land and under water: it sinks and walks along the bottom (it never drowns), and swims up
 * to get you if you are above it. It attacks any player it sees.
 * Lives outside in the daytime like the T-Rex and does not despawn.
 */
public class Spinosaurus extends Monster {
	public Spinosaurus(EntityType<? extends Spinosaurus> type, Level level) {
		super(type, level);
		this.xpReward = 40;
		// Water is no problem: it likes walking through it as much as on land.
		this.setPathfindingMalus(PathType.WATER, 0.0F);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Monster.createMonsterAttributes()
				.add(Attributes.MAX_HEALTH, Balance.SPINOSAURUS_HEALTH)
				.add(Attributes.ATTACK_DAMAGE, Balance.SPINOSAURUS_ATTACK_DAMAGE)
				.add(Attributes.ATTACK_KNOCKBACK, 1.0)
				.add(Attributes.MOVEMENT_SPEED, Balance.SPINOSAURUS_SPEED)
				.add(Attributes.WATER_MOVEMENT_EFFICIENCY, 1.0) // swims as fast as it walks
				.add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
				.add(Attributes.FOLLOW_RANGE, Balance.SPINOSAURUS_FOLLOW_RANGE)
				.add(Attributes.STEP_HEIGHT, 1.5);
	}

	@Override
	protected void registerGoals() {
		// No FloatGoal: it doesn't bob on top of the water, it sinks and walks on the bottom.
		this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, true));
		// Wanders on land and in the water.
		this.goalSelector.addGoal(5, new RandomStrollGoal(this, 0.8));
		this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 12.0F));
		this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
	}

	/**
	 * Mobs "jump" in water to stay on top. The Spinosaurus only does that when its target is above it
	 * (it swims up to get you); otherwise it stays on the bottom.
	 */
	@Override
	protected void jumpInLiquid(List<Holder<Fluid>> fluids) {
		LivingEntity target = this.getTarget();
		if (target != null && target.getY() > this.getY() + Balance.SPINOSAURUS_SWIM_UP_WHEN_BELOW) {
			super.jumpInLiquid(fluids);
		}
	}

	/** Not swimming up: it sinks a bit faster than normal, so it gets to the bottom quickly. */
	@Override
	public void aiStep() {
		super.aiStep();
		LivingEntity target = this.getTarget();
		boolean chasingUp = target != null && target.getY() > this.getY() + Balance.SPINOSAURUS_SWIM_UP_WHEN_BELOW;
		if (this.isInWater() && !chasingUp && !this.onGround()) {
			this.setDeltaMovement(this.getDeltaMovement().add(0.0, -Balance.SPINOSAURUS_SINK_SPEED, 0.0));
		} else if (this.isInWater() && chasingUp) {
			this.setDeltaMovement(this.getDeltaMovement().add(0.0, Balance.SPINOSAURUS_SWIM_UP_SPEED, 0.0));
		}
	}

	@Override
	public boolean canBreatheUnderwater() {
		return true;
	}

	@Override
	public boolean doHurtTarget(ServerLevel level, Entity target) {
		boolean hit = super.doHurtTarget(level, target);
		if (hit) {
			this.playSound(SoundEvents.EVOKER_FANGS_ATTACK, 1.5F, 0.7F);
		}
		return hit;
	}

	// Monsters normally like dark places. The Spinosaurus doesn't care.
	@Override
	public float getWalkTargetValue(BlockPos pos, LevelReader level) {
		return 0.0F;
	}

	// It lives in the world like an animal, so it stays when you walk away.
	@Override
	public boolean removeWhenFarAway(double distanceSquared) {
		return false;
	}

	// Polar bear roars, very deep.
	@Override
	protected SoundEvent getAmbientSound() {
		return SoundEvents.POLAR_BEAR_WARNING;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.POLAR_BEAR_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.POLAR_BEAR_DEATH;
	}

	@Override
	protected void playStepSound(BlockPos pos, BlockState state) {
		this.playSound(SoundEvents.RAVAGER_STEP, 0.7F, 0.6F);
	}

	@Override
	public float getVoicePitch() {
		return super.getVoicePitch() * 0.5F;
	}

	@Override
	public int getAmbientSoundInterval() {
		return 220;
	}
}
