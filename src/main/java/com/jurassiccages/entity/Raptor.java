package com.jurassiccages.entity;

import com.jurassiccages.Balance;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LeapAtTargetGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.animal.chicken.ChickenSoundVariants;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A Raptor: small, very fast and weak, but it hunts in packs. It chases any player it sees and leaps at
 * them from a few blocks away. Lives outside in the daytime like the T-Rex and does not despawn.
 */
public class Raptor extends Monster {
	public Raptor(EntityType<? extends Raptor> type, Level level) {
		super(type, level);
		this.xpReward = 5;
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Monster.createMonsterAttributes()
				.add(Attributes.MAX_HEALTH, Balance.RAPTOR_HEALTH)
				.add(Attributes.ATTACK_DAMAGE, Balance.RAPTOR_ATTACK_DAMAGE)
				.add(Attributes.MOVEMENT_SPEED, Balance.RAPTOR_SPEED)
				.add(Attributes.FOLLOW_RANGE, Balance.RAPTOR_FOLLOW_RANGE);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(2, new LeapAtTargetGoal(this, Balance.RAPTOR_LEAP_HEIGHT));
		this.goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.0, true));
		this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.6));
		this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 10.0F));
		this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
		// Hit one, and the rest of the pack comes too.
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
	}

	@Override
	public boolean doHurtTarget(ServerLevel level, Entity target) {
		boolean hit = super.doHurtTarget(level, target);
		if (hit) {
			this.playSound(SoundEvents.FOX_BITE, 1.0F, 0.8F);
		}
		return hit;
	}

	// Monsters normally like dark places. The Raptor doesn't care.
	@Override
	public float getWalkTargetValue(BlockPos pos, LevelReader level) {
		return 0.0F;
	}

	// It lives in the world like an animal, so it stays when you walk away.
	@Override
	public boolean removeWhenFarAway(double distanceSquared) {
		return false;
	}

	// Fox sounds, a bit deeper: screeches and snaps.
	@Override
	protected SoundEvent getAmbientSound() {
		return this.isAggressive() ? SoundEvents.FOX_AGGRO : SoundEvents.FOX_SCREECH;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.FOX_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.FOX_DEATH;
	}

	@Override
	protected void playStepSound(BlockPos pos, BlockState state) {
		SoundEvents.CHICKEN_SOUNDS.get(ChickenSoundVariants.SoundSet.CLASSIC).adultSounds().stepSound()
				.ifPresent(sound -> this.playSound(sound.value(), 0.3F, 0.8F));
	}

	@Override
	public float getVoicePitch() {
		return super.getVoicePitch() * 0.8F;
	}

	@Override
	public int getAmbientSoundInterval() {
		return 160;
	}
}
