package com.jurassiccages.entity;

import com.jurassiccages.Balance;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A big, dangerous T-Rex. It walks around in the daytime (it lives outside, like the animals)
 * and chases and bites any player it sees. It does not burn in the sun and does not despawn.
 */
public class TRex extends Monster {
	public TRex(EntityType<? extends TRex> type, Level level) {
		super(type, level);
		this.xpReward = 30;
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Monster.createMonsterAttributes()
				.add(Attributes.MAX_HEALTH, Balance.TREX_HEALTH)
				.add(Attributes.ATTACK_DAMAGE, Balance.TREX_ATTACK_DAMAGE)
				.add(Attributes.ATTACK_KNOCKBACK, Balance.TREX_ATTACK_KNOCKBACK)
				.add(Attributes.MOVEMENT_SPEED, Balance.TREX_SPEED)
				.add(Attributes.KNOCKBACK_RESISTANCE, Balance.TREX_KNOCKBACK_RESISTANCE)
				.add(Attributes.FOLLOW_RANGE, Balance.TREX_FOLLOW_RANGE)
				.add(Attributes.STEP_HEIGHT, 1.5);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, true));
		this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8));
		this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 12.0F));
		this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
	}

	/** Spawns outside in the daytime on grass (like animals), but never on Peaceful. */
	public static boolean checkTRexSpawnRules(EntityType<? extends Mob> type, LevelAccessor level, EntitySpawnReason reason,
			BlockPos pos, RandomSource random) {
		return level.getDifficulty() != Difficulty.PEACEFUL
				&& level.getBlockState(pos.below()).is(BlockTags.ANIMALS_SPAWNABLE_ON)
				&& level.getRawBrightness(pos, 0) > 8;
	}

	// Monsters normally like dark places. The T-Rex doesn't care.
	@Override
	public float getWalkTargetValue(BlockPos pos, LevelReader level) {
		return 0.0F;
	}

	// It lives in the world like an animal, so it stays when you walk away.
	@Override
	public boolean removeWhenFarAway(double distanceSquared) {
		return false;
	}

	// Ravager sounds, deeper: big roars and heavy steps.
	@Override
	protected SoundEvent getAmbientSound() {
		return SoundEvents.RAVAGER_ROAR;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.RAVAGER_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.RAVAGER_DEATH;
	}

	@Override
	protected void playStepSound(BlockPos pos, BlockState state) {
		this.playSound(SoundEvents.RAVAGER_STEP, 0.6F, 0.7F);
	}

	@Override
	public float getVoicePitch() {
		return super.getVoicePitch() * 0.7F;
	}

	@Override
	public int getAmbientSoundInterval() {
		return 200; // roars every 10 seconds or so, not all the time
	}
}
