package com.ysk.stepmove.client;

/**
 * Detects a double tap from key presses.
 * The second press counts only if it arrives at least {@code minIntervalMs}
 * and at most {@code timeoutMs} after the first, which filters out key chatter
 * and slow repeated presses.
 */
public final class DoubleTapDetector {
	private static final long NO_PRESS = Long.MIN_VALUE;

	private long lastPressMs = NO_PRESS;

	/** @return true if this press completes a double tap. */
	public boolean onPress(long nowMs, long minIntervalMs, long timeoutMs) {
		if (lastPressMs != NO_PRESS) {
			long elapsed = nowMs - lastPressMs;
			if (elapsed >= minIntervalMs && elapsed <= timeoutMs) {
				lastPressMs = NO_PRESS;
				return true;
			}
		}
		lastPressMs = nowMs;
		return false;
	}

	public void reset() {
		lastPressMs = NO_PRESS;
	}
}
