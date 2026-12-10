package com.jurassiccages;

/** All the numbers that make the mod strong or weak, in one place. */
public final class Balance {
	// --- Mammoth ---
	public static final double MAMMOTH_HEALTH = 40.0; // a cow has 10
	public static final double MAMMOTH_SPEED = 0.18; // a cow has 0.2
	public static final double MAMMOTH_KNOCKBACK_RESISTANCE = 0.6; // 0 = flies away, 1 = does not move
	/** Mammoths spawn in snowy places. Bigger weight = more often (a cow's weight is 8). */
	public static final int MAMMOTH_SPAWN_WEIGHT = 6;
	public static final int MAMMOTH_GROUP_MIN = 1;
	public static final int MAMMOTH_GROUP_MAX = 3;

	// --- T-Rex ---
	public static final double TREX_HEALTH = 150.0; // an iron golem has 100, a zombie 20
	public static final double TREX_ATTACK_DAMAGE = 12.0; // 6 hearts per bite (a zombie does 1.5 hearts)
	public static final double TREX_ATTACK_KNOCKBACK = 1.5; // a bite throws you back
	public static final double TREX_SPEED = 0.25; // a zombie has 0.23; you can still run away by sprinting
	public static final double TREX_KNOCKBACK_RESISTANCE = 1.0; // can't be pushed at all
	public static final double TREX_FOLLOW_RANGE = 24.0; // how far away it sees you (blocks)
	/** T-Rexes are very rare, because they are so strong (a cow's weight is 8). */
	public static final int TREX_SPAWN_WEIGHT = 1;
	public static final int TREX_GROUP_MIN = 1;
	public static final int TREX_GROUP_MAX = 1;

	// --- Cage ---
	public static final int CAGE_STACK_SIZE = 16;

	private Balance() {
	}
}
