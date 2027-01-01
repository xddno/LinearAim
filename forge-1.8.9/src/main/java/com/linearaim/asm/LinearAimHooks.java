package com.linearaim.asm;

import com.linearaim.client.config.LinearAimConfig;
import com.linearaim.core.AimMath;
import com.linearaim.core.LinearAimSettings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.GameSettings;

/**
 * Runtime side of the embedded coremod. These methods are called from the transformed
 * vanilla renderer, so they must not reference any other mod.
 */
public final class LinearAimHooks {
	private LinearAimHooks() {
	}

	/**
	 * Returns the vanilla slider value that makes the original cubic formula produce the
	 * configured linear horizontal multiplier.
	 */
	public static float getEffectiveSensitivity(GameSettings settings) {
		LinearAimSettings config = LinearAimConfig.get();
		if (!config.enabled) {
			return settings.mouseSensitivity;
		}
		return (float) AimMath.toVanillaSensitivity(
				AimMath.degreesToMultiplier(config.getSensitivity(), config.getMYaw()));
	}

	/**
	 * Applies the pitch ratio and takes over vanilla's Y inversion. The vanilla pitch
	 * multiplier is still applied after this method returns.
	 */
	public static float scaledMouseY(int deltaY) {
		LinearAimSettings config = LinearAimConfig.get();
		if (!config.enabled) {
			return (float) deltaY;
		}

		Minecraft minecraft = Minecraft.getMinecraft();
		double sign = config.invertY ? -1.0D : 1.0D;
		if (minecraft.gameSettings.invertMouse) {
			sign = -sign;
		}
		return (float) (deltaY * config.getPitchScale() * sign);
	}
}
