package com.ysk.stepmove.client;

import com.ysk.stepmove.client.config.StepMoveConfig;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

import java.util.EnumMap;
import java.util.Map;

public final class StepMoveClient implements ClientModInitializer {
	private final Map<StepDirection, DoubleTapDetector> detectors = new EnumMap<>(StepDirection.class);

	@Override
	public void onInitializeClient() {
		StepMoveConfig.load();
		for (StepDirection direction : StepDirection.values()) {
			detectors.put(direction, new DoubleTapDetector());
		}
		ClientTickEvents.END_CLIENT_TICK.register(this::tick);
	}

	private void tick(Minecraft client) {
		LocalPlayer player = client.player;
		StepMoveConfig config = StepMoveConfig.get();
		long now = System.nanoTime() / 1_000_000L;

		for (StepDirection direction : StepDirection.values()) {
			// Count press events rather than sampling isDown() once per tick:
			// a tap released and pressed again within one tick is still two presses.
			// Vanilla never consumes clicks of the movement keys, so draining them is safe.
			KeyMapping key = direction.key(client.options);
			DoubleTapDetector detector = detectors.get(direction);
			if (player == null) {
				while (key.consumeClick()) ;
				detector.reset();
				continue;
			}
			while (key.consumeClick()) {
				if (detector.onPress(now, config.holdPreventionTime, config.doubleTapTimeout)) {
					step(player, direction, config);
				}
			}
		}
	}

	private static void step(LocalPlayer player, StepDirection direction, StepMoveConfig config) {
		StepMoveConfig.KeyStepConfig key = direction.config(config);
		if (!key.enabled || key.strength <= 0) return;
		if (player.isPassenger() || player.isSpectator()) return;
		if (config.disableWhileSneaking && player.isShiftKeyDown()) return;
		if (config.disableInAir && !player.onGround()) return;
		if (!config.enableInCreative && player.isCreative()) return;

		player.setDeltaMovement(player.getDeltaMovement().add(direction.velocity(player.getYRot(), key.strength)));
	}
}
