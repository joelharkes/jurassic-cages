package com.jurassiccages.entity;

import com.jurassiccages.Balance;
import com.jurassiccages.ModContent;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import org.jspecify.annotations.Nullable;

/**
 * A Triceratops: eats plants and leaves you alone, but if you hit it, it charges at you with its horns,
 * and the rest of its herd joins in. Babies run away instead. Two fed Triceratops make a baby.
 */
public class Triceratops extends Animal {
	public Triceratops(EntityType<? extends Triceratops> type, Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Animal.createAnimalAttributes()
				.add(Attributes.MAX_HEALTH, Balance.TRICERATOPS_HEALTH)
				.add(Attributes.ATTACK_DAMAGE, Balance.TRICERATOPS_ATTACK_DAMAGE)
				.add(Attributes.ATTACK_KNOCKBACK, Balance.TRICERATOPS_ATTACK_KNOCKBACK)
				.add(Attributes.MOVEMENT_SPEED, Balance.TRICERATOPS_SPEED)
				.add(Attributes.KNOCKBACK_RESISTANCE, Balance.TRICERATOPS_KNOCKBACK_RESISTANCE);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(1, new BabyPanicGoal(this));
		this.goalSelector.addGoal(2, new MeleeAttackGoal(this, Balance.TRICERATOPS_CHARGE_SPEED, true));
		this.goalSelector.addGoal(3, new BreedGoal(this, 1.0));
		this.goalSelector.addGoal(4, new TemptGoal(this, 1.2, this::isFood, false));
		this.goalSelector.addGoal(5, new FollowParentGoal(this, 1.2));
		this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 1.0));
		this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0F));
		this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
		// Hit one, and the whole herd comes after you.
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
	}

	/** Only babies run away when hit. The grown-ups fight. */
	private static class BabyPanicGoal extends PanicGoal {
		BabyPanicGoal(Triceratops mob) {
			super(mob, 1.8);
		}

		@Override
		protected boolean shouldPanic() {
			return this.mob.isBaby() && super.shouldPanic();
		}
	}

	@Override
	public boolean doHurtTarget(ServerLevel level, Entity target) {
		boolean hit = super.doHurtTarget(level, target);
		if (hit) {
			this.playSound(SoundEvents.HOGLIN_ATTACK, 1.0F, 0.7F);
		}
		return hit;
	}

	@Override
	public boolean isFood(ItemStack itemStack) {
		return itemStack.is(ItemTags.COW_FOOD);
	}

	@Override
	public @Nullable AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
		return ModContent.TRICERATOPS.create(level, EntitySpawnReason.BREEDING);
	}

	// Sniffer sounds, deeper: big, calm plant-eater noises.
	@Override
	protected SoundEvent getAmbientSound() {
		return SoundEvents.SNIFFER_IDLE;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.SNIFFER_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.SNIFFER_DEATH;
	}

	@Override
	protected void playStepSound(BlockPos pos, BlockState state) {
		this.playSound(SoundEvents.SNIFFER_STEP, 0.4F, 0.8F);
	}

	@Override
	public float getVoicePitch() {
		return super.getVoicePitch() * 0.7F;
	}
}
