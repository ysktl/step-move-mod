package com.ysk.stepmove.client;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Options;
import net.minecraft.world.phys.Vec3;

import java.util.function.Function;

/** The four movement keys, bound through the player's key mappings (not raw W/A/S/D). */
public enum StepDirection {
	FORWARD(o -> o.keyUp, 1, 0),
	LEFT(o -> o.keyLeft, 0, -1),
	BACK(o -> o.keyDown, -1, 0),
	RIGHT(o -> o.keyRight, 0, 1);

	private static final StepDirection[] VALUES = values();

	private final Function<Options, KeyMapping> key;
	private final int forward;
	private final int right;

	StepDirection(Function<Options, KeyMapping> key, int forward, int right) {
		this.key = key;
		this.forward = forward;
		this.right = right;
	}

	/** The direction whose movement key is {@code mapping}, or null for any other key. */
	public static StepDirection boundTo(Options options, KeyMapping mapping) {
		for (StepDirection direction : VALUES) {
			if (direction.key.apply(options) == mapping) return direction;
		}
		return null;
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
