package com.linearaim.core;

import com.google.gson.annotations.SerializedName;

/**
 * 与加载器无关的配置数据模型。JSON 字段名和配置文件路径保持与 1.x 版本一致。
 *
 * <p>该类只使用 Java 8 可用语法/API，以便旧版本工程和新版本工程共享同一份源码。
 */
public final class LinearAimSettings {
	/** 当前配置格式版本：2 起 sensitivity 使用角度语义。 */
	public static final int CONFIG_VERSION = 2;

	/** 灵敏度可调范围与步长（1 step = 0.005）。 */
	public static final double MIN_SENSITIVITY = 0.05D;
	public static final double MAX_SENSITIVITY = 30.0D;
	public static final double SENSITIVITY_STEP = 0.005D;

	/** sensitivity_y_scale 范围与步长。 */
	public static final double MIN_Y_SCALE = 0.1D;
	public static final double MAX_Y_SCALE = 3.0D;
	public static final double Y_SCALE_STEP = 0.01D;

	/** m_yaw / m_pitch 范围与步长。 */
	public static final double MIN_M = 0.001D;
	public static final double MAX_M = 0.100D;
	public static final double M_STEP = 0.001D;

	public static final double DEFAULT_M = AimMath.DEFAULT_DEGREES_PER_COUNT;
	public static final double DEFAULT_Y_SCALE = 1.0D;
	/** 原版默认手感对应的线性灵敏度（约 6.82）。 */
	public static final double DEFAULT_SENSITIVITY = 6.82D;

	/** 配置格式版本，用于把旧配置迁移到角度语义。 */
	public int configVersion = 0;

	/** 是否启用线性灵敏度。关闭后完全回到原版行为。 */
	public boolean enabled = true;

	/** 线性灵敏度：每计数转角 = sensitivity * m_yaw 度。 */
	public double sensitivity = DEFAULT_SENSITIVITY;

	/** 垂直方向额外倍率（主流 FPS 的 sensitivity_y_scale）。 */
	public double sensitivityYScale = DEFAULT_Y_SCALE;

	/** 水平角度系数（主流 FPS 的 m_yaw），单位：度/计数。 */
	public double mYaw = DEFAULT_M;

	/** 垂直角度系数（主流 FPS 的 m_pitch），单位：度/计数。 */
	public double mPitch = DEFAULT_M;

	/** 反转 Y 轴（会接管原版的“反转鼠标”设置）。 */
	public boolean invertY = false;

	/** 旧版本的字段名，仅用于把老配置迁移到 sensitivityYScale。 */
	@SerializedName("verticalSensitivity")
	private Double legacyVerticalSensitivity;

	/** 由 SettingsStore 在加载后注入，不参与 JSON 序列化。 */
	private transient SettingsStore store;

	public LinearAimSettings() {
	}

	void attachStore(SettingsStore store) {
		this.store = store;
	}

	/** 通过所属的 SettingsStore 保存配置；脱离存储时静默跳过。 */
	public void save() {
		if (store != null) {
			store.save(this);
		}
	}

	Double getLegacyVerticalSensitivity() {
		return legacyVerticalSensitivity;
	}

	void clearLegacyVerticalSensitivity() {
		legacyVerticalSensitivity = null;
	}

	/** 校正越界或未吸附的数值。 */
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
		return AimMath.clamp(AimMath.snap(this.sensitivityYScale, Y_SCALE_STEP),
				MIN_Y_SCALE, MAX_Y_SCALE);
	}

	public double getMYaw() {
		return AimMath.clamp(AimMath.snap(this.mYaw, M_STEP), MIN_M, MAX_M);
	}

	public double getMPitch() {
		return AimMath.clamp(AimMath.snap(this.mPitch, M_STEP), MIN_M, MAX_M);
	}

	/**
	 * 垂直方向相对于水平的额外倍率。
	 * 水平倍率已经包含在 {@code sensitivity * m_yaw} 里，这里只处理剩下的部分。
	 */
	public double getPitchScale() {
		return (getMPitch() / getMYaw()) * getSensitivityYScale();
	}

	/** 每计数转多少度（水平）。 */
	public double degreesPerCount() {
		return getSensitivity() * getMYaw();
	}

	/** 以 0.005 为单位步进（step 可以是负数）。 */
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
}
