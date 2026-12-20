package com.example.noblockoverlay.mixin;

import com.example.noblockoverlay.EffectState;
import com.example.noblockoverlay.NoBlockOverlayClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.InGameOverlayRenderer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameOverlayRenderer.class)
public abstract class InGameOverlayRendererMixin {
	@Unique
	private static boolean noBlockOverlay$loggedWallFailure;
	@Unique
	private static boolean noBlockOverlay$loggedWaterFailure;

	@Inject(
			method = "renderInWallOverlay(Lnet/minecraft/client/texture/Sprite;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;)V",
			at = @At("HEAD"),
			cancellable = true
	)
	private static void noBlockOverlay$hideInWallOverlay(
			Sprite sprite,
			MatrixStack matrices,
			VertexConsumerProvider vertexConsumers,
			CallbackInfo ci
	) {
		try {
			if (EffectState.active && EffectState.inSolid) {
				ci.cancel();
			}
		} catch (RuntimeException exception) {
			if (!noBlockOverlay$loggedWallFailure) {
				noBlockOverlay$loggedWallFailure = true;
				NoBlockOverlayClient.LOGGER.error("Could not suppress the wall overlay; using vanilla behavior", exception);
			}
		}
	}

	@Inject(
			method = "renderUnderwaterOverlay(Lnet/minecraft/client/MinecraftClient;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;)V",
			at = @At("HEAD"),
			cancellable = true
	)
	private static void noBlockOverlay$hideUnderwaterOverlay(
			MinecraftClient client,
			MatrixStack matrices,
			VertexConsumerProvider vertexConsumers,
			CallbackInfo ci
	) {
		try {
			if (EffectState.active && EffectState.inWater) {
				ci.cancel();
			}
		} catch (RuntimeException exception) {
			if (!noBlockOverlay$loggedWaterFailure) {
				noBlockOverlay$loggedWaterFailure = true;
				NoBlockOverlayClient.LOGGER.error("Could not suppress the underwater overlay; using vanilla behavior", exception);
			}
		}
	}
}
