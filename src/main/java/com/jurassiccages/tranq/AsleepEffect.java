package com.jurassiccages.tranq;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

/**
 * "Asleep": a mob with this effect stands completely still and does nothing (see MobMixin).
 * It wakes up when the time runs out, or when something hurts it (see ModContent).
 */
public class AsleepEffect extends MobEffect {
	public AsleepEffect() {
		super(MobEffectCategory.NEUTRAL, 0x8FC8FF);
	}
}
