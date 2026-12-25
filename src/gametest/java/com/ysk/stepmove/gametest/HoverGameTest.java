package com.ysk.stepmove.gametest;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

@SuppressWarnings("removal") // No non-deprecated way to get a ticked mock ServerPlayer yet.
public class HoverGameTest {
	private static ServerPlayer playerInAir(GameTestHelper helper) {
		ServerPlayer player = helper.makeMockServerPlayerInLevel();
		Vec3 pos = helper.absoluteVec(new Vec3(2.5, 4, 2.5));
		player.setPos(pos.x, pos.y, pos.z);
		player.setOnGround(false);
		return player;
	}

	@GameTest
	public void sneakingInAirStartsHoverAndMovingEndsIt(GameTestHelper helper) {
		ServerPlayer player = playerInAir(helper);
		player.setShiftKeyDown(true);
		helper.startSequence()
				.thenExecuteAfter(2, () -> helper.assertTrue(player.isNoGravity(), "sneaking in mid-air should start hovering"))
				.thenExecute(() -> {
					player.setShiftKeyDown(false);
					player.setPos(player.getX() + 2, player.getY(), player.getZ());
				})
				.thenExecuteAfter(2, () -> helper.assertTrue(!player.isNoGravity(), "moving away should end hovering"))
				.thenSucceed();
	}

	@GameTest
	public void sneakingOnGroundDoesNotHover(GameTestHelper helper) {
		ServerPlayer player = playerInAir(helper);
		player.setOnGround(true);
		player.setShiftKeyDown(true);
		helper.startSequence()
				.thenExecuteAfter(2, () -> helper.assertTrue(!player.isNoGravity(), "sneaking on the ground must not hover"))
				.thenSucceed();
	}

	@GameTest
	public void smallDriftKeepsHovering(GameTestHelper helper) {
		ServerPlayer player = playerInAir(helper);
		player.setShiftKeyDown(true);
		helper.startSequence()
				.thenExecuteAfter(2, () -> player.setPos(player.getX() + 0.5, player.getY() - 0.5, player.getZ()))
				.thenExecuteAfter(2, () -> helper.assertTrue(player.isNoGravity(), "drift under one block should keep hovering"))
				.thenSucceed();
	}

	@GameTest
	public void usingBookTeleportsToLookTargetAndHovers(GameTestHelper helper) {
		ServerPlayer player = playerInAir(helper);
		// Look straight up at a block placed above, so the landing point is exact.
		player.setXRot(-90);
		player.xRotO = -90;
		helper.setBlock(2, 7, 2, Blocks.STONE);
		Vec3 start = player.position();
		double expectedY = helper.absoluteVec(new Vec3(0, 7 - 0.5, 0)).y;
		ItemStack book = new ItemStack(Items.BOOK);
		player.setItemInHand(InteractionHand.MAIN_HAND, book);
		player.gameMode.useItem(player, helper.getLevel(), book, InteractionHand.MAIN_HAND);
		helper.startSequence()
				.thenExecuteAfter(1, () -> {
					helper.assertTrue(player.isNoGravity(), "player should hover after teleporting");
					helper.assertTrue(Math.abs(player.position().y - expectedY) < 1e-6
									&& player.position().x == start.x && player.position().z == start.z,
							"book should teleport the player: " + start + " -> " + player.position());
				})
				.thenSucceed();
	}
}
