package com.example.noblockoverlay;

import com.example.noblockoverlay.config.OverlayConfig;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.enums.CameraSubmersionType;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.Camera;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.FluidState;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.math.BlockPos;

public final class EffectState {
	private static final BlockPos.Mutable SAMPLE_POS = new BlockPos.Mutable();

	public static boolean active;
	public static boolean inSolid;
	public static boolean inWater;
	public static boolean inLava;
	public static boolean inPowderSnow;
	public static boolean inPortal;

	private EffectState() {
	}

	public static void clear() {
		active = false;
		inSolid = false;
		inWater = false;
		inLava = false;
		inPowderSnow = false;
		inPortal = false;
	}

	public static void update(MinecraftClient client) {
		clear();
		ClientPlayerEntity player = client.player;
		ClientWorld world = client.world;
		Camera camera = client.gameRenderer == null ? null : client.gameRenderer.getCamera();
		if (!OverlayConfig.isEnabled() || player == null || world == null) {
			return;
		}

		double eyeX = player.getX();
		double eyeY = player.getEyeY();
		double eyeZ = player.getZ();
		SAMPLE_POS.set(eyeX, eyeY, eyeZ);
		BlockState eyeBlock = world.getBlockState(SAMPLE_POS);
		FluidState eyeFluid = world.getFluidState(SAMPLE_POS);

		boolean eyeWater = isSubmerged(eyeFluid, FluidTags.WATER, world, SAMPLE_POS, eyeY);
		boolean eyeLava = isSubmerged(eyeFluid, FluidTags.LAVA, world, SAMPLE_POS, eyeY);
		boolean eyePowderSnow = eyeBlock.isOf(Blocks.POWDER_SNOW);
		boolean eyePortal = eyeBlock.isOf(Blocks.NETHER_PORTAL);
		boolean eyeSolid = !player.noClip && isVanillaInWallBlock(player, world, SAMPLE_POS);

		boolean cameraSolid = false;
		boolean cameraPortal = false;
		boolean cameraWater = false;
		boolean cameraLava = false;
		boolean cameraPowderSnow = false;
		if (camera != null && camera.isReady()) {
			double cameraX = camera.getPos().x;
			double cameraY = camera.getPos().y;
			double cameraZ = camera.getPos().z;
			SAMPLE_POS.set(cameraX, cameraY, cameraZ);
			BlockState cameraBlock = world.getBlockState(SAMPLE_POS);
			cameraSolid = isVisionBlocking(cameraBlock, world, SAMPLE_POS);
			cameraPortal = cameraBlock.isOf(Blocks.NETHER_PORTAL);

			CameraSubmersionType submersionType = camera.getSubmersionType();
			cameraWater = submersionType == CameraSubmersionType.WATER;
			cameraLava = submersionType == CameraSubmersionType.LAVA;
			cameraPowderSnow = submersionType == CameraSubmersionType.POWDER_SNOW;
		}

		inSolid = eyeSolid || cameraSolid;
		inWater = eyeWater || cameraWater;
		inLava = eyeLava || cameraLava;
		inPowderSnow = eyePowderSnow || cameraPowderSnow;
		inPortal = eyePortal || cameraPortal || (player.portalManager != null && player.portalManager.isInPortal());
		active = inSolid || inWater || inLava || inPowderSnow || inPortal;
	}

	private static boolean isSubmerged(
			FluidState fluid,
			TagKey<Fluid> tag,
			ClientWorld world,
			BlockPos pos,
			double y
	) {
		return fluid.isIn(tag) && y < (double) pos.getY() + fluid.getHeight(world, pos);
	}

	private static boolean isVanillaInWallBlock(
			ClientPlayerEntity player,
			ClientWorld world,
			BlockPos.Mutable samplePos
	) {
		for (int index = 0; index < 8; index++) {
			double x = player.getX() + ((float) (index & 1) - 0.5f) * player.getWidth() * 0.8f;
			double y = player.getEyeY() + ((float) (index >> 1 & 1) - 0.5f) * 0.1f * player.getScale();
			double z = player.getZ() + ((float) (index >> 2 & 1) - 0.5f) * player.getWidth() * 0.8f;
			SAMPLE_POS.set(x, y, z);
			if (isVisionBlocking(world.getBlockState(SAMPLE_POS), world, SAMPLE_POS)) {
				return true;
			}
		}
		return false;
	}

	private static boolean isVisionBlocking(BlockState state, ClientWorld world, BlockPos pos) {
		return state.getRenderType() != BlockRenderType.INVISIBLE && state.shouldBlockVision(world, pos);
	}
}
