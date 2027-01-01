package com.linearaim.client.config;

import com.linearaim.LinearAim;
import com.linearaim.core.LinearAimSettings;
import com.linearaim.core.SettingsLog;
import com.linearaim.core.SettingsStore;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;

import java.nio.file.Path;
import java.util.function.DoubleSupplier;

/**
 * Fabric 26.3 配置入口：只负责提供路径、日志和原版灵敏度读取，其余逻辑在 common。
 */
public final class LinearAimConfig {
	private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve("linearaim.json");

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
		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft == null || minecraft.options == null) {
			return Double.NaN;
		}
		return minecraft.options.sensitivity().get();
	};

	private static LinearAimSettings instance;

	private LinearAimConfig() {
	}

	public static LinearAimSettings get() {
		if (instance == null) {
			instance = new SettingsStore(PATH, VANILLA_SENSITIVITY, LOG).load();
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
