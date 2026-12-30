package com.jurassiccages.entity;

import com.jurassiccages.Balance;
import com.jurassiccages.ModContent;

import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.cow.CowSoundVariants;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import org.jspecify.annotations.Nullable;

/**
 * A big, hairy mammoth. Calm like a cow: walks around, follows you when you hold wheat, and two fed
 * mammoths make a baby. But hit one and the whole group comes after you, and a tusk swing throws you up
 * in the air. Babies run away instead.
 */
public class Mammoth extends Animal {
	public Mammoth(EntityType<? extends Mammoth> type, Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Animal.createAnimalAttributes()
				.add(Attributes.MAX_HEALTH, Balance.MAMMOTH_HEALTH)
				.add(Attributes.ATTACK_DAMAGE, Balance.MAMMOTH_ATTACK_DAMAGE)
				.add(Attributes.MOVEMENT_SPEED, Balance.MAMMOTH_SPEED)
				.add(Attributes.KNOCKBACK_RESISTANCE, Balance.MAMMOTH_KNOCKBACK_RESISTANCE);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(1, new BabyPanicGoal(this));
		this.goalSelector.addGoal(2, new MeleeAttackGoal(this, Balance.MAMMOTH_CHARGE_SPEED, true));
		this.goalSelector.addGoal(2, new BreedGoal(this, 1.0));
		this.goalSelector.addGoal(3, new TemptGoal(this, 1.2, this::isFood, false));
		this.goalSelector.addGoal(4, new FollowParentGoal(this, 1.2));
		this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 1.0));
		this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
		this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
		// Hit one, and the whole group comes after you.
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
	}

	/** A tusk swing: hurts, and throws you up in the air. */
	@Override
	public boolean doHurtTarget(ServerLevel level, Entity target) {
		boolean hit = super.doHurtTarget(level, target);
		if (hit) {
			target.setDeltaMovement(target.getDeltaMovement().add(0.0, Balance.MAMMOTH_TOSS_UP, 0.0));
			target.syncVelocity = true; // tells a player's game about the new speed
			this.playSound(SoundEvents.HOGLIN_ATTACK, 1.0F, 0.6F);
		}
		return hit;
	}

	@Override
	public boolean isFood(ItemStack itemStack) {
		return itemStack.is(ItemTags.COW_FOOD);
	}

	@Override
	public @Nullable AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
		return ModContent.MAMMOTH.create(level, EntitySpawnReason.BREEDING);
	}

	// Mammoths use cow sounds, but deeper (a lower pitch), because they are so big.
	@Override
	protected @Nullable SoundEvent getAmbientSound() {
		return SoundEvents.COW_SOUNDS.get(CowSoundVariants.SoundSet.CLASSIC).ambientSound().map(Holder::value).orElse(null);
	}

	@Override
	protected @Nullable SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.COW_SOUNDS.get(CowSoundVariants.SoundSet.CLASSIC).hurtSound().map(Holder::value).orElse(null);
	}

	@Override
	protected @Nullable SoundEvent getDeathSound() {
		return SoundEvents.COW_SOUNDS.get(CowSoundVariants.SoundSet.CLASSIC).deathSound().map(Holder::value).orElse(null);
	}

	@Override
	public float getVoicePitch() {
		return super.getVoicePitch() * 0.6F;
	}

	@Override
	protected float getSoundVolume() {
		return 0.8F;
	}
}
