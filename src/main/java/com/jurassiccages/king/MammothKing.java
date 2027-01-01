package com.jurassiccages.king;

import com.jurassiccages.Balance;
import com.jurassiccages.entity.Mammoth;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** The Mammoth King lives in the ice temple. It stomps, and everybody on the ground near it flies up. */
public class MammothKing extends Mammoth implements DinoKing {
	private final KingPower power = new KingPower(this, BossEvent.BossBarColor.WHITE);

	public MammothKing(EntityType<? extends MammothKing> type, Level level) {
		super(type, level);
		this.xpReward = Balance.KING_XP;
	}

	public static AttributeSupplier.Builder createAttributes() {
		return KingPower.crown(Mammoth.createAttributes(), Balance.MAMMOTH_KING_HEALTH, Balance.MAMMOTH_KING_ATTACK_DAMAGE, Balance.MAMMOTH_KING_SIZE);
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
	protected void registerGoals() {
		super.registerGoals();
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true)); // kings don't wait until you hit them
	}

	// A king can't be fed, so it doesn't follow wheat and has no babies.
	@Override
	public boolean isFood(ItemStack stack) {
		return false;
	}

	@Override
	public void doTrick(ServerLevel level, LivingEntity target) {
		this.playSound(SoundEvents.GENERIC_EXPLODE.value(), 1.0F, 0.6F);
		level.sendParticles(ParticleTypes.SNOWFLAKE, this.getX(), this.getY() + 0.2, this.getZ(), 120, 4.0, 0.2, 4.0, 0.1);
		for (Player player : level.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(Balance.MAMMOTH_KING_STOMP_RANGE))) {
			if (player.isSpectator() || player.isCreative()) {
				continue;
			}
			if (player.onGround()) { // jump at the right moment and it misses you
				player.hurtServer(level, this.damageSources().mobAttack(this), Balance.MAMMOTH_KING_STOMP_DAMAGE);
				player.setDeltaMovement(player.getDeltaMovement().add(0.0, Balance.MAMMOTH_TOSS_UP, 0.0));
				player.syncVelocity = true;
			}
		}
	}
}
