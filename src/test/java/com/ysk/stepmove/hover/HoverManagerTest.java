package com.ysk.stepmove.hover;

import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HoverManagerTest {
	private static final Vec3 ANCHOR = new Vec3(10, 64, 10);

	@Test
	void smallDriftKeepsHovering() {
		assertFalse(HoverManager.hasLeftAnchor(ANCHOR, new Vec3(10.5, 64, 10.5)));
	}

	@Test
	void verticalMovementDoesNotRelease() {
		assertFalse(HoverManager.hasLeftAnchor(ANCHOR, new Vec3(10, 70, 10)));
	}

	@Test
	void movingOneBlockReleases() {
		assertTrue(HoverManager.hasLeftAnchor(ANCHOR, new Vec3(11, 64, 10)));
	}
}
