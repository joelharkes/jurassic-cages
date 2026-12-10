package com.jurassiccages.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;

/** When the hunting dinosaurs (T-Rex, Raptor) may appear in the world. */
public final class SpawnRules {
	private SpawnRules() {
	}

	/**
	 * Outside in daylight like the animals, on grass, sand (deserts) or terracotta (badlands), but never on Peaceful.
	 */
	public static boolean checkHunterSpawnRules(EntityType<? extends Mob> type, LevelAccessor level, EntitySpawnReason reason,
			BlockPos pos, RandomSource random) {
		BlockState below = level.getBlockState(pos.below());
		return level.getDifficulty() != Difficulty.PEACEFUL
				&& (below.is(BlockTags.ANIMALS_SPAWNABLE_ON) || below.is(BlockTags.SAND) || below.is(BlockTags.TERRACOTTA))
				&& level.getRawBrightness(pos, 0) > 8;
	}
}
