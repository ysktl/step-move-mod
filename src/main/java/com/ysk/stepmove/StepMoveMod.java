package com.ysk.stepmove;

import com.ysk.stepmove.hover.BookTeleport;
import com.ysk.stepmove.hover.HoverManager;
import com.ysk.stepmove.hover.SneakHoverTrigger;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;

public final class StepMoveMod implements ModInitializer {
	public static final String MOD_ID = "stepmove";

	@Override
	public void onInitialize() {
		HoverManager hover = new HoverManager();
		SneakHoverTrigger sneakTrigger = new SneakHoverTrigger(hover);
		BookTeleport bookTeleport = new BookTeleport(hover);

		UseItemCallback.EVENT.register(bookTeleport::onUseItem);

		// One pass per server tick, so players are handled exactly once
		// no matter how many dimensions are loaded.
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			sneakTrigger.tick(server);
			hover.tick();
		});

		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
			hover.stop(handler.player);
			sneakTrigger.forget(handler.player);
		});
		ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> hover.onRespawn(oldPlayer, newPlayer));
		// The integrated server restarts inside one client, so drop state from the old one.
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
			hover.clear();
			sneakTrigger.clear();
		});
	}
}
