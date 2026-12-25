package com.ysk.stepmove.client;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DoubleTapDetectorTest {
	private static final long MIN = 100;
	private static final long TIMEOUT = 300;

	private final DoubleTapDetector detector = new DoubleTapDetector();

	private boolean press(long at) {
		return detector.onPress(at, MIN, TIMEOUT);
	}

	@Test
	void secondPressInsideWindowFires() {
		assertFalse(press(1_000));
		assertTrue(press(1_200));
	}

	@Test
	void windowBoundsAreInclusive() {
		assertFalse(press(1_000));
		assertTrue(press(1_100));
		assertFalse(press(2_000));
		assertTrue(press(2_300));
	}

	@Test
	void firstPressNeverFires() {
		assertFalse(press(0));
	}

	@Test
	void tooFastSecondPressDoesNotFire() {
		assertFalse(press(1_000));
		assertFalse(press(1_050));
	}

	@Test
	void pressesInTheSameTickDoNotFire() {
		assertFalse(press(1_000));
		assertFalse(press(1_000));
	}

	@Test
	void tooSlowSecondPressStartsNewWindow() {
		assertFalse(press(1_000));
		assertFalse(press(1_500));
		assertTrue(press(1_700));
	}

	@Test
	void tripleTapFiresOnlyOnce() {
		assertFalse(press(1_000));
		assertTrue(press(1_150));
		assertFalse(press(1_300));
	}

	@Test
	void resetForgetsPendingPress() {
		assertFalse(press(1_000));
		detector.reset();
		assertFalse(press(1_200));
	}
}
