package com.example.noblockoverlay.config;

import com.example.noblockoverlay.NoBlockOverlayClient;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import net.fabricmc.loader.api.FabricLoader;

public final class OverlayConfig {
	private static final Path CONFIG_PATH =
			FabricLoader.getInstance().getConfigDir().resolve("no-block-overlay.json");
	private static boolean enabled = true;
	private static boolean loggedConfigFailure;

	private OverlayConfig() {
	}

	public static void load() {
		try {
			if (!Files.exists(CONFIG_PATH)) {
				logConfigFailure("Configuration file is missing; using enabled defaults", null);
				return;
			}

			try (Reader reader = Files.newBufferedReader(CONFIG_PATH, StandardCharsets.UTF_8)) {
				var parsed = JsonParser.parseReader(reader);
				if (!parsed.isJsonObject()) {
					throw new JsonParseException("Expected a JSON object");
				}
				JsonObject root = parsed.getAsJsonObject();
				if (!root.has("schemaVersion") || !root.get("schemaVersion").isJsonPrimitive()
						|| !root.get("schemaVersion").getAsJsonPrimitive().isNumber()
						|| root.get("schemaVersion").getAsInt() != 1
						|| !root.has("enabled") || !root.get("enabled").isJsonPrimitive()
						|| !root.get("enabled").getAsJsonPrimitive().isBoolean()) {
					throw new JsonParseException("Unsupported or malformed configuration");
				}

				enabled = root.get("enabled").getAsBoolean();
			}
		} catch (IOException | SecurityException | JsonParseException
				| IllegalStateException | NumberFormatException exception) {
			enabled = true;
			logConfigFailure("Could not read configuration; using enabled defaults", exception);
		}
	}

	public static boolean isEnabled() {
		return enabled;
	}

	public static void setEnabled(boolean value) {
		enabled = value;
		save();
	}

	private static void save() {
		Path temporaryPath = CONFIG_PATH.resolveSibling("no-block-overlay.json.tmp");
		JsonObject root = new JsonObject();
		root.addProperty("schemaVersion", 1);
		root.addProperty("enabled", enabled);

		try {
			Files.createDirectories(CONFIG_PATH.getParent());
			Files.writeString(temporaryPath, root.toString(), StandardCharsets.UTF_8);
			Files.move(
					temporaryPath,
					CONFIG_PATH,
					StandardCopyOption.ATOMIC_MOVE,
					StandardCopyOption.REPLACE_EXISTING
			);
		} catch (AtomicMoveNotSupportedException exception) {
			logConfigFailure("Atomic configuration replacement is not supported", exception);
		} catch (IOException | SecurityException exception) {
			logConfigFailure("Could not save configuration", exception);
		} finally {
			try {
				Files.deleteIfExists(temporaryPath);
			} catch (IOException | SecurityException exception) {
				logConfigFailure("Could not remove temporary configuration file", exception);
			}
		}
	}

	private static void logConfigFailure(String message, Exception exception) {
		if (loggedConfigFailure) {
			return;
		}
		loggedConfigFailure = true;
		if (exception == null) {
			NoBlockOverlayClient.LOGGER.warn(message);
		} else {
			NoBlockOverlayClient.LOGGER.warn(message, exception);
		}
	}
}
