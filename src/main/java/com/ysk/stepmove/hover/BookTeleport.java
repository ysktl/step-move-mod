package com.ysk.stepmove.hover;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;

/** Right-clicking a book teleports the player toward where they look, then hovers them there. */
public final class BookTeleport {
	static final double MAX_DISTANCE = 100.0;

	private final HoverManager hover;

	public BookTeleport(HoverManager hover) {
		this.hover = hover;
	}

	public InteractionResult onUseItem(Player player, Level level, InteractionHand hand) {
		if (!player.getItemInHand(hand).is(Items.BOOK)) return InteractionResult.PASS;
		if (level.isClientSide()) return InteractionResult.SUCCESS;
		if (!(player instanceof ServerPlayer serverPlayer) || serverPlayer.isSpectator()) return InteractionResult.PASS;

		Optional<Vec3> landing = findLanding(serverPlayer);
		if (landing.isEmpty()) return InteractionResult.FAIL;
		Vec3 feet = landing.get();

		serverPlayer.stopRiding();
		serverPlayer.teleportTo(feet.x, feet.y, feet.z);
		hover.start(serverPlayer, feet);
		HoverEffects.teleported(serverPlayer);
		return InteractionResult.SUCCESS;
	}

	private static Optional<Vec3> findLanding(ServerPlayer player) {
		Vec3 eye = player.getEyePosition();
		Vec3 end = eye.add(player.getViewVector(1.0f).scale(MAX_DISTANCE));
		Vec3 hit = player.level().clip(new ClipContext(
				eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player
		)).getLocation();

		AABB body = player.getBoundingBox();
		Vec3 feetNow = player.position();
		return LandingSearch.find(eye, hit, player.getEyeHeight(), player.getBbHeight(),
				feet -> player.level().noCollision(player, body.move(feet.subtract(feetNow))));
	}
}
