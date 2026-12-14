package com.jurassiccages;

import com.jurassiccages.cage.CageItem;
import com.jurassiccages.entity.Mammoth;
import com.jurassiccages.entity.Mosasaurus;
import com.jurassiccages.entity.Raptor;
import com.jurassiccages.entity.SpawnRules;
import com.jurassiccages.entity.Spinosaurus;
import com.jurassiccages.entity.TRex;
import com.jurassiccages.entity.Triceratops;
import com.jurassiccages.tranq.AsleepEffect;
import com.jurassiccages.tranq.SleepingDart;
import com.jurassiccages.tranq.TranquilizerGunItem;

import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityType;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalBiomeTags;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.function.Function;

/** Registers every block, item and entity of the mod. */
public final class ModContent {
	// --- Animals ---
	public static final EntityType<Mammoth> MAMMOTH = registerEntity("mammoth",
			FabricEntityType.Builder.createMob(Mammoth::new, MobCategory.CREATURE, mob -> mob
					.defaultAttributes(Mammoth::createAttributes)
					.spawnPlacement(SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Animal::checkAnimalSpawnRules))
					.sized(2.2F, 2.3F).eyeHeight(1.9F).clientTrackingRange(10));
	public static final EntityType<Triceratops> TRICERATOPS = registerEntity("triceratops",
			FabricEntityType.Builder.createMob(Triceratops::new, MobCategory.CREATURE, mob -> mob
					.defaultAttributes(Triceratops::createAttributes)
					.spawnPlacement(SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Animal::checkAnimalSpawnRules))
					.sized(2.2F, 2.4F).eyeHeight(1.6F).clientTrackingRange(10));
	// The T-Rex is a monster, but it lives outside in the daytime like the animals (so it uses the CREATURE spawn group).
	public static final EntityType<TRex> TREX = registerEntity("trex",
			FabricEntityType.Builder.createMob(TRex::new, MobCategory.CREATURE, mob -> mob
					.defaultAttributes(TRex::createAttributes)
					.spawnPlacement(SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, SpawnRules::checkHunterSpawnRules))
					.sized(3.0F, 5.0F).eyeHeight(4.3F).clientTrackingRange(10));
	// Raptors hunt like the T-Rex, so they spawn the same way.
	public static final EntityType<Raptor> RAPTOR = registerEntity("raptor",
			FabricEntityType.Builder.createMob(Raptor::new, MobCategory.CREATURE, mob -> mob
					.defaultAttributes(Raptor::createAttributes)
					.spawnPlacement(SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, SpawnRules::checkHunterSpawnRules))
					.sized(0.8F, 1.6F).eyeHeight(1.4F).clientTrackingRange(10));

	// The Spinosaurus hunts like the T-Rex, so it spawns the same way (on the river banks and swamp grass).
	public static final EntityType<Spinosaurus> SPINOSAURUS = registerEntity("spinosaurus",
			FabricEntityType.Builder.createMob(Spinosaurus::new, MobCategory.CREATURE, mob -> mob
					.defaultAttributes(Spinosaurus::createAttributes)
					.spawnPlacement(SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, SpawnRules::checkHunterSpawnRules))
					.sized(3.2F, 6.0F).eyeHeight(4.6F).clientTrackingRange(10));
	public static final EntityType<Mosasaurus> MOSASAURUS = registerEntity("mosasaurus",
			FabricEntityType.Builder.createMob(Mosasaurus::new, MobCategory.WATER_CREATURE, mob -> mob
					.defaultAttributes(Mosasaurus::createAttributes)
					.spawnPlacement(SpawnPlacementTypes.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mosasaurus::checkMosasaurusSpawnRules))
					.sized(3.0F, 1.6F).eyeHeight(0.9F).clientTrackingRange(10));

	// --- Tranquilizer gun ---
	/** The "Asleep" effect a Sleeping Dart gives. */
	public static final Holder<MobEffect> ASLEEP = Registry.registerForHolder(BuiltInRegistries.MOB_EFFECT, JurassicCages.id("asleep"), new AsleepEffect());
	public static final EntityType<SleepingDart> SLEEPING_DART_ENTITY = registerEntity("sleeping_dart",
			EntityType.Builder.<SleepingDart>of(SleepingDart::new, MobCategory.MISC).sized(0.25F, 0.25F).clientTrackingRange(4).updateInterval(10));

	// --- Items ---
	public static final Item MAMMOTH_SPAWN_EGG = registerItem("mammoth_spawn_egg", SpawnEggItem::new, new Item.Properties().spawnEgg(MAMMOTH));
	public static final Item TREX_SPAWN_EGG = registerItem("trex_spawn_egg", SpawnEggItem::new, new Item.Properties().spawnEgg(TREX));
	public static final Item TRICERATOPS_SPAWN_EGG = registerItem("triceratops_spawn_egg", SpawnEggItem::new, new Item.Properties().spawnEgg(TRICERATOPS));
	public static final Item RAPTOR_SPAWN_EGG = registerItem("raptor_spawn_egg", SpawnEggItem::new, new Item.Properties().spawnEgg(RAPTOR));
	public static final Item SPINOSAURUS_SPAWN_EGG = registerItem("spinosaurus_spawn_egg", SpawnEggItem::new, new Item.Properties().spawnEgg(SPINOSAURUS));
	public static final Item MOSASAURUS_SPAWN_EGG = registerItem("mosasaurus_spawn_egg", SpawnEggItem::new, new Item.Properties().spawnEgg(MOSASAURUS));
	public static final Item TRANQUILIZER_GUN = registerItem("tranquilizer_gun", TranquilizerGunItem::new, new Item.Properties().stacksTo(1));
	public static final Item SLEEPING_DART = registerItem("sleeping_dart", Item::new, new Item.Properties());
	public static final Item CAGE = registerItem("cage", CageItem::new, new Item.Properties().stacksTo(Balance.CAGE_STACK_SIZE));

	private ModContent() {
	}

	private static <T extends Item> T registerItem(String name, Function<Item.Properties, T> factory, Item.Properties properties) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, JurassicCages.id(name));
		return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(properties.setId(key)));
	}

	private static <T extends Entity> EntityType<T> registerEntity(String name, EntityType.Builder<T> builder) {
		ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, JurassicCages.id(name));
		return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
	}

	public static void init() {
		// Mammoths live in snowy places, next to all the normal mobs.
		BiomeModifications.addSpawn(BiomeSelectors.tag(ConventionalBiomeTags.IS_SNOWY), MobCategory.CREATURE, MAMMOTH,
				Balance.MAMMOTH_SPAWN_WEIGHT, Balance.MAMMOTH_GROUP_MIN, Balance.MAMMOTH_GROUP_MAX);
		// Triceratops herds live in plains, savannas and forests.
		BiomeModifications.addSpawn(BiomeSelectors.tag(ConventionalBiomeTags.IS_PLAINS)
						.or(BiomeSelectors.tag(ConventionalBiomeTags.IS_SAVANNA))
						.or(BiomeSelectors.tag(ConventionalBiomeTags.IS_FOREST)),
				MobCategory.CREATURE, TRICERATOPS, Balance.TRICERATOPS_SPAWN_WEIGHT, Balance.TRICERATOPS_GROUP_MIN, Balance.TRICERATOPS_GROUP_MAX);
		// T-Rexes live in jungles, plains and savannas.
		BiomeModifications.addSpawn(BiomeSelectors.tag(ConventionalBiomeTags.IS_JUNGLE)
						.or(BiomeSelectors.tag(ConventionalBiomeTags.IS_PLAINS))
						.or(BiomeSelectors.tag(ConventionalBiomeTags.IS_SAVANNA)),
				MobCategory.CREATURE, TREX, Balance.TREX_SPAWN_WEIGHT, Balance.TREX_GROUP_MIN, Balance.TREX_GROUP_MAX);
		// Raptor packs live in jungles, deserts, badlands and forests.
		BiomeModifications.addSpawn(BiomeSelectors.tag(ConventionalBiomeTags.IS_JUNGLE)
						.or(BiomeSelectors.tag(ConventionalBiomeTags.IS_DESERT))
						.or(BiomeSelectors.tag(ConventionalBiomeTags.IS_BADLANDS))
						.or(BiomeSelectors.tag(ConventionalBiomeTags.IS_FOREST)),
				MobCategory.CREATURE, RAPTOR, Balance.RAPTOR_SPAWN_WEIGHT, Balance.RAPTOR_GROUP_MIN, Balance.RAPTOR_GROUP_MAX);

		// Catching a mob runs before the mob's own right-click (so a villager doesn't open trading instead).
		UseEntityCallback.EVENT.register((player, level, hand, entity, hitResult) -> {
			ItemStack stack = player.getItemInHand(hand);
			if (player.isSpectator() || !stack.is(CAGE) || CageItem.isFull(stack) || !CageItem.canCatch(entity)) {
				return InteractionResult.PASS;
			}
			return CageItem.catchMob(player, hand, stack, (Mob) entity);
		});

		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.SPAWN_EGGS).register(output -> {
			output.accept(MAMMOTH_SPAWN_EGG);
			output.accept(TREX_SPAWN_EGG);
			output.accept(TRICERATOPS_SPAWN_EGG);
			output.accept(RAPTOR_SPAWN_EGG);
			output.accept(SPINOSAURUS_SPAWN_EGG);
			output.accept(MOSASAURUS_SPAWN_EGG);
		});
		// The Spinosaurus lives alone by rivers and in swamps.
		BiomeModifications.addSpawn(BiomeSelectors.tag(ConventionalBiomeTags.IS_RIVER).or(BiomeSelectors.tag(ConventionalBiomeTags.IS_SWAMP)),
				MobCategory.CREATURE, SPINOSAURUS, Balance.SPINOSAURUS_SPAWN_WEIGHT, 1, 1);
		// The Mosasaurus lives alone in deep oceans.
		BiomeModifications.addSpawn(BiomeSelectors.tag(ConventionalBiomeTags.IS_DEEP_OCEAN), MobCategory.WATER_CREATURE, MOSASAURUS,
				Balance.MOSASAURUS_SPAWN_WEIGHT, 1, 1);

		// A sleeping mob wakes up when something hurts it.
		ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, baseDamage, damageTaken, blocked) -> {
			if (damageTaken > 0.0F && entity.hasEffect(ASLEEP)) {
				entity.removeEffect(ASLEEP);
			}
		});

		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(output -> {
			output.accept(CAGE);
			output.accept(TRANQUILIZER_GUN);
			output.accept(SLEEPING_DART);
		});
	}
}
