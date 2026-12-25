package com.ysk.stepmove.hover;

import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LandingSearchTest {
	private static final double EYE = 1.62;
	private static final double HEIGHT = 1.8;
	private static final double EPS = 1e-9;

	/** A world that is solid below {@code floor} and above {@code ceiling}. */
	private static Predicate<Vec3> between(double floor, double ceiling) {
		return feet -> feet.y >= floor && feet.y + HEIGHT <= ceiling;
	}

	private static Vec3 find(Vec3 eye, Vec3 hit, Predicate<Vec3> fits) {
		Optional<Vec3> feet = LandingSearch.find(eye, hit, EYE, HEIGHT, fits);
		assertTrue(feet.isPresent(), "expected a landing spot");
		Vec3 found = feet.get();
		assertTrue(fits.test(found), "landing spot must fit: " + found);
		return found;
	}

	@Test
	void lookingAheadMovesTheEyeAlongTheRay() {
		Vec3 feet = find(new Vec3(0, 65.62, 0), new Vec3(0, 65.62, 20), between(64, 100));
		assertEquals(64, feet.y, EPS); // same height as before: no climbing on flat ground
		assertEquals(20 - LandingSearch.SURFACE_OFFSET, feet.z, EPS);
	}

	@Test
	void lookingUpKeepsTheHeadBelowTheCeiling() {
		Vec3 feet = find(new Vec3(0, 65.62, 0), new Vec3(0, 70, 0), between(64, 70));
		assertEquals(70 - LandingSearch.SURFACE_OFFSET - EYE, feet.y, EPS);
	}

	@Test
	void lookingDownLiftsTheFeetOntoTheFloor() {
		Vec3 feet = find(new Vec3(0, 80, 0), new Vec3(0, 64, 0), between(64, 100));
		assertTrue(feet.y >= 64 && feet.y < 64 + LandingSearch.NUDGE_STEP, "feet just above the floor: " + feet.y);
	}

	@Test
	void lowCeilingPushesTheBodyDown() {
		// Eye ray runs along a 2-block-high corridor ceiling: the head has to come down.
		Vec3 feet = find(new Vec3(0, 65.9, 0), new Vec3(0, 65.9, 10), between(64, 66));
		assertTrue(feet.y < 65.9 - EYE, "pushed down: " + feet.y);
	}

	@Test
	void backsOffWhenTheEndIsTooTight() {
		// Only the first 5 blocks have room for a body.
		Predicate<Vec3> fits = between(64, 100).and(feet -> feet.z <= 5);
		Vec3 feet = find(new Vec3(0, 65.62, 0), new Vec3(0, 65.62, 10), fits);
		assertTrue(feet.z <= 5 && feet.z > 5 - LandingSearch.BACKOFF_STEP, "backed off just enough: " + feet.z);
	}

	@Test
	void noRoomMeansNoTeleport() {
		assertTrue(LandingSearch.find(new Vec3(0, 65.62, 0), new Vec3(0, 65.62, 0.3), EYE, HEIGHT, f -> true).isEmpty());
		assertTrue(LandingSearch.find(new Vec3(0, 65.62, 0), new Vec3(0, 65.62, 10), EYE, HEIGHT, f -> false).isEmpty());
	}
}
