package com.example.noblockoverlay.mixin;

import com.example.noblockoverlay.EffectState;
import com.example.noblockoverlay.NoBlockOverlayClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.util.math.MathHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
	@Unique
	private static boolean noBlockOverlay$loggedStateFailure;
	@Unique
	private static boolean noBlockOverlay$loggedPortalWarpFailure;

	@Inject(
			method = "renderWorld(Lnet/minecraft/client/render/RenderTickCounter;)V",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/client/render/Camera;update(Lnet/minecraft/world/BlockView;Lnet/minecraft/entity/Entity;ZZF)V",
					shift = At.Shift.AFTER
			)
	)
	private void noBlockOverlay$updateEffectState(RenderTickCounter tickCounter, CallbackInfo ci) {
		try {
			EffectState.update(MinecraftClient.getInstance());
		} catch (RuntimeException exception) {
			EffectState.clear();
			if (!noBlockOverlay$loggedStateFailure) {
				noBlockOverlay$loggedStateFailure = true;
				NoBlockOverlayClient.LOGGER.error("Could not update cached overlay state; using vanilla behavior", exception);
			}
		}
	}

	@Redirect(
			method = "renderWorld(Lnet/minecraft/client/render/RenderTickCounter;)V",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/util/math/MathHelper;lerp(FFF)F",
					ordinal = 0
			)
	)
	private float noBlockOverlay$removePortalWarp(float delta, float previous, float current) {
		try {
			MinecraftClient client = MinecraftClient.getInstance();
			if (EffectState.inPortal && client.player != null && !client.player.hasStatusEffect(StatusEffects.NAUSEA)) {
				return 0.0f;
			}
			return MathHelper.lerp(delta, previous, current);
		} catch (RuntimeException exception) {
			if (!noBlockOverlay$loggedPortalWarpFailure) {
				noBlockOverlay$loggedPortalWarpFailure = true;
				NoBlockOverlayClient.LOGGER.error("Could not suppress portal distortion; using vanilla behavior", exception);
			}
			return MathHelper.lerp(delta, previous, current);
		}
	}
}
