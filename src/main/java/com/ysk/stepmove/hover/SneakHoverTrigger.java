package com.ysk.stepmove.hover;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/** Starts hovering when a player begins sneaking in mid-air. */
public final class SneakHoverTrigger {
	private final HoverManager hover;
	private final Set<UUID> sneaking = new HashSet<>();

	public SneakHoverTrigger(HoverManager hover) {
		this.hover = hover;
	}

	public void tick(MinecraftServer server) {
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			if (!player.isShiftKeyDown()) {
				sneaking.remove(player.getUUID());
			} else if (sneaking.add(player.getUUID()) && canHover(player)) {
				hover.start(player, player.position());
			}
		}
	}

	public void forget(ServerPlayer player) {
		sneaking.remove(player.getUUID());
	}

	public void clear() {
		sneaking.clear();
	}

	private static boolean canHover(ServerPlayer player) {
		return player.isAlive()
				&& !player.onGround()
				&& !player.isSpectator()
				&& !player.isPassenger()
				&& !player.isSwimming()
				&& !player.isInLava()
				&& !player.onClimbable()
				&& !player.getAbilities().flying;
	}
}
