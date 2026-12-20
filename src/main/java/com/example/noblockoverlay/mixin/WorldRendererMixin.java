package com.example.noblockoverlay.mixin;

import com.example.noblockoverlay.EffectState;
import com.example.noblockoverlay.NoBlockOverlayClient;
import net.minecraft.client.render.WorldRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(WorldRenderer.class)
public abstract class WorldRendererMixin {
	@Unique
	private static boolean noBlockOverlay$loggedCullingFailure;

	@ModifyVariable(
			method = "setupTerrain(Lnet/minecraft/client/render/Camera;Lnet/minecraft/client/render/Frustum;ZZ)V",
			at = @At("HEAD"),
			argsOnly = true,
			ordinal = 1
	)
	private boolean noBlockOverlay$disableOpaqueCameraCulling(boolean spectator) {
		try {
			return spectator || EffectState.active && EffectState.inSolid;
		} catch (RuntimeException exception) {
			if (!noBlockOverlay$loggedCullingFailure) {
				noBlockOverlay$loggedCullingFailure = true;
				NoBlockOverlayClient.LOGGER.error("Could not adjust opaque-camera chunk culling; using vanilla behavior", exception);
			}
			return spectator;
		}
	}
}
