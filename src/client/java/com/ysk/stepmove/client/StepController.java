package com.ysk.stepmove.client;

import com.ysk.stepmove.client.config.StepMoveConfig;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

import java.util.EnumMap;
import java.util.Map;

/**
 * Turns movement key presses into steps.
 *
 * <p>Fed by {@link com.ysk.stepmove.client.mixin.KeyMappingMixin} the moment a key mapping
 * goes from up to down. Using that transition, rather than click counts sampled each tick,
 * gives exact press times and ignores the OS key-repeat events a held key produces,
 * which would otherwise look like taps when the frame rate is low.
 *
 * <p>Runs on the client thread.
 */
public final class StepController {
	public static final StepController INSTANCE = new StepController();

	private final Map<StepDirection, DoubleTapDetector> detectors = new EnumMap<>(StepDirection.class);

	private StepController() {
		for (StepDirection direction : StepDirection.values()) {
			detectors.put(direction, new DoubleTapDetector());
		}
	}

	public void onKeyPressed(KeyMapping key) {
		Minecraft client = Minecraft.getInstance();
		if (client == null || client.options == null) return;
		StepDirection direction = StepDirection.boundTo(client.options, key);
		if (direction == null) return;

		DoubleTapDetector detector = detectors.get(direction);
		LocalPlayer player = client.player;
		if (player == null) {
			detector.reset();
			return;
		}
		StepMoveConfig config = StepMoveConfig.get();
		long nowMs = System.nanoTime() / 1_000_000L;
		if (detector.onPress(nowMs, config.minTapIntervalMs, config.maxTapIntervalMs)) {
			step(player, direction, config);
		}
	}

	private static void step(LocalPlayer player, StepDirection direction, StepMoveConfig config) {
		StepMoveConfig.Step step = config.step(direction);
		if (!step.enabled || step.strength <= 0) return;
		if (player.isPassenger() || player.isSpectator()) return;
		if (config.disableWhileSneaking && player.isShiftKeyDown()) return;
		if (config.disableInAir && !player.onGround()) return;
		if (!config.enableInCreative && player.isCreative()) return;

		player.setDeltaMovement(player.getDeltaMovement().add(direction.velocity(player.getYRot(), step.strength)));
	}
}
