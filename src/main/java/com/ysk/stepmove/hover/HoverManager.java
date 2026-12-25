package com.ysk.stepmove.hover;

import com.ysk.stepmove.StepMoveMod;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.network.protocol.game.ClientboundUpdateAttributesPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * Owns which players are hovering and where they are anchored.
 * A hovering player floats with zero gravity until they move away from the anchor.
 *
 * <p>Gravity is cancelled with a transient attribute modifier rather than the
 * {@code NoGravity} flag: transient modifiers are never written to player data,
 * so an autosave or crash mid-hover cannot leave a player floating forever,
 * and a {@code NoGravity} set by someone else is left alone.
 *
 * <p>All methods run on the server thread.
 */
public final class HoverManager {
	/** Squared horizontal distance from the anchor that ends hovering. */
	static final double RELEASE_DISTANCE_SQR = 1.0;

	private static final Identifier MODIFIER_ID = Identifier.fromNamespaceAndPath(StepMoveMod.MOD_ID, "hover");
	private static final AttributeModifier ZERO_GRAVITY =
			new AttributeModifier(MODIFIER_ID, -1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);

	private record Anchor(ResourceKey<Level> dimension, Vec3 position) {
		boolean isLeftBy(ServerPlayer player) {
			return !dimension.equals(player.level().dimension()) || hasLeft(position, player.position());
		}
	}

	// Keyed by entity: a respawned player is a new entity and is handled by onRespawn.
	private final Map<ServerPlayer, Anchor> anchors = new IdentityHashMap<>();

	/** Starts (or re-anchors) hovering at {@code position}. */
	public void start(ServerPlayer player, Vec3 position) {
		AttributeInstance gravity = gravity(player);
		gravity.addOrUpdateTransientModifier(ZERO_GRAVITY);
		player.resetFallDistance();
		player.setDeltaMovement(Vec3.ZERO);
		// Players simulate their own movement, so the client must get both changes now and in
		// this order. Left to the entity tracker, the gravity change arrives a tick after the
		// stop, the client falls for that tick, and the leftover speed makes it sink slowly.
		player.connection.send(new ClientboundUpdateAttributesPacket(player.getId(), List.of(gravity)));
		player.connection.send(new ClientboundSetEntityMotionPacket(player));
		anchors.put(player, new Anchor(player.level().dimension(), position));
	}

	/** Ends hovering silently. Safe to call for players that are not hovering. */
	public void stop(ServerPlayer player) {
		if (anchors.remove(player) != null) restoreGravity(player);
	}

	public void onRespawn(ServerPlayer oldPlayer, ServerPlayer newPlayer) {
		anchors.remove(oldPlayer);
		// Attributes may be copied to the new entity, so make sure gravity is back.
		restoreGravity(newPlayer);
	}

	/** Forgets every player without touching them, for when the server has stopped. */
	public void clear() {
		anchors.clear();
	}

	public void tick() {
		Iterator<Map.Entry<ServerPlayer, Anchor>> it = anchors.entrySet().iterator();
		while (it.hasNext()) {
			Map.Entry<ServerPlayer, Anchor> entry = it.next();
			ServerPlayer player = entry.getKey();
			if (player.isRemoved()) {
				// Gone from the world without an event reaching us; nothing to restore.
				it.remove();
			} else if (!player.isAlive()) {
				continue; // Waiting to respawn.
			} else if (entry.getValue().isLeftBy(player)) {
				it.remove();
				restoreGravity(player);
				HoverEffects.released(player);
			} else {
				HoverEffects.hovering(player);
			}
		}
	}

	static boolean hasLeft(Vec3 anchor, Vec3 position) {
		return position.subtract(anchor).horizontalDistanceSqr() >= RELEASE_DISTANCE_SQR;
	}

	private static void restoreGravity(ServerPlayer player) {
		AttributeInstance gravity = gravity(player);
		if (gravity.removeModifier(MODIFIER_ID)) {
			player.resetFallDistance();
		}
	}

	private static AttributeInstance gravity(ServerPlayer player) {
		// Every LivingEntity has the gravity attribute.
		return player.getAttribute(Attributes.GRAVITY);
	}
}
