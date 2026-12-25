package com.ysk.stepmove.hover;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Right-clicking a book teleports the player toward where they look, then hovers them there. */
public final class BookTeleport {
	static final double MAX_DISTANCE = 100.0;
	/** Distance kept back from the hit surface so the player does not land inside it. */
	static final double SURFACE_OFFSET = 0.5;

	private final HoverManager hover;

	public BookTeleport(HoverManager hover) {
		this.hover = hover;
	}

	public InteractionResult onUseItem(Player player, Level level, InteractionHand hand) {
		if (!player.getItemInHand(hand).is(Items.BOOK)) return InteractionResult.PASS;
		if (level.isClientSide()) return InteractionResult.SUCCESS;
		if (!(player instanceof ServerPlayer serverPlayer) || serverPlayer.isSpectator()) return InteractionResult.PASS;

		Vec3 target = findTarget(serverPlayer);
		serverPlayer.teleportTo(target.x, target.y, target.z);
		hover.start(serverPlayer, target);
		HoverManager.playSound(serverPlayer, true);
		return InteractionResult.SUCCESS;
	}

	private static Vec3 findTarget(ServerPlayer player) {
		Vec3 eye = player.getEyePosition();
		Vec3 direction = player.getViewVector(1.0f);
		Vec3 hit = player.level().clip(new ClipContext(
				eye, eye.add(direction.scale(MAX_DISTANCE)),
				ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player
		)).getLocation();
		return hit.subtract(direction.scale(SURFACE_OFFSET));
	}
}
