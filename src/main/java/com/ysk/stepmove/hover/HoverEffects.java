package com.ysk.stepmove.hover;

import net.minecraft.core.particles.DustColorTransitionOptions;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

/** Sounds and particles for hover and teleport. */
final class HoverEffects {
	private static final DustColorTransitionOptions PARTICLE =
			new DustColorTransitionOptions(0xFF00FF, 0x00FFFF, 1.0f);

	private HoverEffects() {
	}

	static void teleported(ServerPlayer player) {
		play(player, SoundEvents.ENDERMAN_TELEPORT);
	}

	static void released(ServerPlayer player) {
		play(player, SoundEvents.BUBBLE_COLUMN_BUBBLE_POP);
	}

	static void hovering(ServerPlayer player) {
		player.level().sendParticles(PARTICLE,
				player.getX(), player.getY() - 0.25, player.getZ(),
				10, 0.4, 0.12, 0.4, 1.5);
	}

	private static void play(ServerPlayer player, SoundEvent sound) {
		player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
				sound, SoundSource.PLAYERS, 1.0f, 1.0f);
	}
}
