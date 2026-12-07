package com.mymod.gametest;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;

/**
 * "Robot player": makes a flat creative world and takes screenshots, so Claude can see the game.
 * Add commands and screenshots here for each new thing the mod adds (give the item, summon the mob, ...).
 */
public class LookTest implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			world.getConnection().waitForChunksDownload();
			world.getServer().runCommand("time set noon");
			world.getServer().runCommand("weather clear");
			context.getInput().lookAt(0, 0);
			context.waitTicks(40);
			context.takeScreenshot(TestScreenshotOptions.of("world"));
		}
	}
}
