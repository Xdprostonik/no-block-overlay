package com.example.noblockoverlay.mixin;

import com.example.noblockoverlay.EffectState;
import com.example.noblockoverlay.NoBlockOverlayClient;
import com.example.noblockoverlay.config.OverlayConfig;
import net.minecraft.block.enums.CameraSubmersionType;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BackgroundRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.Fog;
import net.minecraft.client.render.FogShape;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffects;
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
	@Unique
	private static boolean noBlockOverlay$loggedAmbientFogFailure;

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
			if (EffectState.active
					&& (EffectState.inWater || EffectState.inLava || EffectState.inPowderSnow)
					&& !noBlockOverlay$hasFogStatusEffect(camera)) {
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
			if (EffectState.active
					&& (EffectState.inWater || EffectState.inLava || EffectState.inPowderSnow)
					&& !noBlockOverlay$hasFogStatusEffect(camera)) {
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

	@Redirect(
			method = "applyFog(Lnet/minecraft/client/render/Camera;Lnet/minecraft/client/render/BackgroundRenderer$FogType;Lorg/joml/Vector4f;FZF)Lnet/minecraft/client/render/Fog;",
			at = @At(value = "NEW", target = "net/minecraft/client/render/Fog")
	)
	private static Fog noBlockOverlay$removeAmbientFog(
			float start,
			float end,
			FogShape shape,
			float red,
			float green,
			float blue,
			float alpha
	) {
		try {
			if (OverlayConfig.isEnabled() && !noBlockOverlay$hasCurrentFogStatusEffect()) {
				return new Fog(1.0E30F, 2.0E30F, shape, red, green, blue, alpha);
			}
			return new Fog(start, end, shape, red, green, blue, alpha);
		} catch (RuntimeException exception) {
			if (!noBlockOverlay$loggedAmbientFogFailure) {
				noBlockOverlay$loggedAmbientFogFailure = true;
				NoBlockOverlayClient.LOGGER.error("Could not disable ambient fog; using vanilla behavior", exception);
			}
			return new Fog(start, end, shape, red, green, blue, alpha);
		}
	}

	@Unique
	private static boolean noBlockOverlay$hasCurrentFogStatusEffect() {
		MinecraftClient client = MinecraftClient.getInstance();
		if (client.gameRenderer == null) {
			return true;
		}
		Camera camera = client.gameRenderer.getCamera();
		return camera == null || noBlockOverlay$hasFogStatusEffect(camera);
	}

	@Unique
	private static boolean noBlockOverlay$hasFogStatusEffect(Camera camera) {
		Entity focusedEntity = camera.getFocusedEntity();
		return focusedEntity instanceof LivingEntity livingEntity
				&& (livingEntity.hasStatusEffect(StatusEffects.BLINDNESS)
				|| livingEntity.hasStatusEffect(StatusEffects.DARKNESS));
	}
}
