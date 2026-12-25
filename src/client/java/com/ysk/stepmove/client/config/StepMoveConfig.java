package com.ysk.stepmove.client.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.ysk.stepmove.client.StepDirection;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * Client settings, stored as {@code config/stepmove.json}. Field names are the JSON keys.
 * All access happens on the client thread.
 */
public final class StepMoveConfig {
	public static final double MIN_STRENGTH = 0.0;
	public static final double MAX_STRENGTH = 10.0;
	public static final long MIN_TAP_INTERVAL_LOWEST = 50;
	public static final long MIN_TAP_INTERVAL_HIGHEST = 500;
	public static final long MAX_TAP_INTERVAL_LOWEST = 100;
	public static final long MAX_TAP_INTERVAL_HIGHEST = 1000;

	private static final Logger LOGGER = LoggerFactory.getLogger("stepmove");
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final String FILE_NAME = "stepmove.json";

	private static StepMoveConfig current = new StepMoveConfig();

	public static final class Step {
		public boolean enabled = true;
		public double strength;

		@SuppressWarnings("unused") // Gson: keeps field defaults for keys missing from the file.
		private Step() {
		}

		Step(double strength) {
			this.strength = strength;
		}
	}

	public Step forward = new Step(5.0);
	public Step left = new Step(4.0);
	public Step back = new Step(10.0);
	public Step right = new Step(4.0);
	/** Longest gap between the two taps, in milliseconds. */
	public long maxTapIntervalMs = 300;
	/** Shortest gap between the two taps, in milliseconds. Filters out key chatter. */
	public long minTapIntervalMs = 100;
	public boolean disableWhileSneaking = true;
	public boolean disableInAir = true;
	public boolean enableInCreative = true;

	public static StepMoveConfig get() {
		return current;
	}

	public Step step(StepDirection direction) {
		return switch (direction) {
			case FORWARD -> forward;
			case LEFT -> left;
			case BACK -> back;
			case RIGHT -> right;
		};
	}

	/** Replaces missing sections with defaults and clamps values into range. */
	StepMoveConfig sanitize() {
		StepMoveConfig defaults = new StepMoveConfig();
		forward = sanitize(forward, defaults.forward);
		left = sanitize(left, defaults.left);
		back = sanitize(back, defaults.back);
		right = sanitize(right, defaults.right);
		minTapIntervalMs = Math.clamp(minTapIntervalMs, MIN_TAP_INTERVAL_LOWEST, MIN_TAP_INTERVAL_HIGHEST);
		// An empty window could never fire, so the longest gap is never below the shortest.
		maxTapIntervalMs = Math.clamp(maxTapIntervalMs,
				Math.max(MAX_TAP_INTERVAL_LOWEST, minTapIntervalMs), MAX_TAP_INTERVAL_HIGHEST);
		return this;
	}

	private static Step sanitize(Step value, Step fallback) {
		if (value == null) return fallback;
		value.strength = Double.isFinite(value.strength)
				? Math.clamp(value.strength, MIN_STRENGTH, MAX_STRENGTH)
				: fallback.strength;
		return value;
	}

	private static Path path() {
		return FabricLoader.getInstance().getConfigDir().resolve(FILE_NAME);
	}

	public static void load() {
		current = read(path());
	}

	public static void save() {
		write(path(), current.sanitize());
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

	/** Writes through a temporary file so a crash mid-write never leaves a truncated config. */
	static void write(Path path, StepMoveConfig config) {
		try {
			Files.createDirectories(path.getParent());
			Path tmp = path.resolveSibling(path.getFileName() + ".tmp");
			Files.writeString(tmp, GSON.toJson(config), StandardCharsets.UTF_8);
			try {
				Files.move(tmp, path, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
			} catch (AtomicMoveNotSupportedException e) {
				Files.move(tmp, path, StandardCopyOption.REPLACE_EXISTING);
			}
		} catch (IOException e) {
			LOGGER.error("Could not save {}", path, e);
		}
	}
}
