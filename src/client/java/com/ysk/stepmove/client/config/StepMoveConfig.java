package com.ysk.stepmove.client.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Client settings, stored as {@code config/step_move_config.json}.
 * Field names are the JSON keys, kept compatible with files written by 1.3.x.
 */
public final class StepMoveConfig {
	public static final double MIN_STRENGTH = 0.0;
	public static final double MAX_STRENGTH = 10.0;
	public static final long MIN_DOUBLE_TAP_TIMEOUT = 100;
	public static final long MAX_DOUBLE_TAP_TIMEOUT = 1000;
	public static final long MIN_HOLD_PREVENTION = 50;
	public static final long MAX_HOLD_PREVENTION = 500;

	private static final Logger LOGGER = LoggerFactory.getLogger("stepmove");
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final String FILE_NAME = "step_move_config.json";

	private static StepMoveConfig current = new StepMoveConfig();

	public static final class KeyStepConfig {
		public boolean enabled = true;
		public double strength;

		public KeyStepConfig() {
		}

		public KeyStepConfig(boolean enabled, double strength) {
			this.enabled = enabled;
			this.strength = strength;
		}
	}

	public static final class KeyStepConfigs {
		public KeyStepConfig stepW = new KeyStepConfig(true, 5.0);
		public KeyStepConfig stepA = new KeyStepConfig(true, 4.0);
		public KeyStepConfig stepS = new KeyStepConfig(true, 10.0);
		public KeyStepConfig stepD = new KeyStepConfig(true, 4.0);
	}

	public KeyStepConfigs keyStepConfigs = new KeyStepConfigs();
	/** Maximum gap between the two taps, in milliseconds. */
	public long doubleTapTimeout = 300;
	/** Minimum gap between the two taps, in milliseconds. */
	public long holdPreventionTime = 100;
	public boolean disableWhileSneaking = true;
	public boolean disableInAir = true;
	public boolean enableInCreative = true;

	public static StepMoveConfig get() {
		return current;
	}

	/** Replaces missing sections with defaults and clamps values into range. */
	public StepMoveConfig sanitize() {
		KeyStepConfigs defaults = new KeyStepConfigs();
		if (keyStepConfigs == null) keyStepConfigs = defaults;
		keyStepConfigs.stepW = sanitize(keyStepConfigs.stepW, defaults.stepW);
		keyStepConfigs.stepA = sanitize(keyStepConfigs.stepA, defaults.stepA);
		keyStepConfigs.stepS = sanitize(keyStepConfigs.stepS, defaults.stepS);
		keyStepConfigs.stepD = sanitize(keyStepConfigs.stepD, defaults.stepD);
		doubleTapTimeout = clamp(doubleTapTimeout, MIN_DOUBLE_TAP_TIMEOUT, MAX_DOUBLE_TAP_TIMEOUT);
		holdPreventionTime = clamp(holdPreventionTime, MIN_HOLD_PREVENTION, MAX_HOLD_PREVENTION);
		return this;
	}

	private static KeyStepConfig sanitize(KeyStepConfig value, KeyStepConfig fallback) {
		if (value == null) return fallback;
		value.strength = Double.isFinite(value.strength)
				? Math.clamp(value.strength, MIN_STRENGTH, MAX_STRENGTH)
				: fallback.strength;
		return value;
	}

	private static long clamp(long value, long min, long max) {
		return Math.clamp(value, min, max);
	}

	public static Path path() {
		return FabricLoader.getInstance().getConfigDir().resolve(FILE_NAME);
	}

	public static void load() {
		current = read(path());
	}

	static StepMoveConfig read(Path path) {
		if (!Files.exists(path)) return new StepMoveConfig();
		try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
			StepMoveConfig loaded = GSON.fromJson(reader, StepMoveConfig.class);
			return (loaded == null ? new StepMoveConfig() : loaded).sanitize();
		} catch (IOException | JsonParseException e) {
			LOGGER.warn("Could not read {}, using defaults", path, e);
			return new StepMoveConfig();
		}
	}

	public static void save() {
		write(path(), current.sanitize());
	}

	static void write(Path path, StepMoveConfig config) {
		try {
			Files.createDirectories(path.getParent());
			try (Writer writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
				GSON.toJson(config, writer);
			}
		} catch (IOException e) {
			LOGGER.error("Could not save {}", path, e);
		}
	}
}
