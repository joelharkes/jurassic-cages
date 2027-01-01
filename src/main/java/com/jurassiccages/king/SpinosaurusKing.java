package com.jurassiccages.king;

import com.jurassiccages.Balance;
import com.jurassiccages.entity.Spinosaurus;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** The Spinosaurus King lives in the sunken swamp temple. It fights on land and in the water, and jumps at you from far away. */
public class SpinosaurusKing extends Spinosaurus implements DinoKing {
	private final KingPower power = new KingPower(this, BossEvent.BossBarColor.PURPLE);

	public SpinosaurusKing(EntityType<? extends SpinosaurusKing> type, Level level) {
		super(type, level);
		this.xpReward = Balance.KING_XP;
	}

	public static AttributeSupplier.Builder createAttributes() {
		return KingPower.crown(Spinosaurus.createAttributes(), Balance.SPINOSAURUS_KING_HEALTH, Balance.SPINOSAURUS_KING_ATTACK_DAMAGE, Balance.SPINOSAURUS_KING_SIZE);
	}

	@Override
	public KingPower power() {
		return this.power;
	}

	@Override
	protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);
		this.power.tick(level);
	}

	@Override
	public void doTrick(ServerLevel level, LivingEntity target) {
		Vec3 toTarget = target.position().subtract(this.position()).multiply(1.0, 0.0, 1.0);
		double speed = Math.min(toTarget.length() * 0.15, Balance.SPINOSAURUS_KING_LUNGE_SPEED); // close by, a small jump is enough
		this.setDeltaMovement(toTarget.normalize().scale(speed).add(0.0, 0.5, 0.0));
		this.playSound(SoundEvents.POLAR_BEAR_WARNING, 2.0F, 0.4F);
		level.sendParticles(ParticleTypes.SPLASH, this.getX(), this.getY() + 0.5, this.getZ(), 80, 2.0, 0.5, 2.0, 0.2);
	}
}
