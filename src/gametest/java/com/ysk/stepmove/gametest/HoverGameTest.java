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

	private static boolean hovering(ServerPlayer player) {
		return player.getGravity() == 0;
	}

	private static void useBook(GameTestHelper helper, ServerPlayer player, float pitch) {
		player.setXRot(pitch);
		player.xRotO = pitch;
		ItemStack book = new ItemStack(Items.BOOK);
		player.setItemInHand(InteractionHand.MAIN_HAND, book);
		player.gameMode.useItem(player, helper.getLevel(), book, InteractionHand.MAIN_HAND);
	}

	@GameTest
	public void sneakingInAirStartsHoverAndMovingEndsIt(GameTestHelper helper) {
		ServerPlayer player = playerInAir(helper);
		player.setShiftKeyDown(true);
		helper.startSequence()
				.thenExecuteAfter(2, () -> helper.assertTrue(hovering(player), "sneaking in mid-air should start hovering"))
				.thenExecute(() -> {
					player.setShiftKeyDown(false);
					player.setPos(player.getX() + 2, player.getY(), player.getZ());
				})
				.thenExecuteAfter(2, () -> helper.assertTrue(!hovering(player), "moving away should end hovering"))
				.thenSucceed();
	}

	@GameTest
	public void sneakingOnGroundDoesNotHover(GameTestHelper helper) {
		ServerPlayer player = playerInAir(helper);
		player.setOnGround(true);
		player.setShiftKeyDown(true);
		helper.startSequence()
				.thenExecuteAfter(2, () -> helper.assertTrue(!hovering(player), "sneaking on the ground must not hover"))
				.thenSucceed();
	}

	@GameTest
	public void smallDriftKeepsHovering(GameTestHelper helper) {
		ServerPlayer player = playerInAir(helper);
		player.setShiftKeyDown(true);
		helper.startSequence()
				.thenExecuteAfter(2, () -> player.setPos(player.getX() + 0.5, player.getY() - 0.5, player.getZ()))
				.thenExecuteAfter(2, () -> helper.assertTrue(hovering(player), "drift under one block should keep hovering"))
				.thenSucceed();
	}

	@GameTest
	public void hoverIsNotSavedWithThePlayer(GameTestHelper helper) {
		ServerPlayer player = playerInAir(helper);
		player.setShiftKeyDown(true);
		helper.startSequence()
				.thenExecuteAfter(2, () -> {
					helper.assertTrue(hovering(player), "should be hovering");
					helper.assertTrue(!player.isNoGravity(), "hover must not use the persisted NoGravity flag");
				})
				.thenSucceed();
	}

	@GameTest
	public void bookLookingUpKeepsTheHeadBelowTheCeiling(GameTestHelper helper) {
		ServerPlayer player = playerInAir(helper);
		helper.setBlock(2, 8, 2, Blocks.STONE);
		Vec3 start = player.position();
		double ceiling = helper.absoluteVec(new Vec3(0, 8, 0)).y;
		useBook(helper, player, -90);
		helper.startSequence()
				.thenExecuteAfter(1, () -> {
					Vec3 pos = player.position();
					helper.assertTrue(hovering(player), "player should hover after teleporting");
					helper.assertTrue(pos.x == start.x && pos.z == start.z && pos.y > start.y,
							"book should move the player straight up: " + start + " -> " + pos);
					helper.assertTrue(pos.y + player.getBbHeight() <= ceiling,
							"head must stay below the ceiling at " + ceiling + ": " + pos);
					helper.assertTrue(helper.getLevel().noCollision(player), "player must not be inside a block");
				})
				.thenSucceed();
	}

	@GameTest
	public void bookLookingDownLandsOnTopOfTheFloor(GameTestHelper helper) {
		ServerPlayer player = playerInAir(helper);
		player.setPos(player.getX(), helper.absoluteVec(new Vec3(0, 6, 0)).y, player.getZ());
		helper.setBlock(2, 1, 2, Blocks.STONE);
		double floor = helper.absoluteVec(new Vec3(0, 2, 0)).y;
		useBook(helper, player, 90);
		helper.startSequence()
				.thenExecuteAfter(1, () -> {
					double y = player.getY();
					helper.assertTrue(y >= floor && y < floor + 0.25, "feet should rest just above the floor at " + floor + ": " + y);
					helper.assertTrue(helper.getLevel().noCollision(player), "player must not be inside a block");
				})
				.thenSucceed();
	}
}
