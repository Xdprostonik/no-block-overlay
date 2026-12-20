package com.example.noblockoverlay.mixin;

import com.example.noblockoverlay.EffectState;
import com.example.noblockoverlay.NoBlockOverlayClient;
import net.minecraft.block.enums.CameraSubmersionType;
import net.minecraft.client.render.BackgroundRenderer;
import net.minecraft.client.render.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(BackgroundRenderer.class)
public abstract class BackgroundRendererMixin {
	@Unique
	private static boolean noBlockOverlay$loggedColorFailure;
	@Unique
	private static boolean noBlockOverlay$loggedFogFailure;

	@Redirect(
			method = "getFogColor(Lnet/minecraft/client/render/Camera;FLnet/minecraft/client/world/ClientWorld;IF)Lorg/joml/Vector4f;",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/client/render/Camera;getSubmersionType()Lnet/minecraft/block/enums/CameraSubmersionType;"
			)
	)
	private static CameraSubmersionType noBlockOverlay$useLandFogColor(Camera camera) {
		try {
			CameraSubmersionType type = camera.getSubmersionType();
			if (EffectState.active && (EffectState.inWater || EffectState.inLava || EffectState.inPowderSnow)) {
				return CameraSubmersionType.NONE;
			}
			return type;
		} catch (RuntimeException exception) {
			if (!noBlockOverlay$loggedColorFailure) {
				noBlockOverlay$loggedColorFailure = true;
				NoBlockOverlayClient.LOGGER.error("Could not neutralize submerged fog color; using vanilla behavior", exception);
			}
			return camera.getSubmersionType();
		}
	}

	@Redirect(
			method = "applyFog(Lnet/minecraft/client/render/Camera;Lnet/minecraft/client/render/BackgroundRenderer$FogType;Lorg/joml/Vector4f;FZF)Lnet/minecraft/client/render/Fog;",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/client/render/Camera;getSubmersionType()Lnet/minecraft/block/enums/CameraSubmersionType;"
			)
	)
	private static CameraSubmersionType noBlockOverlay$useLandFogDistance(Camera camera) {
		try {
			CameraSubmersionType type = camera.getSubmersionType();
			if (EffectState.active && (EffectState.inWater || EffectState.inLava || EffectState.inPowderSnow)) {
				return CameraSubmersionType.NONE;
			}
			return type;
		} catch (RuntimeException exception) {
			if (!noBlockOverlay$loggedFogFailure) {
				noBlockOverlay$loggedFogFailure = true;
				NoBlockOverlayClient.LOGGER.error("Could not neutralize submerged fog distance; using vanilla behavior", exception);
			}
			return camera.getSubmersionType();
		}
	}
}
