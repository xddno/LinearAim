package com.linearaim.core;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.function.DoubleSupplier;

/**
 * 配置文件读写和迁移。所有平台相关部分都通过构造参数注入。
 */
public final class SettingsStore {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	private final Path path;
	private final DoubleSupplier vanillaSensitivity;
	private final SettingsLog log;

	public SettingsStore(Path path, DoubleSupplier vanillaSensitivity, SettingsLog log) {
		this.path = path;
		this.vanillaSensitivity = vanillaSensitivity;
		this.log = log;
	}

	public LinearAimSettings load() {
		if (Files.exists(path)) {
			try {
				String json = new String(Files.readAllBytes(path), StandardCharsets.UTF_8);
				LinearAimSettings loaded = GSON.fromJson(json, LinearAimSettings.class);
				if (loaded != null) {
					loaded.attachStore(this);
					migrateLegacy(loaded);
					loaded.sanitize();
					return loaded;
				}
			} catch (Exception exception) {
				log.warn("读取 LinearAim 配置失败，将使用默认值", exception);
			}
		}

		LinearAimSettings fresh = new LinearAimSettings();
		fresh.configVersion = LinearAimSettings.CONFIG_VERSION;
		fresh.attachStore(this);
		migrateFromVanilla(fresh);
		save(fresh);
		return fresh;
	}

	/**
	 * 旧格式的 sensitivity 是原版转速乘数（v1），与主流 FPS 的角度数值没有对应关系。
	 * 这里备份旧文件，再把 sensitivity 重置为默认值，其余参数保留。
	 */
	private void migrateLegacy(LinearAimSettings settings) {
		Double legacyVertical = settings.getLegacyVerticalSensitivity();
		if (legacyVertical != null) {
			settings.sensitivityYScale = legacyVertical;
			settings.clearLegacyVerticalSensitivity();
		}
		if (settings.configVersion < LinearAimSettings.CONFIG_VERSION) {
			backupLegacyFile();
			settings.sensitivity = LinearAimSettings.DEFAULT_SENSITIVITY;
			settings.configVersion = LinearAimSettings.CONFIG_VERSION;
			log.info("检测到旧版配置，已将 sensitivity 重置为默认的线性数值 "
					+ String.format(Locale.ROOT, "%.3f", LinearAimSettings.DEFAULT_SENSITIVITY)
					+ "（旧文件备份为 linearaim.json.v1.bak）");
		}
	}

	/** 迁移前把旧配置复制一份，任何情况下都不丢数据。 */
	private void backupLegacyFile() {
		try {
			Path backup = path.resolveSibling("linearaim.json.v1.bak");
			if (!Files.exists(backup) && Files.exists(path)) {
				Files.copy(path, backup);
			}
		} catch (IOException exception) {
			log.warn("备份旧配置失败", exception);
		}
	}

	/**
	 * 首次使用（没有配置文件）时，把原版灵敏度换算成等效的线性灵敏度。
	 */
	private void migrateFromVanilla(LinearAimSettings settings) {
		double vanilla;
		try {
			vanilla = vanillaSensitivity.getAsDouble();
		} catch (Throwable throwable) {
			log.warn("读取原版灵敏度失败，使用默认值", throwable);
			return;
		}
		if (Double.isNaN(vanilla)) {
			log.warn("原版灵敏度尚不可用，使用默认值", null);
			return;
		}

		settings.sensitivity = AimMath.clamp(
				AimMath.snap(AimMath.vanillaMultiplier(vanilla)
						* AimMath.vanillaEquivalentSensitivity(), LinearAimSettings.SENSITIVITY_STEP),
				LinearAimSettings.MIN_SENSITIVITY, LinearAimSettings.MAX_SENSITIVITY);
		log.info("已从原版灵敏度 " + String.format(Locale.ROOT, "%.3f", vanilla)
				+ " 换算为线性灵敏度 "
				+ String.format(Locale.ROOT, "%.3f", settings.sensitivity));
	}

	public void save(LinearAimSettings settings) {
		try {
			if (path.getParent() != null) {
				Files.createDirectories(path.getParent());
			}
			Files.write(path, GSON.toJson(settings).getBytes(StandardCharsets.UTF_8));
		} catch (IOException exception) {
			log.error("保存 LinearAim 配置失败: " + path, exception);
		}
	}
}
