package com.ysk.stepmove.gametest;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.nio.file.Path;
import java.util.function.Function;

/**
 * Plays a scripted demo of each feature and saves one screenshot per tick, for the README GIFs.
 * Runs only when the {@code stepmove.demoFrames} system property names an output directory
 * ({@code ./gradlew runClientGameTest -PrecordDemo}); {@code scripts/record-demo.sh} turns the frames into GIFs.
 */
@SuppressWarnings("UnstableApiUsage")
public class DemoRecorder implements FabricClientGameTest {
	private static final int WIDTH = 960;
	private static final int HEIGHT = 540;
	/** Far enough to see the floor from where the sky teleport lands. */
	private static final int RENDER_DISTANCE = 10;
	private static final int LEDGE_X = -24;
	private static final int LEDGE_HEIGHT = 10;

	private ClientGameTestContext context;
	private Path sceneDir;
	private int frame;

	@Override
	public void runTest(ClientGameTestContext context) {
		String out = System.getProperty("stepmove.demoFrames");
		if (out == null) return;
		this.context = context;

		try (TestSingleplayerContext singleplayer = context.worldBuilder().create()) {
			ServerPlayer player = singleplayer.getServer().computeOnServer(server -> {
				ServerPlayer p = server.getPlayerList().getPlayers().getFirst();
				p.setGameMode(GameType.CREATIVE);
				return p;
			});
			BlockPos origin = singleplayer.getServer().computeOnServer(server -> player.blockPosition());
			singleplayer.getServer().runOnServer(server -> {
				buildStage(player.level(), origin);
				server.getPlayerList().setViewDistance(RENDER_DISTANCE);
			});
			context.runOnClient(c -> {
				c.options.renderDistance().set(RENDER_DISTANCE);
				showHud(c, false);
				c.options.setCameraType(CameraType.THIRD_PERSON_BACK);
			});
			singleplayer.getConnection().waitForChunksRender(60 * 20);

			beginScene(Path.of(out, "step"));
			teleport(singleplayer, origin);
			context.getInput().lookAt(0, 20);
			record(15);
			doubleTap(o -> o.keyUp, 25);
			doubleTap(o -> o.keyRight, 20);
			doubleTap(o -> o.keyLeft, 20);
			doubleTap(o -> o.keyLeft, 20);
			doubleTap(o -> o.keyRight, 20);
			doubleTap(o -> o.keyDown, 30);

			beginScene(Path.of(out, "hover"));
			context.runOnClient(c -> c.options.setCameraType(CameraType.THIRD_PERSON_FRONT));
			teleport(singleplayer, origin.offset(LEDGE_X, LEDGE_HEIGHT, -1));
			context.getInput().lookAt(0, -15); // the front camera mirrors pitch, so this looks down on the player
			record(15);
			context.getInput().holdKey(o -> o.keyUp);
			waitUntilAirborne();
			context.getInput().releaseKey(o -> o.keyUp);
			record(3);
			tap(o -> o.keyShift);
			record(40);
			context.getInput().holdKey(o -> o.keyRight);
			record(8);
			context.getInput().releaseKey(o -> o.keyRight);
			record(30);

			context.runOnClient(c -> {
				showHud(c, true);
				c.options.setCameraType(CameraType.FIRST_PERSON);
			});
			singleplayer.getServer().runOnServer(server ->
					player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BOOK)));
			teleport(singleplayer, origin);
			context.waitTicks(5);
			context.runOnClient(c -> c.gui.toastManager().clear()); // "new recipe unlocked" for the book
			beginScene(Path.of(out, "teleport"));
			lookTowards(origin.offset(0, -1, 32), 1); // the floor ahead
			record(20);
			useBook();
			record(25);
			lookTowards(origin.offset(0, 60, 50), 15); // up into the sky, landing above the far end of the floor
			record(5);
			useBook();
			record(10);
			turnTo(0, 85, 30); // look down to see how high we hover
			record(25);
		}
	}

	/** A checkered floor with pillars to show motion against, and a ledge to step off for hover. */
	private static void buildStage(ServerLevel level, BlockPos origin) {
		BlockPos floor = origin.below();
		Block light = Blocks.SMOOTH_QUARTZ;
		Block dark = Blocks.CONCRETE.pick(DyeColor.LIGHT_GRAY);
		for (int x = -40; x <= 40; x++) {
			for (int z = -40; z <= 80; z++) {
				boolean even = (Math.floorDiv(x, 2) + Math.floorDiv(z, 2)) % 2 == 0;
				level.setBlockAndUpdate(floor.offset(x, 0, z), (even ? light : dark).defaultBlockState());
			}
		}
		DyeColor[] colors = {DyeColor.RED, DyeColor.ORANGE, DyeColor.YELLOW, DyeColor.LIME, DyeColor.LIGHT_BLUE, DyeColor.PURPLE};
		int i = 0;
		for (int z = -32; z <= 72; z += 8, i++) {
			Block pillar = Blocks.CONCRETE.pick(colors[i % colors.length]);
			for (int y = 0; y < 3; y++) {
				level.setBlockAndUpdate(origin.offset(-6, y, z), pillar.defaultBlockState());
				level.setBlockAndUpdate(origin.offset(6, y, z), pillar.defaultBlockState());
			}
		}
		for (int y = 0; y < LEDGE_HEIGHT; y++) {
			for (int x = LEDGE_X - 2; x <= LEDGE_X + 2; x++) {
				for (int z = -4; z <= 0; z++) {
					level.setBlockAndUpdate(origin.offset(x, y, z), Blocks.STONE_BRICKS.defaultBlockState());
				}
			}
		}
	}

	private static void showHud(Minecraft client, boolean show) {
		if (client.gui.hud.isHidden() == show) client.gui.hud.toggle();
	}

	private void beginScene(Path dir) {
		sceneDir = dir;
		frame = 0;
	}

	private void record(int ticks) {
		for (int i = 0; i < ticks; i++) {
			context.waitTick();
			context.takeScreenshot(TestScreenshotOptions.of(String.format("%04d", frame++))
					.disableCounterPrefix()
					.withSize(WIDTH, HEIGHT)
					.withDestinationDir(sceneDir));
		}
	}

	private void doubleTap(Function<Options, KeyMapping> key, int thenTicks) {
		tap(key);
		sleep(150); // the detector times taps in real time, and the game only ticks when asked
		tap(key);
		record(thenTicks);
	}

	private void tap(Function<Options, KeyMapping> key) {
		context.getInput().holdKey(key);
		record(1);
		context.getInput().releaseKey(key);
	}

	private void useBook() {
		context.getInput().holdMouse(InputConstants.MOUSE_BUTTON_RIGHT);
		record(1);
		context.getInput().releaseMouse(InputConstants.MOUSE_BUTTON_RIGHT);
	}

	private void waitUntilAirborne() {
		for (int i = 0; i < 100 && context.computeOnClient(c -> c.player.onGround()); i++) {
			record(1);
		}
	}

	/** Turns the camera to look at {@code target} over {@code ticks} recorded ticks. */
	private void lookTowards(BlockPos target, int ticks) {
		float[] angles = context.computeOnClient(c -> {
			double dx = target.getX() + 0.5 - c.player.getX();
			double dy = target.getY() + 0.5 - c.player.getEyeY();
			double dz = target.getZ() + 0.5 - c.player.getZ();
			float yaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
			float pitch = (float) -Math.toDegrees(Math.atan2(dy, Math.hypot(dx, dz)));
			return new float[] {yaw, pitch};
		});
		turnTo(angles[0], angles[1], ticks);
	}

	/** Turns the camera smoothly over {@code ticks} ticks, recording all but the last. */
	private void turnTo(float yaw, float pitch, int ticks) {
		float[] from = context.computeOnClient(c -> new float[] {c.player.getYRot(), c.player.getXRot()});
		float yawDelta = ((yaw - from[0]) % 360 + 540) % 360 - 180;
		for (int i = 1; i <= ticks; i++) {
			float t = (float) i / ticks;
			context.getInput().lookAt(from[0] + yawDelta * t, from[1] + (pitch - from[1]) * t);
			if (i < ticks) record(1);
		}
	}

	private void teleport(TestSingleplayerContext singleplayer, BlockPos feet) {
		singleplayer.getServer().runOnServer(server -> {
			ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
			player.teleportTo(feet.getX() + 0.5, feet.getY(), feet.getZ() + 0.5);
			player.setDeltaMovement(0, 0, 0);
		});
		context.getInput().lookAt(0, 0);
		context.waitFor(c -> c.player != null && c.player.onGround()
				&& c.player.position().distanceToSqr(feet.getX() + 0.5, feet.getY(), feet.getZ() + 0.5) < 1);
	}

	private static void sleep(long ms) {
		try {
			Thread.sleep(ms);
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		}
	}
}
