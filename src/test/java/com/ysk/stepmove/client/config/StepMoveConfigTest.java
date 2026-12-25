package com.ysk.stepmove.client.config;

import com.ysk.stepmove.client.StepDirection;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StepMoveConfigTest {
	@TempDir
	Path dir;

	private StepMoveConfig read(String json) throws IOException {
		Path file = dir.resolve("config.json");
		Files.writeString(file, json);
		return StepMoveConfig.read(file);
	}

	@Test
	void missingFileGivesDefaults() {
		StepMoveConfig config = StepMoveConfig.read(dir.resolve("none.json"));
		assertEquals(300, config.maxTapIntervalMs);
		assertEquals(100, config.minTapIntervalMs);
		assertEquals(5.0, config.forward.strength);
		assertEquals(4.0, config.left.strength);
		assertEquals(10.0, config.back.strength);
		assertEquals(4.0, config.right.strength);
	}

	@Test
	void stepLooksUpEachDirection() {
		StepMoveConfig config = new StepMoveConfig();
		assertSame(config.forward, config.step(StepDirection.FORWARD));
		assertSame(config.left, config.step(StepDirection.LEFT));
		assertSame(config.back, config.step(StepDirection.BACK));
		assertSame(config.right, config.step(StepDirection.RIGHT));
	}

	@Test
	void missingKeysKeepDefaults() throws IOException {
		StepMoveConfig config = read("{\"forward\": null, \"left\": {\"strength\": 2}, \"disableInAir\": false}");
		assertEquals(5.0, config.forward.strength);
		assertTrue(config.left.enabled);
		assertEquals(2.0, config.left.strength);
		assertEquals(10.0, config.back.strength);
		assertEquals(300, config.maxTapIntervalMs);
		assertFalse(config.disableInAir);
		assertTrue(config.disableWhileSneaking);
	}

	@Test
	void outOfRangeValuesAreClamped() throws IOException {
		StepMoveConfig config = read("{\"left\": {\"enabled\": true, \"strength\": 99}, "
				+ "\"back\": {\"strength\": -3}, \"maxTapIntervalMs\": 5000, \"minTapIntervalMs\": 1}");
		assertEquals(StepMoveConfig.MAX_STRENGTH, config.left.strength);
		assertEquals(StepMoveConfig.MIN_STRENGTH, config.back.strength);
		assertEquals(StepMoveConfig.MAX_TAP_INTERVAL_HIGHEST, config.maxTapIntervalMs);
		assertEquals(StepMoveConfig.MIN_TAP_INTERVAL_LOWEST, config.minTapIntervalMs);
	}

	@Test
	void tapWindowIsNeverEmpty() throws IOException {
		StepMoveConfig config = read("{\"maxTapIntervalMs\": 150, \"minTapIntervalMs\": 400}");
		assertEquals(400, config.minTapIntervalMs);
		assertEquals(400, config.maxTapIntervalMs);
	}

	@Test
	void brokenJsonFallsBackToDefaults() throws IOException {
		assertEquals(300, read("{ not json").maxTapIntervalMs);
		assertEquals(300, read("").maxTapIntervalMs);
		assertEquals(300, read("[1, 2]").maxTapIntervalMs);
	}

	@Test
	void writeThenReadRoundTrips() {
		Path file = dir.resolve("sub/config.json");
		StepMoveConfig config = new StepMoveConfig();
		config.right.strength = 6.25;
		config.back.enabled = false;
		config.enableInCreative = false;
		StepMoveConfig.write(file, config);
		StepMoveConfig.write(file, config); // overwriting an existing file works too
		StepMoveConfig read = StepMoveConfig.read(file);
		assertEquals(6.25, read.right.strength);
		assertFalse(read.back.enabled);
		assertFalse(read.enableInCreative);
		assertFalse(Files.exists(file.resolveSibling("config.json.tmp")));
	}
}
