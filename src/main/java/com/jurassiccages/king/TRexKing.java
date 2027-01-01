package com.jurassiccages.king;

import com.jurassiccages.Balance;
import com.jurassiccages.entity.TRex;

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

/** The T-Rex King lives in the jungle temple. It roars so loud that everybody near it is pushed away. */
public class TRexKing extends TRex implements DinoKing {
	private final KingPower power = new KingPower(this, BossEvent.BossBarColor.RED);

	public TRexKing(EntityType<? extends TRexKing> type, Level level) {
		super(type, level);
		this.xpReward = Balance.KING_XP;
	}

	public static AttributeSupplier.Builder createAttributes() {
		return KingPower.crown(TRex.createAttributes(), Balance.TREX_KING_HEALTH, Balance.TREX_KING_ATTACK_DAMAGE, Balance.TREX_KING_SIZE);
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
		this.playSound(SoundEvents.ENDER_DRAGON_GROWL, 2.0F, 0.8F);
		level.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getEyeY(), this.getZ(), 60, 2.0, 1.0, 2.0, 0.3);
		for (Player player : level.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(Balance.TREX_KING_ROAR_RANGE))) {
			if (player.isSpectator() || player.isCreative()) {
				continue;
			}
			Vec3 away = player.position().subtract(this.position()).multiply(1.0, 0.0, 1.0).normalize();
			player.setDeltaMovement(away.scale(Balance.TREX_KING_ROAR_PUSH).add(0.0, 0.5, 0.0));
			player.syncVelocity = true;
		}
	}
}
