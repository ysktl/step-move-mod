package com.ysk.stepmove.client.config;

import com.ysk.stepmove.client.StepDirection;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.Locale;

/** Cloth Config screen. Only loaded when Cloth Config is installed. */
final class StepMoveConfigScreen {
	private StepMoveConfigScreen() {
	}

	static Screen create(Screen parent) {
		StepMoveConfig config = StepMoveConfig.get();
		StepMoveConfig defaults = new StepMoveConfig();

		ConfigBuilder builder = ConfigBuilder.create()
				.setParentScreen(parent)
				.setTitle(Component.translatable("stepmove.config.title"))
				.setSavingRunnable(StepMoveConfig::save);
		ConfigEntryBuilder entries = builder.entryBuilder();

		ConfigCategory keys = builder.getOrCreateCategory(Component.translatable("stepmove.config.category.keys"));
		for (StepDirection direction : StepDirection.values()) {
			String name = direction.name().toLowerCase(Locale.ROOT);
			StepMoveConfig.Step step = config.step(direction);
			StepMoveConfig.Step fallback = defaults.step(direction);
			keys.addEntry(entries
					.startBooleanToggle(Component.translatable("stepmove.config.enabled." + name), step.enabled)
					.setDefaultValue(fallback.enabled)
					.setSaveConsumer(v -> step.enabled = v)
					.build());
			keys.addEntry(entries
					.startDoubleField(Component.translatable("stepmove.config.strength." + name), step.strength)
					.setMin(StepMoveConfig.MIN_STRENGTH).setMax(StepMoveConfig.MAX_STRENGTH)
					.setDefaultValue(fallback.strength)
					.setSaveConsumer(v -> step.strength = v)
					.build());
		}

		ConfigCategory general = builder.getOrCreateCategory(Component.translatable("stepmove.config.category.general"));
		general.addEntry(entries
				.startLongField(Component.translatable("stepmove.config.maxTapInterval"), config.maxTapIntervalMs)
				.setMin(StepMoveConfig.MAX_TAP_INTERVAL_LOWEST).setMax(StepMoveConfig.MAX_TAP_INTERVAL_HIGHEST)
				.setDefaultValue(defaults.maxTapIntervalMs)
				.setSaveConsumer(v -> config.maxTapIntervalMs = v)
				.build());
		general.addEntry(entries
				.startLongField(Component.translatable("stepmove.config.minTapInterval"), config.minTapIntervalMs)
				.setMin(StepMoveConfig.MIN_TAP_INTERVAL_LOWEST).setMax(StepMoveConfig.MIN_TAP_INTERVAL_HIGHEST)
				.setDefaultValue(defaults.minTapIntervalMs)
				.setSaveConsumer(v -> config.minTapIntervalMs = v)
				.build());
		general.addEntry(entries
				.startBooleanToggle(Component.translatable("stepmove.config.disableWhileSneaking"), config.disableWhileSneaking)
				.setDefaultValue(defaults.disableWhileSneaking)
				.setSaveConsumer(v -> config.disableWhileSneaking = v)
				.build());
		general.addEntry(entries
				.startBooleanToggle(Component.translatable("stepmove.config.disableInAir"), config.disableInAir)
				.setDefaultValue(defaults.disableInAir)
				.setSaveConsumer(v -> config.disableInAir = v)
				.build());
		general.addEntry(entries
				.startBooleanToggle(Component.translatable("stepmove.config.enableInCreative"), config.enableInCreative)
				.setDefaultValue(defaults.enableInCreative)
				.setSaveConsumer(v -> config.enableInCreative = v)
				.build());

		return builder.build();
	}
}
