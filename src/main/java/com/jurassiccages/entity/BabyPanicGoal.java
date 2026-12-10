package com.jurassiccages.entity;

import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.PanicGoal;

/** Only babies run away when hit. The grown-ups fight back. */
public class BabyPanicGoal extends PanicGoal {
	public BabyPanicGoal(PathfinderMob mob) {
		super(mob, 1.8);
	}

	@Override
	protected boolean shouldPanic() {
		return this.mob.isBaby() && super.shouldPanic();
	}
}
