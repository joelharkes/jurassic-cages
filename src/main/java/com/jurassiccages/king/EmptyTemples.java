package com.jurassiccages.king;

import com.jurassiccages.Balance;
import com.jurassiccages.JurassicCages;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * The temples in a world that have no king right now, saved with the world. A king comes back to its own temple
 * {@link Balance#KING_RESPAWN_TICKS} after it was beaten or caught, but never while a player is inside.
 * A temple also gets on the list when a player walks into it and its king is gone (so old worlds work too).
 */
public final class EmptyTemples extends SavedData {
	private static final TagKey<Structure> TEMPLES = TagKey.create(Registries.STRUCTURE, JurassicCages.id("dino_temple"));
	private static final int CHECK_EVERY_TICKS = 20;
	/** A king this close to its temple still counts as being home. */
	private static final int NEAR_TEMPLE = 16;
	/** How many blocks from its own spot a king may come back. */
	private static final int MAX_STEPS_ASIDE = 5;
	/** Moss carpets, lily pads and slabs on the floor are not in the way. */
	private static final double LOW_THINGS = 0.6;

	private static final Codec<EmptyTemples> CODEC = EmptyTemple.CODEC.listOf().xmap(EmptyTemples::new, data -> data.temples);
	private static final SavedDataType<EmptyTemples> TYPE = new SavedDataType<>(JurassicCages.id("empty_temples"), EmptyTemples::new, CODEC, null);

	private final List<EmptyTemple> temples;

	/** One temple without a king: which king lives there, where it stands, the walls, and the game time when it can come back. */
	private record EmptyTemple(EntityType<?> king, Vec3 home, BoundingBox walls, long backAt) {
		private static final Codec<EmptyTemple> CODEC = RecordCodecBuilder.create(fields -> fields.group(
				BuiltInRegistries.ENTITY_TYPE.byNameCodec().fieldOf("king").forGetter(EmptyTemple::king),
				Vec3.CODEC.fieldOf("home").forGetter(EmptyTemple::home),
				BoundingBox.CODEC.fieldOf("walls").forGetter(EmptyTemple::walls),
				Codec.LONG.fieldOf("back_at").forGetter(EmptyTemple::backAt)
		).apply(fields, EmptyTemple::new));
	}

	private EmptyTemples() {
		this(List.of());
	}

	private EmptyTemples(List<EmptyTemple> temples) {
		this.temples = new ArrayList<>(temples);
	}

	public static void init() {
		ServerTickEvents.END_LEVEL_TICK.register(level -> {
			if (level.getGameTime() % CHECK_EVERY_TICKS == 0) {
				for (ServerPlayer player : level.players()) {
					checkTemple(level, player.blockPosition());
				}
				EmptyTemples data = level.getDataStorage().get(TYPE);
				if (data != null && data.temples.removeIf(temple -> isDone(level, temple))) {
					data.setDirty();
				}
			}
		});
	}

	/** If there is a temple here and its king is gone, start the wait. Does nothing if the temple is already waiting. */
	public static void checkTemple(ServerLevel level, BlockPos pos) {
		StructureStart start = level.structureManager().getStructureWithPieceAt(pos, TEMPLES);
		if (start == null || start.getPieces().isEmpty() || !(start.getPieces().getFirst() instanceof PoolElementStructurePiece temple)) {
			return;
		}
		BoundingBox walls = temple.getBoundingBox();
		EmptyTemples data = level.getDataStorage().computeIfAbsent(TYPE);
		if (data.temples.stream().anyMatch(empty -> empty.walls.equals(walls)) || !isLoaded(level, walls)) {
			return;
		}
		// The temple "trex_temple" is drawn in the template "trex_temple". The king in that drawing shows who lives here, and where.
		Identifier name = level.registryAccess().lookupOrThrow(Registries.STRUCTURE).getKey(start.getStructure());
		Optional<StructureTemplate> template = level.getServer().getStructureTemplateManager().get(name);
		if (template.isEmpty()) {
			return;
		}
		for (Mob king : kingsNear(level, walls)) {
			if (BuiltInRegistries.ENTITY_TYPE.getKey(king.getType()).equals(kingOf(name))) {
				return;
			}
		}
		ListTag entities = template.get().save(new CompoundTag()).getListOrEmpty(StructureTemplate.ENTITIES_TAG);
		for (int i = 0; i < entities.size(); i++) {
			CompoundTag entity = entities.getCompoundOrEmpty(i);
			String id = entity.getCompoundOrEmpty(StructureTemplate.ENTITY_TAG_NBT).getStringOr("id", "");
			if (id.equals(kingOf(name).toString())) {
				ListTag at = entity.getListOrEmpty(StructureTemplate.ENTITY_TAG_POS);
				Vec3 inDrawing = new Vec3(at.getDoubleOr(0, 0.0), at.getDoubleOr(1, 0.0), at.getDoubleOr(2, 0.0));
				Vec3 home = StructureTemplate.transform(inDrawing, Mirror.NONE, temple.getRotation(), BlockPos.ZERO).add(Vec3.atLowerCornerOf(temple.getPosition()));
				data.temples.add(new EmptyTemple(BuiltInRegistries.ENTITY_TYPE.getValue(kingOf(name)), home, walls, level.getGameTime() + Balance.KING_RESPAWN_TICKS));
				data.setDirty();
				return;
			}
		}
	}

	/** Who lives in this temple: "trex_king" in "trex_temple". */
	private static Identifier kingOf(Identifier temple) {
		return temple.withPath(path -> path.replace("_temple", "_king"));
	}

	/** Brings the king back if it is time. True when this temple doesn't have to wait any longer. */
	private static boolean isDone(ServerLevel level, EmptyTemple temple) {
		if (level.getGameTime() < temple.backAt || !isLoaded(level, temple.walls)) {
			return false;
		}
		// Somebody already let a king out here.
		if (kingsNear(level, temple.walls).stream().anyMatch(king -> king.getType() == temple.king)) {
			return true;
		}
		AABB walls = AABB.of(temple.walls);
		if (level.players().stream().anyMatch(player -> !player.isSpectator() && walls.intersects(player.getBoundingBox()))) {
			return false;
		}
		Entity king = temple.king.create(level, EntitySpawnReason.STRUCTURE);
		if (!(king instanceof Mob mob)) {
			return true;
		}
		mob.refreshDimensions(); // kings are bigger than their normal dino
		// Its own spot, or the nearest free one if somebody left blocks there. No room at all: try again later.
		for (BlockPos spot : BlockPos.withinBoxByManhattanDistance(BlockPos.ZERO, MAX_STEPS_ASIDE, 0, MAX_STEPS_ASIDE)) {
			mob.snapTo(temple.home.x + spot.getX(), temple.home.y, temple.home.z + spot.getZ(), 0.0F, 0.0F);
			AABB body = mob.getBoundingBox();
			if (level.noCollision(mob, body.setMinY(body.minY + LOW_THINGS))) {
				mob.setPersistenceRequired();
				return level.addFreshEntity(mob);
			}
		}
		return false;
	}

	private static List<Mob> kingsNear(ServerLevel level, BoundingBox walls) {
		return level.getEntitiesOfClass(Mob.class, AABB.of(walls).inflate(NEAR_TEMPLE), mob -> mob instanceof DinoKing && mob.isAlive());
	}

	/** Only look when the whole temple is loaded, or we could miss a king that is there. */
	private static boolean isLoaded(ServerLevel level, BoundingBox walls) {
		return walls.intersectingChunks().allMatch(chunk -> level.areEntitiesLoaded(chunk.pack()) && level.hasChunk(chunk.x(), chunk.z()));
	}
}
