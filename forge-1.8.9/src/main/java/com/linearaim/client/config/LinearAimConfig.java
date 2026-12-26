package com.linearaim.client.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.annotations.SerializedName;
import com.linearaim.LinearAim;
import net.minecraft.client.Minecraft;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

/**
 * LinearAim configuration, stored at {@code config/linearaim.json}.
 *
 * <p>Parameters use mainstream FPS semantics:
 * <pre>
 *   degrees per count (horizontal) = sensitivity * m_yaw
 *   degrees per count (vertical)   = sensitivity * m_pitch * sensitivity_y_scale
 * </pre>
 */
public final class LinearAimConfig {
	/** Current format version: from 2 onward sensitivity uses the angle-based scale. */
	private static final int CONFIG_VERSION = 2;

	/** Sensitivity range and step (1 step = 0.005). */
	public static final double MIN_SENSITIVITY = 0.05D;
	public static final double MAX_SENSITIVITY = 30.0D;
	public static final double SENSITIVITY_STEP = 0.005D;

	/** sensitivity_y_scale range and step. */
	public static final double MIN_Y_SCALE = 0.1D;
	public static final double MAX_Y_SCALE = 3.0D;
	public static final double Y_SCALE_STEP = 0.01D;

	/** m_yaw / m_pitch range and step. */
	public static final double MIN_M = 0.001D;
	public static final double MAX_M = 0.100D;
	public static final double M_STEP = 0.001D;

	public static final double DEFAULT_M = AimMath.DEFAULT_DEGREES_PER_COUNT;
	public static final double DEFAULT_Y_SCALE = 1.0D;
	/** Linear sensitivity matching the vanilla default feel (about 6.82). */
	public static final double DEFAULT_SENSITIVITY = 6.82D;

	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static Path path;
	private static LinearAimConfig instance;

	/** Configuration format version, used to migrate old configs to the angle-based scale. */
	public int configVersion = 0;

	/** Whether linear sensitivity is enabled. Disabling restores vanilla behaviour. */
	public boolean enabled = true;

	/** Linear sensitivity: degrees per count = sensitivity * m_yaw. */
	public double sensitivity = DEFAULT_SENSITIVITY;

	/** Additional vertical multiplier (sensitivity_y_scale). */
	public double sensitivityYScale = DEFAULT_Y_SCALE;

	/** Horizontal angle factor (m_yaw), in degrees per count. */
	public double mYaw = DEFAULT_M;

	/** Vertical angle factor (m_pitch), in degrees per count. */
	public double mPitch = DEFAULT_M;

	/** Invert the Y axis (overrides vanilla's "Invert Mouse" option). */
	public boolean invertY = false;

	/** Old field name, kept so old configs migrate to sensitivityYScale. */
	@SerializedName("verticalSensitivity")
	private Double legacyVerticalSensitivity;

	/** Called from the mod's pre-initialization event. */
	public static void setConfigDirectory(Path configDirectory) {
		path = configDirectory.resolve("linearaim.json");
	}

	private static Path configPath() {
		if (path == null) {
			// Defensive fallback for early access before the pre-init event.
			path = new File(Minecraft.getMinecraft().mcDataDir, "config").toPath().resolve("linearaim.json");
		}
		return path;
	}

	public static LinearAimConfig get() {
		if (instance == null) {
			instance = load();
		}
		return instance;
	}

	private static LinearAimConfig load() {
		Path configPath = configPath();
		if (Files.exists(configPath)) {
			try {
				String json = new String(Files.readAllBytes(configPath), StandardCharsets.UTF_8);
				LinearAimConfig loaded = GSON.fromJson(json, LinearAimConfig.class);
				if (loaded != null) {
					loaded.migrateLegacy();
					loaded.sanitize();
					return loaded;
				}
			} catch (Exception exception) {
				LinearAim.LOGGER.warn("Failed to read LinearAim config, using defaults", exception);
			}
		}

		LinearAimConfig fresh = new LinearAimConfig();
		fresh.configVersion = CONFIG_VERSION;
		fresh.migrateFromVanilla();
		fresh.save();
		return fresh;
	}

	/**
	 * V1 sensitivity was the raw vanilla turn multiplier. Back up the old file and reset
	 * only sensitivity to the new default; all other parameters are preserved.
	 */
	private void migrateLegacy() {
		if (this.legacyVerticalSensitivity != null) {
			this.sensitivityYScale = this.legacyVerticalSensitivity;
			this.legacyVerticalSensitivity = null;
		}
		if (this.configVersion < CONFIG_VERSION) {
			backupLegacyFile();
			this.sensitivity = DEFAULT_SENSITIVITY;
			this.configVersion = CONFIG_VERSION;
			LinearAim.LOGGER.info("Old LinearAim config detected; sensitivity reset to {} (backup: linearaim.json.v1.bak)",
					String.format(Locale.ROOT, "%.3f", DEFAULT_SENSITIVITY));
		}
	}

	private static void backupLegacyFile() {
		try {
			Path configPath = configPath();
			Path backup = configPath.resolveSibling("linearaim.json.v1.bak");
			if (!Files.exists(backup) && Files.exists(configPath)) {
				Files.copy(configPath, backup);
			}
		} catch (IOException exception) {
			LinearAim.LOGGER.warn("Failed to back up old LinearAim config", exception);
		}
	}

	/**
	 * On first launch without a config, convert the current vanilla slider value to the
	 * equivalent linear sensitivity so installing the mod does not change the feel.
	 */
	private void migrateFromVanilla() {
		try {
			Minecraft minecraft = Minecraft.getMinecraft();
			if (minecraft != null && minecraft.gameSettings != null) {
				double vanilla = minecraft.gameSettings.mouseSensitivity;
				this.sensitivity = AimMath.clamp(
						AimMath.snap(AimMath.vanillaMultiplier(vanilla)
								* AimMath.vanillaEquivalentSensitivity(), SENSITIVITY_STEP),
						MIN_SENSITIVITY, MAX_SENSITIVITY);
				LinearAim.LOGGER.info("Converted vanilla sensitivity {} to linear sensitivity {}",
						String.format(Locale.ROOT, "%.3f", vanilla),
						String.format(Locale.ROOT, "%.3f", this.sensitivity));
			}
		} catch (Throwable throwable) {
			LinearAim.LOGGER.warn("Could not read vanilla sensitivity, using defaults", throwable);
		}
	}

	/** Clamp and snap out-of-range values. */
	public void sanitize() {
		this.sensitivity = AimMath.clamp(
				AimMath.snap(this.sensitivity, SENSITIVITY_STEP), MIN_SENSITIVITY, MAX_SENSITIVITY);
		this.sensitivityYScale = AimMath.clamp(
				AimMath.snap(this.sensitivityYScale, Y_SCALE_STEP), MIN_Y_SCALE, MAX_Y_SCALE);
		this.mYaw = AimMath.clamp(AimMath.snap(this.mYaw, M_STEP), MIN_M, MAX_M);
		this.mPitch = AimMath.clamp(AimMath.snap(this.mPitch, M_STEP), MIN_M, MAX_M);
	}

	public double getSensitivity() {
		return AimMath.clamp(AimMath.snap(this.sensitivity, SENSITIVITY_STEP),
				MIN_SENSITIVITY, MAX_SENSITIVITY);
	}

	public double getSensitivityYScale() {
		return AimMath.clamp(AimMath.snap(this.sensitivityYScale, Y_SCALE_STEP), MIN_Y_SCALE, MAX_Y_SCALE);
	}

	public double getMYaw() {
		return AimMath.clamp(AimMath.snap(this.mYaw, M_STEP), MIN_M, MAX_M);
	}

	public double getMPitch() {
		return AimMath.clamp(AimMath.snap(this.mPitch, M_STEP), MIN_M, MAX_M);
	}

	/** Vertical multiplier relative to horizontal. */
	public double getPitchScale() {
		return (getMPitch() / getMYaw()) * getSensitivityYScale();
	}

	/** Degrees per count (horizontal). */
	public double degreesPerCount() {
		return getSensitivity() * getMYaw();
	}

	/** Move sensitivity by the given number of 0.005 steps. */
	public void nudgeSensitivity(double step) {
		this.sensitivity = AimMath.clamp(
				AimMath.snap(this.sensitivity + step, SENSITIVITY_STEP),
				MIN_SENSITIVITY, MAX_SENSITIVITY);
	}

	public void resetToDefaults() {
		this.enabled = true;
		this.sensitivity = DEFAULT_SENSITIVITY;
		this.sensitivityYScale = DEFAULT_Y_SCALE;
		this.mYaw = DEFAULT_M;
		this.mPitch = DEFAULT_M;
		this.invertY = false;
	}

	public void save() {
		try {
			Path configPath = configPath();
			Files.createDirectories(configPath.getParent());
			Files.write(configPath, GSON.toJson(this).getBytes(StandardCharsets.UTF_8));
		} catch (IOException exception) {
			LinearAim.LOGGER.error("Failed to save LinearAim config: " + configPath(), exception);
		}
	}
}
