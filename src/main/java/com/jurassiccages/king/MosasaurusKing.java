package com.jurassiccages.king;

import com.jurassiccages.Balance;
import com.jurassiccages.entity.Mosasaurus;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** The Mosasaurus King lives in the temple under the sea. It makes a whirlpool that pulls you down and towards it. */
public class MosasaurusKing extends Mosasaurus implements DinoKing {
	private final KingPower power = new KingPower(this, BossEvent.BossBarColor.BLUE);
	private int pullTicks;

	public MosasaurusKing(EntityType<? extends MosasaurusKing> type, Level level) {
		super(type, level);
		this.xpReward = Balance.KING_XP;
	}

	public static AttributeSupplier.Builder createAttributes() {
		return KingPower.crown(Mosasaurus.createAttributes(), Balance.MOSASAURUS_KING_HEALTH, Balance.MOSASAURUS_KING_ATTACK_DAMAGE, Balance.MOSASAURUS_KING_SIZE);
	}

	@Override
	public KingPower power() {
		return this.power;
	}

	@Override
	protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);
		this.power.tick(level);
		if (this.pullTicks > 0) {
			this.pull(level);
		}
	}

	@Override
	public void doTrick(ServerLevel level, LivingEntity target) {
		this.pullTicks = Balance.MOSASAURUS_KING_PULL_TICKS;
		this.playSound(SoundEvents.ELDER_GUARDIAN_CURSE, 1.0F, 0.6F);
	}

	private void pull(ServerLevel level) {
		this.pullTicks--;
		for (Player player : level.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(Balance.MOSASAURUS_KING_PULL_RANGE))) {
			if (player.isSpectator() || player.isCreative()) {
				continue;
			}
			if (player.isInWater()) {
				Vec3 pull = this.position().subtract(player.position()).normalize().scale(Balance.MOSASAURUS_KING_PULL_SPEED);
				player.setDeltaMovement(player.getDeltaMovement().add(pull.x, -Balance.MOSASAURUS_KING_PULL_SPEED, pull.z));
				player.syncVelocity = true;
				level.sendParticles(ParticleTypes.BUBBLE, player.getX(), player.getY() + 1.0, player.getZ(), 6, 0.5, 0.8, 0.5, 0.1);
			}
		}
	}
}
