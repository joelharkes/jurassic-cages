package com.jurassiccages.king;

import com.jurassiccages.Balance;
import com.jurassiccages.JurassicCages;
import com.jurassiccages.entity.Triceratops;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.phys.Vec3;

/** The Triceratops King lives in the plains temple. It charges in a straight line and smashes the pillars in its way. */
public class TriceratopsKing extends Triceratops implements DinoKing {
	private final KingPower power = new KingPower(this, BossEvent.BossBarColor.GREEN);
	/** The blocks it breaks when it charges: only the pillars of its temple. */
	public static final TagKey<Block> SMASHES = TagKey.create(Registries.BLOCK, JurassicCages.id("triceratops_king_smashes"));
	private int chargeTicks;
	private Vec3 chargeDirection = Vec3.ZERO;

	public TriceratopsKing(EntityType<? extends TriceratopsKing> type, Level level) {
		super(type, level);
		this.xpReward = Balance.KING_XP;
	}

	public static AttributeSupplier.Builder createAttributes() {
		return KingPower.crown(Triceratops.createAttributes(), Balance.TRICERATOPS_KING_HEALTH, Balance.TRICERATOPS_KING_ATTACK_DAMAGE, Balance.TRICERATOPS_KING_SIZE);
	}

	@Override
	public KingPower power() {
		return this.power;
	}

	@Override
	protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);
		this.power.tick(level);
		if (this.chargeTicks > 0) {
			this.charge(level);
		}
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
		this.chargeDirection = target.position().subtract(this.position()).multiply(1.0, 0.0, 1.0).normalize();
		this.chargeTicks = Balance.TRICERATOPS_KING_CHARGE_TICKS;
		this.playSound(SoundEvents.RAVAGER_ROAR, 1.5F, 1.2F);
	}

	private void charge(ServerLevel level) {
		this.chargeTicks--;
		this.setDeltaMovement(this.chargeDirection.x * Balance.TRICERATOPS_KING_CHARGE_SPEED, this.getDeltaMovement().y,
				this.chargeDirection.z * Balance.TRICERATOPS_KING_CHARGE_SPEED);
		if (!level.getGameRules().get(GameRules.MOB_GRIEFING)) {
			return;
		}
		for (BlockPos pos : BlockPos.betweenClosed(this.getBoundingBox().inflate(0.8, 0.0, 0.8))) {
			if (level.getBlockState(pos).is(SMASHES)) {
				level.destroyBlock(pos.immutable(), false, this);
			}
		}
	}
}
