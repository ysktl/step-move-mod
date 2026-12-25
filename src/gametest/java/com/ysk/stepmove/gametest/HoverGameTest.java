package com.ysk.stepmove.gametest;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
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
	public void usingBookTeleportsForwardAndHovers(GameTestHelper helper) {
		ServerPlayer player = playerInAir(helper);
		Vec3 start = player.position();
		ItemStack book = new ItemStack(Items.BOOK);
		player.setItemInHand(InteractionHand.MAIN_HAND, book);
		player.gameMode.useItem(player, helper.getLevel(), book, InteractionHand.MAIN_HAND);
		helper.startSequence()
				.thenExecuteAfter(1, () -> {
					helper.assertTrue(player.isNoGravity(), "player should hover after teleporting");
					// The ray stops at the test structure's bounds, so only check that it moved away.
					helper.assertTrue(player.position().subtract(start).horizontalDistance() > 3,
							"book should teleport the player: " + start + " -> " + player.position());
				})
				.thenSucceed();
	}
}
