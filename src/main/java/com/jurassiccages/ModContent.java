package com.jurassiccages;

import com.jurassiccages.cage.CageItem;
import com.jurassiccages.entity.Mammoth;
import com.jurassiccages.entity.Mosasaurus;
import com.jurassiccages.entity.Raptor;
import com.jurassiccages.entity.SpawnRules;
import com.jurassiccages.entity.Spinosaurus;
import com.jurassiccages.entity.TRex;
import com.jurassiccages.entity.Triceratops;
import com.jurassiccages.king.DinoKing;
import com.jurassiccages.king.EmptyTemples;
import com.jurassiccages.king.MammothKing;
import com.jurassiccages.king.MosasaurusKing;
import com.jurassiccages.king.RaptorKing;
import com.jurassiccages.king.SpinosaurusKing;
import com.jurassiccages.king.TRexKing;
import com.jurassiccages.king.TriceratopsKing;
import com.jurassiccages.tranq.AsleepEffect;
import com.jurassiccages.tranq.SleepingDart;
import com.jurassiccages.tranq.TranquilizerGunItem;

import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.networking.v1.EntityTrackingEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityType;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalBiomeTags;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.item.equipment.Equippable;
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

	// --- Dino kings: the same hitbox as the normal dino, the SCALE attribute makes them bigger. They only live in temples. ---
	public static final EntityType<TRexKing> TREX_KING = registerEntity("trex_king",
			FabricEntityType.Builder.createMob(TRexKing::new, MobCategory.CREATURE, mob -> mob.defaultAttributes(TRexKing::createAttributes))
					.sized(3.0F, 5.0F).eyeHeight(4.3F).clientTrackingRange(10));
	public static final EntityType<RaptorKing> RAPTOR_KING = registerEntity("raptor_king",
			FabricEntityType.Builder.createMob(RaptorKing::new, MobCategory.CREATURE, mob -> mob.defaultAttributes(RaptorKing::createAttributes))
					.sized(0.8F, 1.6F).eyeHeight(1.4F).clientTrackingRange(10));
	public static final EntityType<TriceratopsKing> TRICERATOPS_KING = registerEntity("triceratops_king",
			FabricEntityType.Builder.createMob(TriceratopsKing::new, MobCategory.CREATURE, mob -> mob.defaultAttributes(TriceratopsKing::createAttributes))
					.sized(2.2F, 2.4F).eyeHeight(1.6F).clientTrackingRange(10));
	public static final EntityType<MammothKing> MAMMOTH_KING = registerEntity("mammoth_king",
			FabricEntityType.Builder.createMob(MammothKing::new, MobCategory.CREATURE, mob -> mob.defaultAttributes(MammothKing::createAttributes))
					.sized(2.2F, 2.3F).eyeHeight(1.9F).clientTrackingRange(10));
	public static final EntityType<SpinosaurusKing> SPINOSAURUS_KING = registerEntity("spinosaurus_king",
			FabricEntityType.Builder.createMob(SpinosaurusKing::new, MobCategory.CREATURE, mob -> mob.defaultAttributes(SpinosaurusKing::createAttributes))
					.sized(3.2F, 6.0F).eyeHeight(4.6F).clientTrackingRange(10));
	public static final EntityType<MosasaurusKing> MOSASAURUS_KING = registerEntity("mosasaurus_king",
			FabricEntityType.Builder.createMob(MosasaurusKing::new, MobCategory.WATER_CREATURE, mob -> mob.defaultAttributes(MosasaurusKing::createAttributes))
					.sized(3.0F, 1.6F).eyeHeight(0.9F).clientTrackingRange(10));

	// --- Tranquilizer gun ---
	/** The "Asleep" effect a Sleeping Dart gives. */
	public static final Holder<MobEffect> ASLEEP = Registry.registerForHolder(BuiltInRegistries.MOB_EFFECT, JurassicCages.id("asleep"), new AsleepEffect());
	public static final EntityType<SleepingDart> SLEEPING_DART_ENTITY = registerEntity("sleeping_dart",
			EntityType.Builder.<SleepingDart>of(SleepingDart::new, MobCategory.MISC).sized(0.25F, 0.25F).clientTrackingRange(4).updateInterval(10));

	// --- Items ---
	public static final Item MAMMOTH_SPAWN_EGG = registerItem("mammoth_spawn_egg", SpawnEggItem::new, new Item.Properties().spawns(MAMMOTH));
	public static final Item TREX_SPAWN_EGG = registerItem("trex_spawn_egg", SpawnEggItem::new, new Item.Properties().spawns(TREX));
	public static final Item TRICERATOPS_SPAWN_EGG = registerItem("triceratops_spawn_egg", SpawnEggItem::new, new Item.Properties().spawns(TRICERATOPS));
	public static final Item RAPTOR_SPAWN_EGG = registerItem("raptor_spawn_egg", SpawnEggItem::new, new Item.Properties().spawns(RAPTOR));
	public static final Item SPINOSAURUS_SPAWN_EGG = registerItem("spinosaurus_spawn_egg", SpawnEggItem::new, new Item.Properties().spawns(SPINOSAURUS));
	public static final Item MOSASAURUS_SPAWN_EGG = registerItem("mosasaurus_spawn_egg", SpawnEggItem::new, new Item.Properties().spawns(MOSASAURUS));
	public static final Item TREX_KING_SPAWN_EGG = registerItem("trex_king_spawn_egg", SpawnEggItem::new, new Item.Properties().spawns(TREX_KING));
	public static final Item RAPTOR_KING_SPAWN_EGG = registerItem("raptor_king_spawn_egg", SpawnEggItem::new, new Item.Properties().spawns(RAPTOR_KING));
	public static final Item TRICERATOPS_KING_SPAWN_EGG = registerItem("triceratops_king_spawn_egg", SpawnEggItem::new, new Item.Properties().spawns(TRICERATOPS_KING));
	public static final Item MAMMOTH_KING_SPAWN_EGG = registerItem("mammoth_king_spawn_egg", SpawnEggItem::new, new Item.Properties().spawns(MAMMOTH_KING));
	public static final Item SPINOSAURUS_KING_SPAWN_EGG = registerItem("spinosaurus_king_spawn_egg", SpawnEggItem::new, new Item.Properties().spawns(SPINOSAURUS_KING));
	public static final Item MOSASAURUS_KING_SPAWN_EGG = registerItem("mosasaurus_king_spawn_egg", SpawnEggItem::new, new Item.Properties().spawns(MOSASAURUS_KING));
	public static final Item TRANQUILIZER_GUN = registerItem("tranquilizer_gun", TranquilizerGunItem::new, new Item.Properties().stacksTo(1));
	public static final Item SLEEPING_DART = registerItem("sleeping_dart", Item::new, new Item.Properties());
	public static final Item CAGE = registerItem("cage", CageItem::new, new Item.Properties().stacksTo(Balance.CAGE_STACK_SIZE));

	// --- Crowns: each king drops its own, and each has its own power ---
	public static final Item TREX_CROWN = registerCrown("trex_crown", Attributes.ATTACK_DAMAGE, Balance.TREX_CROWN_DAMAGE, AttributeModifier.Operation.ADD_VALUE);
	public static final Item RAPTOR_CROWN = registerCrown("raptor_crown", Attributes.MOVEMENT_SPEED, Balance.RAPTOR_CROWN_SPEED, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
	public static final Item TRICERATOPS_CROWN = registerCrown("triceratops_crown", Attributes.KNOCKBACK_RESISTANCE, Balance.TRICERATOPS_CROWN_KNOCKBACK_RESISTANCE, AttributeModifier.Operation.ADD_VALUE);
	public static final Item MAMMOTH_CROWN = registerCrown("mammoth_crown", Attributes.MAX_HEALTH, Balance.MAMMOTH_CROWN_HEALTH, AttributeModifier.Operation.ADD_VALUE);
	public static final Item SPINOSAURUS_CROWN = registerCrown("spinosaurus_crown", Attributes.WATER_MOVEMENT_EFFICIENCY, Balance.SPINOSAURUS_CROWN_SWIMMING, AttributeModifier.Operation.ADD_VALUE);
	public static final Item MOSASAURUS_CROWN = registerCrown("mosasaurus_crown", Attributes.OXYGEN_BONUS, Balance.MOSASAURUS_CROWN_OXYGEN, AttributeModifier.Operation.ADD_VALUE);

	private ModContent() {
	}

	private static <T extends Item> T registerItem(String name, Function<Item.Properties, T> factory, Item.Properties properties) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, JurassicCages.id(name));
		return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(properties.setId(key)));
	}

	/** A crown: a golden helmet that never breaks, with one extra power while you wear it. */
	private static Item registerCrown(String name, Holder<Attribute> power, double amount, AttributeModifier.Operation operation) {
		ItemAttributeModifiers modifiers = ItemAttributeModifiers.builder()
				.add(Attributes.ARMOR, new AttributeModifier(JurassicCages.id(name + "_armor"), Balance.CROWN_ARMOR, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.HEAD)
				.add(power, new AttributeModifier(JurassicCages.id(name), amount, operation), EquipmentSlotGroup.HEAD)
				.build();
		Equippable onHead = Equippable.builder(EquipmentSlot.HEAD).setEquipSound(SoundEvents.ARMOR_EQUIP_GOLD)
				.setAsset(ResourceKey.create(EquipmentAssets.ROOT_ID, JurassicCages.id(name))).setDamageOnHurt(false).build();
		return registerItem(name, Item::new, new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant()
				.attributes(modifiers).component(DataComponents.EQUIPPABLE, onHead));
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
			if (DinoKing.isTooStrong(entity)) {
				if (player instanceof ServerPlayer serverPlayer) {
					serverPlayer.sendOverlayMessage(Component.translatable("entity.jurassic_cages.king.too_strong"));
				}
				return InteractionResult.FAIL;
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
			output.accept(TREX_KING_SPAWN_EGG);
			output.accept(RAPTOR_KING_SPAWN_EGG);
			output.accept(TRICERATOPS_KING_SPAWN_EGG);
			output.accept(MAMMOTH_KING_SPAWN_EGG);
			output.accept(SPINOSAURUS_KING_SPAWN_EGG);
			output.accept(MOSASAURUS_KING_SPAWN_EGG);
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
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.COMBAT).register(output -> {
			output.accept(TREX_CROWN);
			output.accept(RAPTOR_CROWN);
			output.accept(TRICERATOPS_CROWN);
			output.accept(MAMMOTH_CROWN);
			output.accept(SPINOSAURUS_CROWN);
			output.accept(MOSASAURUS_CROWN);
		});

		EmptyTemples.init();
		// A king that is gone doesn't leave its boss bar on your screen.
		ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
			if (entity instanceof DinoKing king) {
				king.power().hideBossBar();
				EmptyTemples.checkTemple((ServerLevel) entity.level(), entity.blockPosition());
			}
		});
		EntityTrackingEvents.STOP_TRACKING.register((entity, player) -> {
			if (entity instanceof DinoKing king) {
				king.power().hideBossBar(player);
			}
		});
		ServerEntityEvents.ENTITY_UNLOAD.register((entity, level) -> {
			if (entity instanceof DinoKing king) {
				king.power().hideBossBar();
			}
		});
	}
}
