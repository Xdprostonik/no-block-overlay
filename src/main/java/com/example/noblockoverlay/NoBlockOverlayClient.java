package com.example.noblockoverlay;

import com.example.noblockoverlay.config.OverlayConfig;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class NoBlockOverlayClient implements ClientModInitializer {
	public static final String MOD_ID = "no-block-overlay";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	private static final String TOGGLE_CATEGORY = "category.no-block-overlay";
	private static KeyBinding toggleKey;

	@Override
	public void onInitializeClient() {
		OverlayConfig.load();
		toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
				"key.no-block-overlay.toggle",
				InputUtil.Type.KEYSYM,
				GLFW.GLFW_KEY_EQUAL,
				TOGGLE_CATEGORY
		));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (toggleKey.wasPressed()) {
				if (client.currentScreen == null) {
					OverlayConfig.setEnabled(!OverlayConfig.isEnabled());
				}
			}
		});
	}
}
