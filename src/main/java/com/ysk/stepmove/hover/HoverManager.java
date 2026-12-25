package com.ysk.stepmove.hover;

import net.minecraft.core.particles.DustColorTransitionOptions;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Owns which players are hovering and where they are anchored.
 * A hovering player floats with gravity off until they move away from the anchor.
 * All methods run on the server thread.
 */
public final class HoverManager {
	/** Squared horizontal distance from the anchor that ends hovering. */
	static final double RELEASE_DISTANCE_SQR = 1.0;

	private static final DustColorTransitionOptions PARTICLE =
			new DustColorTransitionOptions(0xFF00FF, 0x00FFFF, 1.0f);

	private final Map<UUID, Vec3> anchors = new HashMap<>();

	/** Starts (or re-anchors) hovering at {@code anchor}. */
	public void start(ServerPlayer player, Vec3 anchor) {
		player.resetFallDistance();
		player.setNoGravity(true);
		player.setDeltaMovement(Vec3.ZERO);
		// Players simulate their own movement, so tell the client to stop now.
		// (The entity sync flag for this was renamed between 26.2 and 26.3.)
		player.connection.send(new ClientboundSetEntityMotionPacket(player));
		anchors.put(player.getUUID(), anchor);
	}

	/** Ends hovering silently. Safe to call for players that are not hovering. */
	public void release(ServerPlayer player) {
		if (anchors.remove(player.getUUID()) != null) {
			player.resetFallDistance();
			player.setNoGravity(false);
		}
	}

	public void releaseAll(MinecraftServer server) {
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			release(player);
		}
		anchors.clear();
	}

	public void tick(MinecraftServer server) {
		if (anchors.isEmpty()) return;
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			Vec3 anchor = anchors.get(player.getUUID());
			if (anchor == null || !player.isAlive()) continue;

			if (hasLeftAnchor(anchor, player.position())) {
				release(player);
				playSound(player, false);
			} else {
				player.level().sendParticles(PARTICLE,
						player.getX(), player.getY() - 0.25, player.getZ(),
						10, 0.4, 0.12, 0.4, 1.5);
			}
		}
	}

	static boolean hasLeftAnchor(Vec3 anchor, Vec3 position) {
		return position.subtract(anchor).horizontalDistanceSqr() >= RELEASE_DISTANCE_SQR;
	}

	static void playSound(ServerPlayer player, boolean teleport) {
		ServerLevel level = player.level();
		level.playSound(null, player.getX(), player.getY(), player.getZ(),
				teleport ? SoundEvents.ENDERMAN_TELEPORT : SoundEvents.BUBBLE_COLUMN_BUBBLE_POP,
				SoundSource.PLAYERS, 1.0f, 1.0f);
	}
}
