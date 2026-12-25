package com.ysk.stepmove.client.mixin;

import com.ysk.stepmove.client.StepController;
import net.minecraft.client.KeyMapping;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Reports each up-to-down transition of a key mapping. Key-repeat calls arrive already down and are skipped. */
@Mixin(KeyMapping.class)
abstract class KeyMappingMixin {
	@Shadow
	private boolean isDown;

	@Inject(method = "setDown", at = @At("HEAD"))
	private void stepmove$onSetDown(boolean down, CallbackInfo ci) {
		if (down && !isDown) {
			StepController.INSTANCE.onKeyPressed((KeyMapping) (Object) this);
		}
	}
}
