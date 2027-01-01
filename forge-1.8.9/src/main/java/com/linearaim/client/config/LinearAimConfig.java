package com.linearaim.client.config;

import com.linearaim.LinearAim;
import com.linearaim.core.LinearAimSettings;
import com.linearaim.core.SettingsLog;
import com.linearaim.core.SettingsStore;
import net.minecraft.client.Minecraft;

import java.io.File;
import java.nio.file.Path;
import java.util.function.DoubleSupplier;

/**
 * Forge 1.8.9 配置入口：只负责提供路径、日志和原版灵敏度读取，其余逻辑在 common。
 */
public final class LinearAimConfig {
	private static final SettingsLog LOG = new SettingsLog() {
		@Override
		public void info(String message) {
			LinearAim.LOGGER.info(message);
		}

		@Override
		public void warn(String message, Throwable error) {
			if (error == null) {
				LinearAim.LOGGER.warn(message);
			} else {
				LinearAim.LOGGER.warn(message, error);
			}
		}

		@Override
		public void error(String message, Throwable error) {
			if (error == null) {
				LinearAim.LOGGER.error(message);
			} else {
				LinearAim.LOGGER.error(message, error);
			}
		}
	};

	private static final DoubleSupplier VANILLA_SENSITIVITY = () -> {
		Minecraft minecraft = Minecraft.getMinecraft();
		if (minecraft == null || minecraft.gameSettings == null) {
			return Double.NaN;
		}
		return minecraft.gameSettings.mouseSensitivity;
	};

	private static Path path;
	private static LinearAimSettings instance;

	private LinearAimConfig() {
	}

	/** Called from the mod's pre-initialization event. */
	public static void setConfigDirectory(Path configDirectory) {
		path = configDirectory.resolve("linearaim.json");
		instance = null;
	}

	private static Path configPath() {
		if (path == null) {
			// Defensive fallback for early access before the pre-init event.
			path = new File(Minecraft.getMinecraft().mcDataDir, "config").toPath().resolve("linearaim.json");
		}
		return path;
	}

	public static LinearAimSettings get() {
		if (instance == null) {
			instance = new SettingsStore(configPath(), VANILLA_SENSITIVITY, LOG).load();
		}
		return instance;
	}

	public static final double MIN_SENSITIVITY = LinearAimSettings.MIN_SENSITIVITY;
	public static final double MAX_SENSITIVITY = LinearAimSettings.MAX_SENSITIVITY;
	public static final double SENSITIVITY_STEP = LinearAimSettings.SENSITIVITY_STEP;
	public static final double MIN_Y_SCALE = LinearAimSettings.MIN_Y_SCALE;
	public static final double MAX_Y_SCALE = LinearAimSettings.MAX_Y_SCALE;
	public static final double Y_SCALE_STEP = LinearAimSettings.Y_SCALE_STEP;
	public static final double MIN_M = LinearAimSettings.MIN_M;
	public static final double MAX_M = LinearAimSettings.MAX_M;
	public static final double M_STEP = LinearAimSettings.M_STEP;
}
