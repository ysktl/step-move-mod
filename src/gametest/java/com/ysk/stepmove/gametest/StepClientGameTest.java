package com.ysk.stepmove.gametest;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Options;
import net.minecraft.server.level.ServerPlayer;

@SuppressWarnings("UnstableApiUsage")
public class StepClientGameTest implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		try (TestSingleplayerContext singleplayer = context.worldBuilder().create()) {
			singleplayer.getConnection().waitForChunksRender();
			settle(context);
			context.getInput().lookAt(0, 0);

			doubleTapSteps(context);
			settle(context);
			heldKeyRepeatDoesNotStep(context);
			settle(context);
			sneakingInAirHovers(context, singleplayer);
		}
	}

	private static void doubleTapSteps(ClientGameTestContext context) {
		double start = context.computeOnClient(c -> c.player.getZ());
		context.getInput().holdKeyFor((Options o) -> o.keyUp, 1);
		sleep(150);
		context.getInput().holdKeyFor((Options o) -> o.keyUp, 1);
		context.waitTicks(10);
		double moved = context.computeOnClient(c -> c.player.getZ()) - start;
		// A plain tap-tap walks well under a block; the step pushes ~5 blocks.
		if (moved < 2.0) {
			throw new AssertionError("double-tapping forward should step forward, moved " + moved);
		}
	}

	private static void heldKeyRepeatDoesNotStep(ClientGameTestContext context) {
		double start = context.computeOnClient(c -> c.player.getZ());
		context.getInput().holdKey((Options o) -> o.keyUp);
		for (int i = 0; i < 3; i++) {
			// Spaced like taps, so only the up/down transition tells them apart from a real double tap.
			sleep(150);
			context.runOnClient(c -> {
				// What KeyboardHandler does for an OS key-repeat event.
				InputConstants.Key key = InputConstants.getKey(c.options.keyUp.saveString());
				KeyMapping.set(key, true);
				KeyMapping.click(key);
			});
			context.waitTicks(1); // the game only ticks when the test asks it to
		}
		context.getInput().releaseKey((Options o) -> o.keyUp);
		context.waitTicks(10);
		double moved = context.computeOnClient(c -> c.player.getZ()) - start;
		// Walking for these few ticks covers under a block; a step would add ~10.
		if (moved > 3.0) {
			throw new AssertionError("key repeat while holding forward must not step, moved " + moved);
		}
	}

	private static void sneakingInAirHovers(ClientGameTestContext context, TestSingleplayerContext singleplayer) {
		singleplayer.getServer().runOnServer(server -> {
			ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
			player.teleportTo(player.getX(), player.getY() + 8, player.getZ());
		});
		context.waitFor(c -> !c.player.onGround());
		context.getInput().holdKeyFor((Options o) -> o.keyShift, 3);
		context.waitTicks(10);
		double before = context.computeOnClient(c -> c.player.getY());
		context.waitTicks(20);
		double after = context.computeOnClient(c -> c.player.getY());
		boolean grounded = context.computeOnClient(c -> c.player.onGround());
		if (grounded || Math.abs(after - before) > 1e-3) {
			throw new AssertionError("sneaking in mid-air should hover on the client: y " + before + " -> " + after
					+ (grounded ? " (landed)" : ""));
		}
	}

	/** Waits until the player stands still on the ground. */
	private static void settle(ClientGameTestContext context) {
		context.waitFor(c -> c.player != null && c.player.onGround()
				&& c.player.getDeltaMovement().horizontalDistanceSqr() < 1e-4);
	}

	private static void sleep(long ms) {
		try {
			Thread.sleep(ms);
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		}
	}
}
