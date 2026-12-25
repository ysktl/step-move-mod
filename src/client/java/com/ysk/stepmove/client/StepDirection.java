package com.ysk.stepmove.client;

import com.ysk.stepmove.client.config.StepMoveConfig;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Options;
import net.minecraft.world.phys.Vec3;

import java.util.function.Function;

/** The four movement keys, bound through the player's key mappings (not raw W/A/S/D). */
public enum StepDirection {
	FORWARD(o -> o.keyUp, c -> c.stepW, 1, 0),
	LEFT(o -> o.keyLeft, c -> c.stepA, 0, -1),
	BACK(o -> o.keyDown, c -> c.stepS, -1, 0),
	RIGHT(o -> o.keyRight, c -> c.stepD, 0, 1);

	private final Function<Options, KeyMapping> key;
	private final Function<StepMoveConfig.KeyStepConfigs, StepMoveConfig.KeyStepConfig> config;
	private final int forward;
	private final int right;

	StepDirection(Function<Options, KeyMapping> key,
				  Function<StepMoveConfig.KeyStepConfigs, StepMoveConfig.KeyStepConfig> config,
				  int forward, int right) {
		this.key = key;
		this.config = config;
		this.forward = forward;
		this.right = right;
	}

	public KeyMapping key(Options options) {
		return key.apply(options);
	}

	public StepMoveConfig.KeyStepConfig config(StepMoveConfig cfg) {
		return config.apply(cfg.keyStepConfigs);
	}

	/**
	 * Horizontal step velocity for a player facing {@code yawDegrees}.
	 * Uses yaw only, so looking up or down does not shorten the step.
	 */
	public Vec3 velocity(float yawDegrees, double strength) {
		double yaw = Math.toRadians(yawDegrees);
		double sin = Math.sin(yaw);
		double cos = Math.cos(yaw);
		// Minecraft: yaw 0 faces +Z; forward = (-sin, 0, cos); right = (-cos, 0, -sin).
		double x = forward * -sin + right * -cos;
		double z = forward * cos + right * -sin;
		return new Vec3(x * strength, 0, z * strength);
	}
}
