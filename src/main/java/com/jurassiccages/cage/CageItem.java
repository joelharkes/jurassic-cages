package com.jurassiccages.cage;

import com.jurassiccages.JurassicCages;
import com.jurassiccages.king.DinoKing;
import com.jurassiccages.king.EmptyTemples;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Prediction;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.TagValueOutput;

/**
 * The cage. Right-click a mob with an empty cage to catch it. Right-click the ground with a full cage
 * to let it out again. The mob keeps everything (health, name, baby or not, tamed or not).
 * The caught mob is stored in the item's "entity_data", the same place spawn eggs keep their mob.
 */
public class CageItem extends Item {
	/** Mobs that are too strong to catch (the Ender Dragon, the Wither). Edit the tag file to change it. */
	public static final TagKey<EntityType<?>> CANNOT_BE_CAGED = TagKey.create(Registries.ENTITY_TYPE, JurassicCages.id("cannot_be_caged"));

	/** Saved data we leave out: where the mob was, how it moved, and its ID (it gets a new one when let out). */
	private static final String[] FORGET = {"Pos", "Motion", "Rotation", "fall_distance", "Fire", "OnGround", "PortalCooldown", "UUID", "leash"};

	public CageItem(Properties properties) {
		super(properties);
	}

	public static boolean isFull(ItemStack stack) {
		return stack.has(DataComponents.ENTITY_DATA);
	}

	public static boolean canCatch(Entity entity) {
		return entity instanceof Mob && entity.isAlive() && !entity.is(CANNOT_BE_CAGED);
	}

	/** Called (on the server) when a player right-clicks a mob with an empty cage. */
	public static InteractionResult catchMob(Player player, InteractionHand hand, ItemStack cage, Mob mob) {
		if (!(mob.level() instanceof ServerLevel level)) {
			return InteractionResult.SUCCESS;
		}
		mob.dropLeash();
		mob.ejectPassengers();
		mob.stopRiding();

		CompoundTag data;
		try (ProblemReporter.ScopedCollector reporter = new ProblemReporter.ScopedCollector(mob.problemPath(), JurassicCages.LOGGER)) {
			TagValueOutput output = TagValueOutput.createWithContext(reporter, mob.registryAccess());
			mob.saveWithoutId(output);
			data = output.buildResult();
		}
		for (String key : FORGET) {
			data.remove(key);
		}

		ItemStack full = cage.copyWithCount(1);
		full.set(DataComponents.ENTITY_DATA, TypedEntityData.of(mob.getType(), data));
		cage.consume(1, player);
		if (cage.isEmpty()) {
			player.setItemInHand(hand, full);
		} else if (!player.getInventory().add(full)) {
			player.drop(full, false, Prediction.SERVER_ONLY);
		}

		level.playSound(null, mob.getX(), mob.getY(), mob.getZ(), SoundEvents.IRON_DOOR_CLOSE, SoundSource.PLAYERS, 1.0F, 1.2F);
		level.gameEvent(player, GameEvent.ENTITY_INTERACT, mob.position());
		mob.discard();
		if (mob instanceof DinoKing) {
			EmptyTemples.checkTemple(level, mob.blockPosition()); // a caught king comes back later, like a beaten one
		}
		return InteractionResult.SUCCESS_SERVER;
	}

	/** Right-click a block with a full cage: the mob comes out on top of it. */
	@Override
	public InteractionResult useOn(UseOnContext context) {
		ItemStack cage = context.getItemInHand();
		TypedEntityData<EntityType<?>> stored = cage.get(DataComponents.ENTITY_DATA);
		if (stored == null) {
			return InteractionResult.PASS;
		}
		Level level = context.getLevel();
		if (!(level instanceof ServerLevel serverLevel)) {
			return InteractionResult.SUCCESS;
		}
		BlockPos clicked = context.getClickedPos();
		BlockPos spawnPos = level.getBlockState(clicked).getCollisionShape(level, clicked).isEmpty()
				? clicked : clicked.relative(context.getClickedFace());

		Entity mob = stored.type().create(serverLevel, EntitySpawnReason.BUCKET);
		if (mob == null) {
			return InteractionResult.FAIL;
		}
		stored.loadInto(mob);
		Player player = context.getPlayer();
		float yaw = player != null ? player.getYRot() + 180.0F : 0.0F;
		mob.snapTo(spawnPos.getX() + 0.5, spawnPos.getY(), spawnPos.getZ() + 0.5, yaw, 0.0F);
		if (mob instanceof Mob m) {
			m.setPersistenceRequired(); // a mob you caught and let out never disappears on its own
			m.yHeadRot = yaw;
			m.yBodyRot = yaw;
		}
		serverLevel.addFreshEntity(mob);

		// The cage is empty again (and can be used again).
		ItemStack empty = cage.copyWithCount(1);
		empty.remove(DataComponents.ENTITY_DATA);
		cage.shrink(1);
		if (cage.isEmpty() && player != null) {
			player.setItemInHand(context.getHand(), empty);
		} else if (player != null && !player.getInventory().add(empty)) {
			player.drop(empty, false, Prediction.SERVER_ONLY);
		}

		level.playSound(null, spawnPos, SoundEvents.IRON_DOOR_OPEN, SoundSource.PLAYERS, 1.0F, 1.2F);
		level.gameEvent(player, GameEvent.ENTITY_PLACE, spawnPos);
		return InteractionResult.SUCCESS_SERVER;
	}

	/** A full cage is called "Cage with Mammoth" (or "Cage with Zombie", ...). */
	@Override
	public Component getName(ItemStack stack) {
		TypedEntityData<EntityType<?>> stored = stack.get(DataComponents.ENTITY_DATA);
		if (stored != null) {
			return Component.translatable("item.jurassic_cages.cage.full", stored.type().getDescription());
		}
		return super.getName(stack);
	}
}
