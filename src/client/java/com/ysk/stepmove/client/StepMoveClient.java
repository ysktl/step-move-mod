package com.ysk.stepmove.client;

import com.ysk.stepmove.client.config.StepMoveConfig;
import net.fabricmc.api.ClientModInitializer;

/** Step input arrives through {@link StepController}; this only loads the settings. */
public final class StepMoveClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		StepMoveConfig.load();
	}
}
