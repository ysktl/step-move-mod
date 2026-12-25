package com.ysk.stepmove.client;

import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StepDirectionTest {
	private static final double EPS = 1e-9;

	private static void assertVec(double x, double z, Vec3 actual) {
		assertEquals(x, actual.x, EPS, "x");
		assertEquals(0, actual.y, EPS, "y");
		assertEquals(z, actual.z, EPS, "z");
	}

	@Test
	void facingSouth() {
		// Yaw 0 looks toward +Z; the player's left is +X.
		assertVec(0, 2, StepDirection.FORWARD.velocity(0, 2));
		assertVec(0, -2, StepDirection.BACK.velocity(0, 2));
		assertVec(2, 0, StepDirection.LEFT.velocity(0, 2));
		assertVec(-2, 0, StepDirection.RIGHT.velocity(0, 2));
	}

	@Test
	void facingEast() {
		// Yaw -90 looks toward +X.
		assertVec(3, 0, StepDirection.FORWARD.velocity(-90, 3));
		assertVec(0, 3, StepDirection.RIGHT.velocity(-90, 3));
	}

	@Test
	void stepIsAlwaysHorizontalWithFullLength() {
		for (StepDirection direction : StepDirection.values()) {
			Vec3 v = direction.velocity(37, 4);
			assertEquals(4, v.length(), EPS, direction.name());
		}
	}
}
