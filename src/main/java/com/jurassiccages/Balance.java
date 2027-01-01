package com.jurassiccages;

/** All the numbers that make the mod strong or weak, in one place. */
public final class Balance {
	// --- Mammoth ---
	public static final double MAMMOTH_HEALTH = 40.0; // a cow has 10
	public static final double MAMMOTH_SPEED = 0.18; // a cow has 0.2
	public static final double MAMMOTH_KNOCKBACK_RESISTANCE = 0.6; // 0 = flies away, 1 = does not move
	public static final double MAMMOTH_ATTACK_DAMAGE = 6.0; // 3 hearts per tusk swing
	/** How hard a tusk swing throws you up (0.42 is a normal jump; 0.9 is about 4 blocks high). */
	public static final double MAMMOTH_TOSS_UP = 0.9;
	/** How much faster it runs when it charges (1.0 = walking speed). */
	public static final double MAMMOTH_CHARGE_SPEED = 1.5;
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

	// --- Triceratops ---
	public static final double TRICERATOPS_HEALTH = 60.0;
	public static final double TRICERATOPS_ATTACK_DAMAGE = 7.0; // 3.5 hearts per horn hit
	public static final double TRICERATOPS_ATTACK_KNOCKBACK = 2.0; // the horns toss you far back
	public static final double TRICERATOPS_SPEED = 0.2;
	/** How much faster it runs when it charges (1.0 = walking speed). */
	public static final double TRICERATOPS_CHARGE_SPEED = 1.6;
	public static final double TRICERATOPS_KNOCKBACK_RESISTANCE = 0.7;
	/** Triceratops live in herds in plains, savannas and forests. */
	public static final int TRICERATOPS_SPAWN_WEIGHT = 5;
	public static final int TRICERATOPS_GROUP_MIN = 2;
	public static final int TRICERATOPS_GROUP_MAX = 4;

	// --- Raptor ---
	public static final double RAPTOR_HEALTH = 12.0; // weak: two hits with an iron sword
	public static final double RAPTOR_ATTACK_DAMAGE = 3.0; // 1.5 hearts per bite, but they come in packs
	public static final double RAPTOR_SPEED = 0.33; // faster than you can sprint (a zombie has 0.23)
	public static final double RAPTOR_FOLLOW_RANGE = 20.0;
	/** How high a raptor jumps when it leaps at you (0.4 is like a wolf). */
	public static final float RAPTOR_LEAP_HEIGHT = 0.4F;
	public static final int RAPTOR_SPAWN_WEIGHT = 2;
	public static final int RAPTOR_GROUP_MIN = 2;
	public static final int RAPTOR_GROUP_MAX = 3;

	// --- Spinosaurus ---
	public static final double SPINOSAURUS_HEALTH = 180.0; // the T-Rex has 150
	public static final double SPINOSAURUS_ATTACK_DAMAGE = 12.0; // 6 hearts per bite, like the T-Rex
	public static final double SPINOSAURUS_SPEED = 0.23; // a bit slower than the T-Rex on land, but swims just as fast
	public static final double SPINOSAURUS_FOLLOW_RANGE = 24.0;
	/** In the water, it swims up when you are this many blocks higher than its feet (it is 6 blocks tall). */
	public static final double SPINOSAURUS_SWIM_UP_WHEN_BELOW = 2.0;
	public static final double SPINOSAURUS_SWIM_UP_SPEED = 0.03; // per tick; it sinks again when you are not above it
	public static final double SPINOSAURUS_SINK_SPEED = 0.02; // extra pull down per tick in water, so it doesn't float
	/** Very rare, alone, by rivers and in swamps. */
	public static final int SPINOSAURUS_SPAWN_WEIGHT = 1;

	// --- Mosasaurus ---
	public static final double MOSASAURUS_HEALTH = 120.0;
	public static final double MOSASAURUS_ATTACK_DAMAGE = 10.0; // 5 hearts per bite
	public static final double MOSASAURUS_SPEED = 1.0; // swimming speed; a dolphin has 1.2
	public static final double MOSASAURUS_FOLLOW_RANGE = 32.0;
	/** Rare: one alone, in deep oceans (a dolphin's weight is 2). */
	public static final int MOSASAURUS_SPAWN_WEIGHT = 1;

	// --- Tranquilizer gun ---
	/** How long a mob sleeps after one dart (20 ticks = 1 second). */
	public static final int DART_SLEEP_TICKS = 60 * 20;
	public static final float DART_SPEED = 3.0F; // an arrow from a fully pulled bow is 3.0
	public static final float DART_INACCURACY = 0.5F;
	public static final double DART_GRAVITY = 0.01; // a snowball has 0.03
	/** Wait between shots (20 ticks = 1 second). */
	public static final int GUN_COOLDOWN_TICKS = 15;

	// --- Dino kings (bosses): health, damage (2 = 1 heart) and size (1 = as big as the normal dino) ---
	public static final double TREX_KING_HEALTH = 300.0; // the Wither has 300
	public static final double TREX_KING_ATTACK_DAMAGE = 14.0;
	public static final double TREX_KING_SIZE = 1.3;
	public static final double RAPTOR_KING_HEALTH = 100.0;
	public static final double RAPTOR_KING_ATTACK_DAMAGE = 7.0;
	public static final double RAPTOR_KING_SIZE = 2.0;
	public static final double TRICERATOPS_KING_HEALTH = 200.0;
	public static final double TRICERATOPS_KING_ATTACK_DAMAGE = 10.0;
	public static final double TRICERATOPS_KING_SIZE = 1.4;
	public static final double MAMMOTH_KING_HEALTH = 200.0;
	public static final double MAMMOTH_KING_ATTACK_DAMAGE = 9.0;
	public static final double MAMMOTH_KING_SIZE = 1.5;
	public static final double SPINOSAURUS_KING_HEALTH = 320.0;
	public static final double SPINOSAURUS_KING_ATTACK_DAMAGE = 13.0;
	public static final double SPINOSAURUS_KING_SIZE = 1.2;
	public static final double MOSASAURUS_KING_HEALTH = 180.0; // less, because fighting under water is hard
	public static final double MOSASAURUS_KING_ATTACK_DAMAGE = 11.0;
	public static final double MOSASAURUS_KING_SIZE = 1.3;
	public static final int KING_XP = 100;
	/** A beaten or caught king comes back to its temple after this long (1.5 Minecraft days = 30 minutes of playing). */
	public static final int KING_RESPAWN_TICKS = 30 * 60 * 20;
	public static final double KING_FOLLOW_RANGE = 28.0;
	/** Farther away than this, the boss bar goes away. */
	public static final double KING_BAR_RANGE = 40.0;
	/** Cages and Sleeping Darts only work when a king has this much of its health left (0.25 = a quarter). */
	public static final double KING_CATCH_HEALTH = 0.25;
	/** Wait between two tricks (20 ticks = 1 second). */
	public static final int KING_TRICK_TICKS = 8 * 20;
	public static final double TREX_KING_ROAR_RANGE = 8.0;
	public static final double TREX_KING_ROAR_PUSH = 1.6;
	public static final int RAPTOR_KING_PACK_MAX = 4;
	public static final int TRICERATOPS_KING_CHARGE_TICKS = 20;
	public static final double TRICERATOPS_KING_CHARGE_SPEED = 0.8; // blocks per tick
	public static final double MAMMOTH_KING_STOMP_RANGE = 6.0;
	public static final float MAMMOTH_KING_STOMP_DAMAGE = 4.0F;
	public static final double SPINOSAURUS_KING_LUNGE_SPEED = 1.5;
	public static final double MOSASAURUS_KING_PULL_RANGE = 12.0;
	public static final double MOSASAURUS_KING_PULL_SPEED = 0.06; // per tick
	public static final int MOSASAURUS_KING_PULL_TICKS = 40;

	// --- Crowns (what you win from a king) ---
	public static final double CROWN_ARMOR = 3.0; // an iron helmet has 2
	public static final double TREX_CROWN_DAMAGE = 2.0; // +1 heart per hit
	public static final double RAPTOR_CROWN_SPEED = 0.15; // 15% faster
	public static final double TRICERATOPS_CROWN_KNOCKBACK_RESISTANCE = 0.5;
	public static final double MAMMOTH_CROWN_HEALTH = 4.0; // +2 hearts
	public static final double SPINOSAURUS_CROWN_SWIMMING = 0.6;
	public static final double MOSASAURUS_CROWN_OXYGEN = 3.0; // like Respiration III

	// --- Cage ---
	public static final int CAGE_STACK_SIZE = 16;

	private Balance() {
	}
}
