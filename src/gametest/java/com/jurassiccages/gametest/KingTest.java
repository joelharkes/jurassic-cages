package com.jurassiccages.gametest;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;

import com.jurassiccages.Balance;
import com.jurassiccages.JurassicCages;
import com.jurassiccages.ModContent;
import com.jurassiccages.cage.CageItem;
import com.jurassiccages.entity.Raptor;
import com.jurassiccages.king.DinoKing;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.ServerLevelData;

import com.mojang.blaze3d.platform.InputConstants;

import java.util.List;
import java.util.function.Predicate;

/** "Robot player" for the dino kings and their temples: takes pictures, and checks their tricks, crowns and when you can catch them. */
public class KingTest implements FabricClientGameTest {
	private static final List<String> KINGS = List.of("trex", "raptor", "triceratops", "mammoth", "spinosaurus", "mosasaurus");

	@Override
	public void runTest(ClientGameTestContext context) {
		if (LookTest.shouldRun("wild")) {
			wildTemples(context);
		}
		if (!LookTest.shouldRun("kings")) {
			return;
		}
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			world.getConnection().waitForChunksDownload();
			run(world, "time set noon", "weather clear", "gamerule spawn_mobs false", "gamerule send_command_feedback false");
			kingsOnTheGrass(context, world);
			catchAndBeat(context, world);
			tricks(context, world);
			temples(context, world);
		}
	}

	private static void kingsOnTheGrass(ClientGameTestContext context, TestSingleplayerContext world) {
		run(world, "gamemode spectator @a");
		for (int i = 0; i < KINGS.size(); i++) {
			run(world, "summon jurassic_cages:" + KINGS.get(i) + "_king " + (i % 3 * 14 - 14) + " -60 " + (i / 3 * 16 + 14) + " {NoAI:1b,Rotation:[150f,0f]}");
		}
		run(world, "tp @a 0 -52 -6 0 15");
		context.waitTicks(40);
		context.takeScreenshot(TestScreenshotOptions.of("kings"));
		run(world, "kill @e[type=!player]", "kill @e[type=item]", "gamemode creative @a", "tp @a 0 -60 0 0 0");
		for (int i = 0; i < KINGS.size(); i++) {
			run(world, "item replace entity @a hotbar." + i + " with jurassic_cages:" + KINGS.get(i) + "_crown");
			run(world, "summon armor_stand " + (i * 1.2 - 3) + " -60 3 {Rotation:[180f,0f],equipment:{head:{id:\"jurassic_cages:" + KINGS.get(i) + "_crown\",count:1}}}");
		}
		context.waitTicks(20);
		context.takeScreenshot(TestScreenshotOptions.of("crowns"));
		run(world, "kill @e[type=!player]", "clear @a");
	}

	/** A strong king can't be caught, an almost beaten one can. A beaten king drops its crown. */
	private static void catchAndBeat(ClientGameTestContext context, TestSingleplayerContext world) {
		run(world, "summon jurassic_cages:raptor_king 0 -60 2.5 {NoAI:1b}", "item replace entity @a weapon.mainhand with jurassic_cages:cage");
		context.getInput().lookAt(0, 10);
		context.waitTicks(10);
		context.getInput().pressMouse(InputConstants.MOUSE_BUTTON_RIGHT);
		context.waitTicks(10);
		check(world, "A strong king should not fit in a cage", server -> !kings(server).isEmpty());
		world.getServer().runOnServer(server -> kings(server).getFirst().setHealth(10.0F));
		context.waitTicks(2);
		context.getInput().pressMouse(InputConstants.MOUSE_BUTTON_RIGHT);
		context.waitTicks(10);
		check(world, "An almost beaten king should fit in a cage", server -> kings(server).isEmpty());
		for (String name : KINGS) {
			run(world, "summon jurassic_cages:" + name + "_king 0 -60 8 {NoAI:1b}", "kill @e[type=jurassic_cages:" + name + "_king]");
		}
		context.waitTicks(30);
		check(world, "Every king should drop its own crown", server -> server.overworld().getEntitiesOfClass(ItemEntity.class, player(server).getBoundingBox().inflate(30),
				item -> item.getItem().getItem().toString().endsWith("_crown")).stream().map(item -> item.getItem().getItem()).distinct().count() == KINGS.size());
		run(world, "kill @e[type=item]", "kill @e[type=experience_orb]", "clear @a");
	}

	private static void tricks(ClientGameTestContext context, TestSingleplayerContext world) {
		run(world, "gamemode survival @a", "effect give @a resistance 60 4 true", "effect give @a regeneration 60 4 true");
		// Roar: pushed away.
		trick(context, world, "trex", 5);
		context.waitTicks(15);
		check(world, "The roar should push you away", server -> player(server).getZ() < -2);
		// The pack comes.
		trick(context, world, "raptor", 8);
		check(world, "The Raptor King should call two Raptors", server -> server.overworld().getEntities(ModContent.RAPTOR, Raptor::isAlive).size() == 2);
		// Stomp: up you go.
		trick(context, world, "mammoth", 5);
		context.waitTicks(6);
		check(world, "The stomp should throw you up", server -> player(server).getY() > -59);
		// A pillar between the king and the player breaks.
		run(world, "fill 0 -60 4 0 -57 4 polished_andesite");
		trick(context, world, "triceratops", 9);
		context.waitTicks(25);
		check(world, "The charge should smash the pillar", server -> server.overworld().getBlockState(new BlockPos(0, -60, 4)).is(Blocks.AIR));
		// A jump from far away.
		trick(context, world, "spinosaurus", 14);
		context.waitTicks(12);
		check(world, "The Spinosaurus King should jump to you", server -> kings(server).getFirst().getZ() < 10);
		// The whirlpool (and the boss bar).
		run(world, "kill @e[type=!player]", "fill -8 -60 -8 8 -52 24 glass", "fill -7 -59 -7 7 -52 23 water");
		run(world, "tp @a 0 -54 0 0 0", "summon jurassic_cages:mosasaurus_king 0 -57 10 {PersistenceRequired:1b}");
		context.waitTicks(20);
		double before = world.getServer().computeOnServer(server -> player(server).getY());
		world.getServer().runOnServer(server -> ((DinoKing) kings(server).getFirst()).doTrick(server.overworld(), player(server)));
		context.waitTicks(25);
		context.takeScreenshot(TestScreenshotOptions.of("whirlpool"));
		check(world, "The whirlpool should pull you down", server -> player(server).getY() < before - 0.5);
		run(world, "kill @e[type=!player]", "fill -8 -60 -8 8 -52 24 air", "gamemode spectator @a");
		context.waitTicks(5);
	}

	/** Puts a king in front of the player and makes it do its trick right now. */
	private static void trick(ClientGameTestContext context, TestSingleplayerContext world, String name, int distance) {
		run(world, "kill @e[type=!player]", "tp @a 0 -60 0 0 0", "summon jurassic_cages:" + name + "_king 0 -60 " + distance);
		context.waitTicks(2);
		world.getServer().runOnServer(server -> ((DinoKing) kings(server).getFirst()).doTrick(server.overworld(), player(server)));
		context.waitTicks(2);
	}

	/** Every temple next to each other: from the front, from above and inside. The king must stay in its hall. */
	private static void temples(ClientGameTestContext context, TestSingleplayerContext world) {
		for (int i = 0; i < KINGS.size(); i++) {
			String name = KINGS.get(i);
			int x = 100 + i * 64;
			boolean sunken = name.equals("spinosaurus");
			run(world, "tp @a " + (x + 4) + " -48 58 -160 22");
			context.waitTicks(30);
			run(world, "place template jurassic_cages:" + name + "_temple " + x + " " + (sunken ? -64 : -61) + " 0");
			context.waitTicks(30);
			context.takeScreenshot(TestScreenshotOptions.of("temple_" + name));
			run(world, "tp @a " + (x + 16) + " -30 42 180 55");
			context.waitTicks(10);
			context.takeScreenshot(TestScreenshotOptions.of("temple_" + name + "_above"));
			run(world, "tp @a " + (x + 7) + " -57 27 -145 0");
			context.waitTicks(10);
			context.takeScreenshot(TestScreenshotOptions.of("temple_" + name + "_hall"));
			check(world, "The " + name + " king should be in its hall", server -> kings(server).stream().anyMatch(king ->
					king.getType().toString().contains(name) && king.getX() > x + 2 && king.getX() < x + 31 && king.getZ() > 4 && king.getZ() < 33));
		}
	}

	/** A normal world must make every temple by itself. */
	private static void wildTemples(ClientGameTestContext context) {
		TestWorldSave save;
		try (TestSingleplayerContext world = context.worldBuilder().setUseConsistentSettings(false)
				.adjustSettings(settings -> settings.setSeed("65")).create()) {
			run(world, "time set noon", "gamemode spectator @a", "gamerule send_command_feedback false", "effect give @a night_vision infinite 0 true");
			for (String name : KINGS) {
				BlockPos temple = world.getServer().computeOnServer(server -> {
					var structure = server.registryAccess().lookupOrThrow(Registries.STRUCTURE)
							.getOrThrow(ResourceKey.create(Registries.STRUCTURE, JurassicCages.id(name + "_temple")));
					var found = server.overworld().getChunkSource().getGenerator()
							.findNearestMapStructure(server.overworld(), HolderSet.direct(structure), BlockPos.ZERO, 100, false);
					return found == null ? null : found.getFirst();
				});
				if (temple == null) {
					throw new AssertionError("No " + name + " temple found in a normal world");
				}
				System.out.println("Wild " + name + " temple at " + temple);
				run(world, "tp @a " + temple.getX() + " 130 " + temple.getZ() + " 0 60");
				world.getServer().waitFor(server -> kings(server).stream().anyMatch(king -> king.getType().toString().contains(name)), 600);
				Mob king = world.getServer().computeOnServer(server -> kings(server).stream().filter(k -> k.getType().toString().contains(name)).findFirst().orElseThrow());
				run(world, "tp @a " + (king.getX() - 28) + " " + (king.getY() + 24) + " " + (king.getZ() - 28) + " -45 32");
				context.waitTicks(80);
				context.takeScreenshot(TestScreenshotOptions.of("wild_" + name));
				comesBack(context, world, name, king);
			}
			// Beat the last king and close the world.
			run(world, "kill @e[type=jurassic_cages:" + KINGS.getLast() + "_king]");
			context.waitTicks(40);
			save = world.getWorldSave();
		}
		savedWithTheWorld(context, save);
	}

	/** Beaten, caught or just gone: the king must come back to the same place after the wait, and not earlier. */
	private static void comesBack(ClientGameTestContext context, TestSingleplayerContext world, String name, Mob king) {
		BlockPos home = king.blockPosition();
		switch (name) {
			case "raptor" -> world.getServer().runOnServer(server -> // caught with a cage
					CageItem.catchMob(player(server), InteractionHand.MAIN_HAND, new ItemStack(ModContent.CAGE), kingOf(server, name)));
			case "mammoth" -> { // already gone, like in a world from before kings came back: the wait starts when a player walks in
				world.getServer().runOnServer(server -> kingOf(server, name).discard());
				run(world, "tp @a " + home.getX() + " " + home.getY() + " " + home.getZ());
				context.waitTicks(40);
				run(world, "execute as @a at @s run tp @s ~ ~40 ~");
			}
			default -> run(world, "kill @e[type=jurassic_cages:" + name + "_king]");
		}
		if (name.equals("triceratops")) { // blocks left where the king was: it must find a spot next to them
			run(world, "fill " + home.getX() + " " + home.getY() + " " + home.getZ() + " " + home.getX() + " " + (home.getY() + 2) + " " + home.getZ() + " stone");
		}
		context.waitTicks(40);
		skipTime(world, Balance.KING_RESPAWN_TICKS - 200);
		context.waitTicks(40);
		check(world, "The " + name + " king should not be back too early", server -> kingOf(server, name) == null);
		if (name.equals("trex")) {
			run(world, "gamemode creative @a", "tp @a " + home.getX() + " " + home.getY() + " " + home.getZ());
			skipTime(world, 400);
			context.waitTicks(60);
			check(world, "A king should not come back while a player is in its temple", server -> kingOf(server, name) == null);
			run(world, "gamemode spectator @a", "execute as @a at @s run tp @s ~ ~40 ~");
		} else {
			skipTime(world, 400);
		}
		context.waitTicks(30);
		check(world, "The " + name + " king should be back in its hall", server -> kingOf(server, name) != null && kingOf(server, name).blockPosition().closerThan(home, 16));
		context.waitTicks(60);
		check(world, "There should be only one " + name + " king", server -> kings(server).stream().filter(k -> k.getType().toString().contains(name)).count() == 1);
		context.takeScreenshot(TestScreenshotOptions.of("back_" + name));
		System.out.println("The " + name + " king came back");
	}

	/** Open the world again: the temple must remember that its king comes back. */
	private static void savedWithTheWorld(ClientGameTestContext context, TestWorldSave save) {
		String name = KINGS.getLast();
		try (TestSingleplayerContext again = save.open()) {
			again.getConnection().waitForChunksDownload();
			context.waitTicks(40);
			check(again, "The king should still be gone after opening the world again", server -> kingOf(server, name) == null);
			skipTime(again, Balance.KING_RESPAWN_TICKS);
			context.waitTicks(40);
			check(again, "The king should come back after opening the world again", server -> kingOf(server, name) != null);
		}
	}

	private static void skipTime(TestSingleplayerContext world, long ticks) {
		world.getServer().runOnServer(server -> {
			ServerLevelData time = (ServerLevelData) server.overworld().getLevelData();
			time.setGameTime(time.getGameTime() + ticks);
		});
	}

	private static Mob kingOf(MinecraftServer server, String name) {
		return kings(server).stream().filter(king -> king.getType().toString().contains(name)).findFirst().orElse(null);
	}

	private static void run(TestSingleplayerContext world, String... commands) {
		for (String command : commands) {
			world.getServer().runCommand(command);
		}
	}

	private static void check(TestSingleplayerContext world, String message, Predicate<MinecraftServer> test) {
		if (!world.getServer().computeOnServer(test::test)) {
			throw new AssertionError(message);
		}
	}

	private static ServerPlayer player(MinecraftServer server) {
		return server.getPlayerList().getPlayers().getFirst();
	}

	private static List<Mob> kings(MinecraftServer server) {
		List<Mob> kings = new java.util.ArrayList<>();
		server.overworld().getAllEntities().forEach(entity -> {
			if (entity instanceof DinoKing && entity.isAlive()) {
				kings.add((Mob) entity);
			}
		});
		return kings;
	}
}
