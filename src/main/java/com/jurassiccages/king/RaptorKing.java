package com.jurassiccages.king;

import com.jurassiccages.Balance;
import com.jurassiccages.ModContent;
import com.jurassiccages.entity.Raptor;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.Level;

/** The Raptor King lives in the desert temple. It calls its pack to help. */
public class RaptorKing extends Raptor implements DinoKing {
	private final KingPower power = new KingPower(this, BossEvent.BossBarColor.YELLOW);

	public RaptorKing(EntityType<? extends RaptorKing> type, Level level) {
		super(type, level);
		this.xpReward = Balance.KING_XP;
	}

	public static AttributeSupplier.Builder createAttributes() {
		return KingPower.crown(Raptor.createAttributes(), Balance.RAPTOR_KING_HEALTH, Balance.RAPTOR_KING_ATTACK_DAMAGE, Balance.RAPTOR_KING_SIZE);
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
		this.playSound(SoundEvents.FOX_SCREECH, 2.0F, 0.6F);
		int pack = level.getEntitiesOfClass(Raptor.class, this.getBoundingBox().inflate(Balance.KING_FOLLOW_RANGE)).size() - 1; // not the king itself
		for (int i = pack; i < Balance.RAPTOR_KING_PACK_MAX && i < pack + 2; i++) {
			Raptor helper = ModContent.RAPTOR.create(level, EntitySpawnReason.MOB_SUMMONED);
			if (helper == null) {
				return;
			}
			// They come out of the king's own spot, so they are never stuck in a wall.
			helper.snapTo(this.getX(), this.getY(), this.getZ(), this.getYRot(), 0.0F);
			helper.setTarget(target);
			level.addFreshEntity(helper);
			level.sendParticles(ParticleTypes.POOF, helper.getX(), helper.getY() + 0.8, helper.getZ(), 15, 0.4, 0.5, 0.4, 0.02);
		}
	}
}
