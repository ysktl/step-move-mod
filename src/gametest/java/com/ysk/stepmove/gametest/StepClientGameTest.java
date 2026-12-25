package com.ysk.stepmove.gametest;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.Options;
import net.minecraft.world.phys.Vec3;

@SuppressWarnings("UnstableApiUsage")
public class StepClientGameTest implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		try (TestSingleplayerContext singleplayer = context.worldBuilder().create()) {
			singleplayer.getConnection().waitForChunksRender();
			context.waitFor(c -> c.player != null && c.player.onGround());
			context.getInput().lookAt(0, 0);

			Vec3 start = context.computeOnClient(c -> c.player.position());
			tap(context);
			sleep(150);
			tap(context);
			context.waitTicks(10);
			double moved = context.computeOnClient(c -> c.player.position().z) - start.z;
			// A plain tap-tap walks well under a block; the step pushes ~5 blocks.
			if (moved < 2.0) {
				throw new AssertionError("double-tapping forward should step forward, moved " + moved);
			}
		}
	}

	private static void tap(ClientGameTestContext context) {
		context.getInput().holdKeyFor((Options o) -> o.keyUp, 1);
	}

	private static void sleep(long ms) {
		try {
			Thread.sleep(ms);
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		}
	}
}
