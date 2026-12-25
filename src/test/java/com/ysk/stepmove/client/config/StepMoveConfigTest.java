package com.ysk.stepmove.client.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StepMoveConfigTest {
	@TempDir
	Path dir;

	@Test
	void missingFileGivesDefaults() {
		StepMoveConfig config = StepMoveConfig.read(dir.resolve("none.json"));
		assertEquals(300, config.doubleTapTimeout);
		assertEquals(5.0, config.keyStepConfigs.stepW.strength);
	}

	@Test
	void readsFileWrittenBy13x() throws IOException {
		Path file = dir.resolve("old.json");
		Files.writeString(file, """
				{
				  "keyStepConfigs": {
				    "stepW": {"enabled": false, "strength": 7.5},
				    "stepA": {"enabled": true, "strength": 1.0},
				    "stepS": {"enabled": true, "strength": 2.0},
				    "stepD": {"enabled": true, "strength": 3.0}
				  },
				  "doubleTapTimeout": 400,
				  "holdPreventionTime": 120,
				  "disableWhileSneaking": false,
				  "disableInAir": true,
				  "enableInCreative": false
				}
				""");
		StepMoveConfig config = StepMoveConfig.read(file);
		assertFalse(config.keyStepConfigs.stepW.enabled);
		assertEquals(7.5, config.keyStepConfigs.stepW.strength);
		assertEquals(400, config.doubleTapTimeout);
		assertEquals(120, config.holdPreventionTime);
		assertFalse(config.disableWhileSneaking);
		assertFalse(config.enableInCreative);
	}

	@Test
	void missingKeysKeepDefaults() throws IOException {
		Path file = dir.resolve("partial.json");
		Files.writeString(file, "{\"keyStepConfigs\": {\"stepW\": null}, \"disableInAir\": false}");
		StepMoveConfig config = StepMoveConfig.read(file);
		assertEquals(5.0, config.keyStepConfigs.stepW.strength);
		assertEquals(10.0, config.keyStepConfigs.stepS.strength);
		assertEquals(300, config.doubleTapTimeout);
		assertFalse(config.disableInAir);
		assertTrue(config.disableWhileSneaking);
	}

	@Test
	void outOfRangeValuesAreClamped() throws IOException {
		Path file = dir.resolve("range.json");
		Files.writeString(file, "{\"keyStepConfigs\": {\"stepA\": {\"enabled\": true, \"strength\": 99}}, "
				+ "\"doubleTapTimeout\": 5, \"holdPreventionTime\": 9999}");
		StepMoveConfig config = StepMoveConfig.read(file);
		assertEquals(StepMoveConfig.MAX_STRENGTH, config.keyStepConfigs.stepA.strength);
		assertEquals(StepMoveConfig.MIN_DOUBLE_TAP_TIMEOUT, config.doubleTapTimeout);
		assertEquals(StepMoveConfig.MAX_HOLD_PREVENTION, config.holdPreventionTime);
	}

	@Test
	void brokenJsonFallsBackToDefaults() throws IOException {
		Path file = dir.resolve("broken.json");
		Files.writeString(file, "{ not json");
		assertEquals(300, StepMoveConfig.read(file).doubleTapTimeout);
		Files.writeString(file, "");
		assertEquals(300, StepMoveConfig.read(file).doubleTapTimeout);
	}

	@Test
	void writeThenReadRoundTrips() {
		Path file = dir.resolve("sub/config.json");
		StepMoveConfig config = new StepMoveConfig();
		config.keyStepConfigs.stepD.strength = 6.25;
		config.enableInCreative = false;
		StepMoveConfig.write(file, config);
		StepMoveConfig read = StepMoveConfig.read(file);
		assertEquals(6.25, read.keyStepConfigs.stepD.strength);
		assertFalse(read.enableInCreative);
	}
}
