package com.ysk.stepmove.hover;

import net.minecraft.world.phys.Vec3;

import java.util.Optional;
import java.util.function.Predicate;

/**
 * Finds where a teleport along the line of sight should put the player's feet.
 *
 * <p>The player's eye moves along the ray, stopping {@link #SURFACE_OFFSET} short of
 * whatever it hits. The ray itself is clear, but the body below and above the eye may
 * not be: looking down puts the feet into the floor, looking up puts the head into the
 * ceiling. So each point is nudged up or down until the body fits, and if no nudge works
 * the point backs off toward the player.
 */
final class LandingSearch {
	/** Distance kept between the eye and the surface it hit. */
	static final double SURFACE_OFFSET = 0.5;
	/** How far each retry backs off along the ray. */
	static final double BACKOFF_STEP = 0.5;
	/** Resolution of the vertical nudge. */
	static final double NUDGE_STEP = 0.125;

	private LandingSearch() {
	}

	/**
	 * @param eye       where the ray starts
	 * @param hit       where the ray stopped (a surface, or its maximum length)
	 * @param eyeHeight distance from feet to eye
	 * @param height    full body height
	 * @param fits      whether the body fits with its feet at the given point
	 * @return feet position, or empty when there is no room between the player and the hit
	 */
	static Optional<Vec3> find(Vec3 eye, Vec3 hit, double eyeHeight, double height, Predicate<Vec3> fits) {
		double distance = eye.distanceTo(hit);
		if (distance <= SURFACE_OFFSET) return Optional.empty();
		Vec3 direction = hit.subtract(eye).scale(1.0 / distance);
		double maxLift = eyeHeight;                       // feet sunk into the floor
		double maxDrop = height - eyeHeight + NUDGE_STEP;  // head pushed into the ceiling

		for (double back = SURFACE_OFFSET; back < distance; back += BACKOFF_STEP) {
			Vec3 feet = hit.subtract(direction.scale(back)).subtract(0, eyeHeight, 0);
			// Smallest nudge first, alternating up and down.
			for (double nudge = 0; nudge <= Math.max(maxLift, maxDrop); nudge += NUDGE_STEP) {
				if (nudge <= maxLift && fits.test(feet.add(0, nudge, 0))) return Optional.of(feet.add(0, nudge, 0));
				if (nudge > 0 && nudge <= maxDrop && fits.test(feet.add(0, -nudge, 0))) return Optional.of(feet.add(0, -nudge, 0));
			}
		}
		return Optional.empty();
	}
}
