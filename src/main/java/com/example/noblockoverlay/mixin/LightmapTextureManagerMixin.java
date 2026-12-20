package com.example.noblockoverlay.mixin;

import com.example.noblockoverlay.EffectState;
import com.example.noblockoverlay.NoBlockOverlayClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.entity.effect.StatusEffects;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(LightmapTextureManager.class)
public abstract class LightmapTextureManagerMixin {
	@Unique
	private static boolean noBlockOverlay$loggedBrightnessFailure;

	@Redirect(
			method = "update(F)V",
			at = @At(value = "INVOKE", target = "Ljava/lang/Math;max(FF)F", ordinal = 0)
	)
	private float noBlockOverlay$useMaximumBrightness(float minimum, float brightness) {
		try {
			MinecraftClient client = MinecraftClient.getInstance();
			if (EffectState.active && client.player != null && !client.player.hasStatusEffect(StatusEffects.DARKNESS)) {
				return 1.0f;
			}
			return Math.max(minimum, brightness);
		} catch (RuntimeException exception) {
			if (!noBlockOverlay$loggedBrightnessFailure) {
				noBlockOverlay$loggedBrightnessFailure = true;
				NoBlockOverlayClient.LOGGER.error("Could not set maximum lightmap brightness; using vanilla behavior", exception);
			}
			return Math.max(minimum, brightness);
		}
	}
}
