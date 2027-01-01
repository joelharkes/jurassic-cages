package com.jurassiccages.king;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/** A dino king: the boss of a temple. Every king is its normal dino, but bigger and stronger, with one special trick. */
public interface DinoKing {
	KingPower power();

	/** The king's special trick. Called every few seconds while it is fighting someone. */
	void doTrick(ServerLevel level, LivingEntity target);

	/** True for a king that still has too much health to be caught or put to sleep. */
	static boolean isTooStrong(Entity entity) {
		return entity instanceof DinoKing king && !king.power().isAlmostBeaten();
	}
}
