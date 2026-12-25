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
			StepMoveConfig.KeyStepConfig key = direction.config(config);
			StepMoveConfig.KeyStepConfig fallback = direction.config(defaults);
			keys.addEntry(entries
					.startBooleanToggle(Component.translatable("stepmove.config.enabled." + name), key.enabled)
					.setDefaultValue(fallback.enabled)
					.setSaveConsumer(v -> key.enabled = v)
					.build());
			keys.addEntry(entries
					.startDoubleField(Component.translatable("stepmove.config.strength." + name), key.strength)
					.setMin(StepMoveConfig.MIN_STRENGTH).setMax(StepMoveConfig.MAX_STRENGTH)
					.setDefaultValue(fallback.strength)
					.setSaveConsumer(v -> key.strength = v)
					.build());
		}

		ConfigCategory general = builder.getOrCreateCategory(Component.translatable("stepmove.config.category.general"));
		general.addEntry(entries
				.startLongField(Component.translatable("stepmove.config.doubleTapTimeout"), config.doubleTapTimeout)
				.setMin(StepMoveConfig.MIN_DOUBLE_TAP_TIMEOUT).setMax(StepMoveConfig.MAX_DOUBLE_TAP_TIMEOUT)
				.setDefaultValue(defaults.doubleTapTimeout)
				.setSaveConsumer(v -> config.doubleTapTimeout = v)
				.build());
		general.addEntry(entries
				.startLongField(Component.translatable("stepmove.config.holdPreventionTime"), config.holdPreventionTime)
				.setMin(StepMoveConfig.MIN_HOLD_PREVENTION).setMax(StepMoveConfig.MAX_HOLD_PREVENTION)
				.setDefaultValue(defaults.holdPreventionTime)
				.setSaveConsumer(v -> config.holdPreventionTime = v)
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
