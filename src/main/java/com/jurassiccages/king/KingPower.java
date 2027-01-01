package com.jurassiccages.king;

import com.jurassiccages.Balance;

import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;

import java.util.List;

/** What all kings share: the boss bar, the wait between tricks, and when a cage or a Sleeping Dart works on them. */
public final class KingPower {
	private final Mob king;
	private final ServerBossEvent bossBar;
	private int ticksUntilTrick = Balance.KING_TRICK_TICKS / 2;

	public KingPower(Mob king, BossEvent.BossBarColor color) {
		this.king = king;
		this.bossBar = new ServerBossEvent(Mth.createInsecureUUID(king.getRandom()), king.getDisplayName(), color, BossEvent.BossBarOverlay.NOTCHED_10);
	}

	/** Makes a normal dino's numbers into a king's numbers. */
	public static AttributeSupplier.Builder crown(AttributeSupplier.Builder attributes, double health, double damage, double size) {
		return attributes
				.add(Attributes.MAX_HEALTH, health)
				.add(Attributes.ATTACK_DAMAGE, damage)
				.add(Attributes.SCALE, size)
				.add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
				.add(Attributes.FOLLOW_RANGE, Balance.KING_FOLLOW_RANGE);
	}

	public boolean isAlmostBeaten() {
		return this.king.getHealth() <= this.king.getMaxHealth() * Balance.KING_CATCH_HEALTH;
	}

	/** Every tick, on the server. */
	public void tick(ServerLevel level) {
		this.bossBar.setName(this.king.getDisplayName());
		this.bossBar.setProgress(this.king.getHealth() / this.king.getMaxHealth());
		// The bar shows when you see the king (not through the temple walls), and goes away when you leave.
		for (ServerPlayer player : List.copyOf(this.bossBar.getPlayers())) {
			if (player.isRemoved() || player.level() != level || player.distanceTo(this.king) > Balance.KING_BAR_RANGE) {
				this.bossBar.removePlayer(player);
			}
		}
		if (this.king.tickCount % 10 == 0) {
			for (ServerPlayer player : level.players()) {
				if (player.distanceTo(this.king) < Balance.KING_FOLLOW_RANGE && this.king.hasLineOfSight(player)) {
					this.bossBar.addPlayer(player);
				}
			}
		}

		LivingEntity target = this.king.getTarget();
		if (target == null || !target.isAlive()) {
			return;
		}
		if (--this.ticksUntilTrick <= 0) {
			this.ticksUntilTrick = Balance.KING_TRICK_TICKS;
			((DinoKing) this.king).doTrick(level, target);
		}
	}

	/** This player is too far away to get news about the king. */
	public void hideBossBar(ServerPlayer player) {
		this.bossBar.removePlayer(player);
	}

	/** The king is gone (beaten, caught, or its chunk unloaded). */
	public void hideBossBar() {
		this.bossBar.removeAllPlayers();
	}
}
