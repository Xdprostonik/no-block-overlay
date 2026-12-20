package com.example.noblockoverlay.mixin;

import com.example.noblockoverlay.EffectState;
import com.example.noblockoverlay.NoBlockOverlayClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public abstract class InGameHudMixin {
	@Shadow
	@Final
	private static Identifier POWDER_SNOW_OUTLINE;

	@Unique
	private static boolean noBlockOverlay$loggedSnowFailure;
	@Unique
	private static boolean noBlockOverlay$loggedPortalFailure;

	@Inject(
			method = "renderOverlay(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/util/Identifier;F)V",
			at = @At("HEAD"),
			cancellable = true
	)
	private void noBlockOverlay$hidePowderSnowOverlay(
			DrawContext context,
			Identifier texture,
			float opacity,
			CallbackInfo ci
	) {
		try {
			if (EffectState.active && EffectState.inPowderSnow && POWDER_SNOW_OUTLINE.equals(texture)) {
				ci.cancel();
			}
		} catch (RuntimeException exception) {
			if (!noBlockOverlay$loggedSnowFailure) {
				noBlockOverlay$loggedSnowFailure = true;
				NoBlockOverlayClient.LOGGER.error("Could not suppress the powder snow overlay; using vanilla behavior", exception);
			}
		}
	}

	@Inject(
			method = "renderPortalOverlay(Lnet/minecraft/client/gui/DrawContext;F)V",
			at = @At("HEAD"),
			cancellable = true
	)
	private void noBlockOverlay$hidePortalOverlay(DrawContext context, float nauseaStrength, CallbackInfo ci) {
		try {
			if (EffectState.active && EffectState.inPortal) {
				ci.cancel();
			}
		} catch (RuntimeException exception) {
			if (!noBlockOverlay$loggedPortalFailure) {
				noBlockOverlay$loggedPortalFailure = true;
				NoBlockOverlayClient.LOGGER.error("Could not suppress the portal overlay; using vanilla behavior", exception);
			}
		}
	}
}
