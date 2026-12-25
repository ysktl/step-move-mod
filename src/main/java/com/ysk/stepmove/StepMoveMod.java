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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class StepMoveMod implements ModInitializer {
	public static final String MOD_ID = "stepmove";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		HoverManager hover = new HoverManager();
		SneakHoverTrigger sneakTrigger = new SneakHoverTrigger(hover);
		BookTeleport bookTeleport = new BookTeleport(hover);

		UseItemCallback.EVENT.register(bookTeleport::onUseItem);

		// One pass per server tick over the player list, so players are handled
		// exactly once no matter how many dimensions are loaded.
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			sneakTrigger.tick(server);
			hover.tick(server);
		});

		// Hovering is runtime-only state. Release it before the player is saved
		// so NoGravity never ends up persisted in player data.
		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
			hover.release(handler.player);
			sneakTrigger.forget(handler.player);
		});
		ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> hover.release(newPlayer));
		ServerLifecycleEvents.SERVER_STOPPING.register(hover::releaseAll);
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> sneakTrigger.clear());
	}
}
