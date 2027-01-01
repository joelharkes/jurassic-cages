package com.jurassiccages.gametest;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;

import com.jurassiccages.JurassicCages;
import com.jurassiccages.ModContent;
import com.jurassiccages.entity.Raptor;
import com.jurassiccages.entity.Spinosaurus;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;

import com.mojang.blaze3d.platform.InputConstants;

/**
 * "Robot player": makes a flat creative world and takes screenshots, so Claude can see the game.
 * Add commands and screenshots here for each new thing the mod adds (give the item, summon the mob, ...).
 */
public class LookTest implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		if (!shouldRun("dinos")) {
			return;
		}
		lookAtDinoPark(context);
		findWildDinoPark(context);
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			world.getConnection().waitForChunksDownload();
			world.getServer().runCommand("time set noon");
			world.getServer().runCommand("weather clear");
			world.getServer().runCommand("gamerule spawn_mobs false");
			world.getServer().runCommand("tp @a 0 -60 0 0 0");
			world.getServer().runCommand("summon jurassic_cages:mammoth 2.5 -60 8 {NoAI:1b,Rotation:[150f,0f]}");
			world.getServer().runCommand("summon jurassic_cages:mammoth -2.5 -60 8 {NoAI:1b,Age:-24000,AgeLocked:1b,Rotation:[210f,0f]}");
			world.getServer().runCommand("item replace entity @a hotbar.0 with jurassic_cages:cage 4");
			world.getServer().runCommand("item replace entity @a hotbar.1 with jurassic_cages:mammoth_spawn_egg");
			context.getInput().lookAt(0, 10);
			context.waitTicks(60);
			context.takeScreenshot(TestScreenshotOptions.of("mammoths"));

			world.getServer().runCommand("tp @a 8 -59 8 90 10");
			context.waitTicks(20);
			context.takeScreenshot(TestScreenshotOptions.of("mammoth_side"));

			// Catch the big mammoth with a cage (right-click it).
			world.getServer().runCommand("tp @a 2.5 -60 4.5 0 0");
			context.getInput().lookAt(0, 15);
			context.waitTicks(10);
			context.getInput().pressMouse(InputConstants.MOUSE_BUTTON_RIGHT);
			context.waitTicks(20);
			context.takeScreenshot(TestScreenshotOptions.of("caught"));

			// Let it out again: the full cage went to the first free slot (slot 3), right-click the ground.
			context.getInput().lookAt(-60, 40);
			context.getInput().pressKey(InputConstants.KEY_3);
			context.waitTicks(5);
			context.getInput().pressMouse(InputConstants.MOUSE_BUTTON_RIGHT);
			context.waitTicks(30);
			context.getInput().lookAt(-60, 15);
			context.waitTicks(5);
			context.takeScreenshot(TestScreenshotOptions.of("released"));

			// The T-Rex: one standing still to look at, from the side and from the front.
			world.getServer().runCommand("kill @e[type=jurassic_cages:mammoth]");
			world.getServer().runCommand("summon jurassic_cages:trex 0 -60 26 {NoAI:1b,Rotation:[90f,0f]}");
			world.getServer().runCommand("tp @a 0 -60 9 0 0");
			context.getInput().lookAt(0, -5);
			context.waitTicks(30);
			context.takeScreenshot(TestScreenshotOptions.of("trex_side"));

			world.getServer().runCommand("tp @a -16 -58 26 -90 5");
			context.waitTicks(20);
			context.takeScreenshot(TestScreenshotOptions.of("trex_front"));

			// The Triceratops: a grown-up and a baby, from the side and from the front.
			world.getServer().runCommand("kill @e[type=jurassic_cages:trex]");
			world.getServer().runCommand("summon jurassic_cages:triceratops 2 -60 10 {NoAI:1b,Rotation:[90f,0f]}");
			world.getServer().runCommand("summon jurassic_cages:triceratops -3 -60 11 {NoAI:1b,Age:-24000,AgeLocked:1b,Rotation:[90f,0f]}");
			world.getServer().runCommand("tp @a 0 -60 2 0 0");
			context.getInput().lookAt(0, 10);
			context.waitTicks(30);
			context.takeScreenshot(TestScreenshotOptions.of("triceratops_side"));

			world.getServer().runCommand("tp @a -5 -59 10 -100 15");
			context.waitTicks(20);
			context.takeScreenshot(TestScreenshotOptions.of("triceratops_front"));

			// The Raptor pack, from the side and from the front.
			world.getServer().runCommand("kill @e[type=jurassic_cages:triceratops]");
			world.getServer().runCommand("summon jurassic_cages:raptor 0 -60 6 {NoAI:1b,Rotation:[90f,0f]}");
			world.getServer().runCommand("summon jurassic_cages:raptor 2.5 -60 8 {NoAI:1b,Rotation:[70f,0f]}");
			world.getServer().runCommand("summon jurassic_cages:raptor -2.5 -60 7.5 {NoAI:1b,Rotation:[120f,0f]}");
			world.getServer().runCommand("tp @a 0 -60 1 0 0");
			context.getInput().lookAt(0, 15);
			context.waitTicks(30);
			context.takeScreenshot(TestScreenshotOptions.of("raptor_side"));

			world.getServer().runCommand("tp @a -3.5 -59.5 6 -100 15");
			context.waitTicks(20);
			context.takeScreenshot(TestScreenshotOptions.of("raptor_front"));

			// Tranquilizer gun: shoot a walking Raptor. It must fall asleep and stop moving.
			world.getServer().runCommand("kill @e[type=jurassic_cages:raptor]");
			world.getServer().runCommand("summon jurassic_cages:raptor 0 -60 5 {Rotation:[180f,0f]}");
			world.getServer().runCommand("tp @a 0 -60 0 0 0");
			world.getServer().runCommand("item replace entity @a hotbar.8 with jurassic_cages:tranquilizer_gun");
			world.getServer().runCommand("item replace entity @a hotbar.7 with jurassic_cages:sleeping_dart 8");
			context.getInput().pressKey(InputConstants.KEY_9);
			context.getInput().lookAt(0, 12);
			context.waitTicks(3);
			context.getInput().pressMouse(InputConstants.MOUSE_BUTTON_RIGHT);
			context.waitTicks(20);
			context.takeScreenshot(TestScreenshotOptions.of("raptor_asleep"));
			Vec3 before = world.getServer().computeOnServer(server -> raptor(server).position());
			boolean asleep = world.getServer().computeOnServer(server -> raptor(server).hasEffect(ModContent.ASLEEP));
			context.waitTicks(60);
			Vec3 after = world.getServer().computeOnServer(server -> raptor(server).position());
			if (!asleep || before.distanceTo(after) > 0.01) {
				throw new AssertionError("Raptor should be asleep and still: asleep=" + asleep + " moved=" + before.distanceTo(after));
			}

			// Mosasaurus: build a glass pool full of water and look at one from above.
			world.getServer().runCommand("kill @e[type=jurassic_cages:raptor]");
			world.getServer().runCommand("fill -11 -63 7 11 -56 31 glass");
			world.getServer().runCommand("fill -10 -63 8 10 -56 30 water");
			world.getServer().runCommand("summon jurassic_cages:mosasaurus 0 -61 19 {NoAI:1b,Rotation:[60f,0f]}");
			world.getServer().runCommand("tp @a 3 -52 10 0 0");
			context.getInput().lookAt(10, 45);
			context.waitTicks(60);
			context.takeScreenshot(TestScreenshotOptions.of("mosasaurus"));

			// Sit in a boat on the pool. A hunting Mosasaurus must bite the player out of the boat.
			world.getServer().runCommand("kill @e[type=jurassic_cages:mosasaurus]");
			world.getServer().runCommand("summon minecraft:oak_boat 0 -56 12");
			world.getServer().runCommand("ride @p mount @e[type=minecraft:oak_boat,limit=1]");
			world.getServer().runCommand("summon jurassic_cages:mosasaurus 0 -61 24");
			context.waitTicks(5);
			if (!world.getServer().computeOnServer(server -> player(server).isPassenger())) {
				throw new AssertionError("The player should start in the boat");
			}
			world.getServer().waitFor(server -> !player(server).isPassenger(), 400);
			context.takeScreenshot(TestScreenshotOptions.of("mosasaurus_bite"));

			// Spinosaurus next to a T-Rex, on land behind the pool, to compare sizes.
			world.getServer().runCommand("kill @e[type=jurassic_cages:mosasaurus]");
			world.getServer().runCommand("summon jurassic_cages:spinosaurus -8 -60 -14 {NoAI:1b,Rotation:[90f,0f]}");
			world.getServer().runCommand("summon jurassic_cages:trex 8 -60 -14 {NoAI:1b,Rotation:[90f,0f]}");
			world.getServer().runCommand("tp @a 0 -59 -40 0 0");
			context.getInput().lookAt(0, -8);
			context.waitTicks(40);
			context.takeScreenshot(TestScreenshotOptions.of("spinosaurus_and_trex"));

			world.getServer().runCommand("tp @a -22 -58 -12 -100 0");
			context.waitTicks(20);
			context.takeScreenshot(TestScreenshotOptions.of("spinosaurus_front"));

			// Spinosaurus in the pool (8 deep): it must sink to the bottom, not float.
			world.getServer().runCommand("kill @e[type=jurassic_cages:spinosaurus]");
			world.getServer().runCommand("kill @e[type=jurassic_cages:trex]");
			world.getServer().runCommand("tp @a 0 -59 -40 0 0");
			world.getServer().runCommand("summon jurassic_cages:spinosaurus 0 -57 20");
			context.waitTicks(80);
			double bottomY = world.getServer().computeOnServer(server -> spinosaurus(server).getY());
			if (bottomY > -61.0) {
				throw new AssertionError("Spinosaurus should sink to the bottom of the pool, but it is at y=" + bottomY);
			}
			world.getServer().runCommand("tp @a -9 -60 19 -90 0");
			context.getInput().lookAt(-90, 0);
			context.waitTicks(10);
			context.takeScreenshot(TestScreenshotOptions.of("spinosaurus_underwater"));

			// A player swimming high above it: it must swim up. (Resistance so the robot survives the bites.)
			world.getServer().runCommand("effect give @a resistance 60 4 true");
			world.getServer().runCommand("effect give @a water_breathing 60 0 true");
			world.getServer().runCommand("tp @a 0 -56.5 20 0 90");
			context.waitTicks(60);
			double upY = world.getServer().computeOnServer(server -> spinosaurus(server).getY());
			context.takeScreenshot(TestScreenshotOptions.of("spinosaurus_swims_up"));
			if (upY < bottomY + 0.5) {
				throw new AssertionError("Spinosaurus should swim up to the player: bottom y=" + bottomY + ", now y=" + upY);
			}
		}
	}

	/** build.gradle has a run for each part of the tests, so two can run at the same time. */
	static boolean shouldRun(String part) {
		return part.equals(System.getProperty("jurassic_cages.test", "dinos"));
	}

	/** Places a dino park in a flat world. The Triceratops must be in its cage and stay there. */
	private static void lookAtDinoPark(ClientGameTestContext context) {
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			world.getConnection().waitForChunksDownload();
			world.getServer().runCommand("time set noon");
			world.getServer().runCommand("weather clear");
			world.getServer().runCommand("gamerule spawn_mobs false");
			world.getServer().runCommand("place template jurassic_cages:dino_park 0 -61 0");
			for (String[] shot : new String[][] {
					{"dino_park_gate", "12 -59 30 180 5"},
					{"dino_park_above", "13 -42 32 180 50"},
					{"dino_park_closed_cage", "5.5 -60 15 180 0"},
					{"dino_park_broken_cage", "5 -58 12 -125 0"},
					{"dino_park_hut", "17.5 -60 15.5 -90 15"}}) {
				world.getServer().runCommand("gamemode spectator @a");
				world.getServer().runCommand("tp @a " + shot[1]);
				context.waitTicks(40);
				context.takeScreenshot(TestScreenshotOptions.of(shot[0]));
			}
			world.getServer().runCommand("tp @a 2.5 -59 7.5 -140 10");
			context.waitTicks(20);
			context.takeScreenshot(TestScreenshotOptions.of("dino_park_triceratops"));

			// The chest always has a cage and darts.
			world.getServer().runCommand("gamemode creative @a");
			world.getServer().runCommand("loot give @a loot jurassic_cages:chests/dino_park");
			context.waitTicks(5);
			if (!world.getServer().computeOnServer(server -> player(server).getInventory().contains(stack -> stack.is(ModContent.CAGE))
					&& player(server).getInventory().contains(stack -> stack.is(ModContent.SLEEPING_DART)))) {
				throw new AssertionError("The dino park chest should have a cage and Sleeping Darts");
			}

			// The button opens the cage door, but the Triceratops is too big to walk out.
			world.getServer().runCommand("clear @a");
			world.getServer().runCommand("tp @a 6.5 -60 12 180 3");
			context.getInput().lookAt(180, 3);
			context.waitTicks(10);
			context.getInput().pressMouse(InputConstants.MOUSE_BUTTON_RIGHT);
			context.waitTicks(5);
			if (!world.getServer().computeOnServer(server -> server.overworld().getBlockState(new BlockPos(5, -60, 9)).getValue(BlockStateProperties.OPEN))) {
				throw new AssertionError("The button should open the cage door");
			}
			context.waitTicks(60);
			Vec3 dino = world.getServer().computeOnServer(server -> server.overworld().getEntities(ModContent.TRICERATOPS, e -> true).getFirst().position());
			if (dino.x < 2 || dino.x > 9 || dino.z < 2 || dino.z > 9) {
				throw new AssertionError("The Triceratops should stay in its cage, but it is at " + dino);
			}
		}
	}

	/** Makes a normal world and flies to the nearest dino park, to check that the world makes them by itself. */
	private static void findWildDinoPark(ClientGameTestContext context) {
		try (TestSingleplayerContext world = context.worldBuilder().setUseConsistentSettings(false)
				.adjustSettings(settings -> settings.setSeed("65")).create()) {
			world.getServer().runCommand("time set noon");
			world.getServer().runCommand("gamemode spectator @a");
			BlockPos park = world.getServer().computeOnServer(server -> server.overworld().findNearestMapStructure(
					TagKey.create(Registries.STRUCTURE, JurassicCages.id("dino_park")), BlockPos.ZERO, 100, false));
			if (park == null) {
				throw new AssertionError("No dino park found in a normal world");
			}
			System.out.println("Wild dino park at " + park);
			world.getServer().runCommand("tp @a " + park.getX() + " 120 " + park.getZ() + " 0 60");
			context.waitTicks(200);
			int ground = world.getServer().computeOnServer(server -> server.overworld().getEntities(ModContent.TRICERATOPS, e -> e.isPersistenceRequired()).getFirst().getBlockY());
			world.getServer().runCommand("tp @a " + (park.getX() - 25) + " " + (ground + 22) + " " + (park.getZ() - 25) + " -45 35");
			context.waitTicks(100);
			context.takeScreenshot(TestScreenshotOptions.of("dino_park_wild"));
		}
	}

	private static ServerPlayer player(MinecraftServer server) {
		return server.getPlayerList().getPlayers().getFirst();
	}

	private static Spinosaurus spinosaurus(MinecraftServer server) {
		return server.overworld().getEntities(ModContent.SPINOSAURUS, e -> true).getFirst();
	}

	private static Raptor raptor(MinecraftServer server) {
		return server.overworld().getEntities(ModContent.RAPTOR, e -> true).getFirst();
	}
}
