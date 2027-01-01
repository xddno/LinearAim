package com.linearaim.core;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AimMathTest {
	@Test
	void linearMultiplierRoundTripsThroughVanillaFormula() {
		double[] sensitivities = {0.05D, 0.5D, 1.0D, 6.25D, 6.82D, 30.0D};
		for (double sensitivity : sensitivities) {
			double multiplier = AimMath.degreesToMultiplier(sensitivity, 0.022D);
			double slider = AimMath.toVanillaSensitivity(multiplier);
			assertEquals(multiplier, AimMath.vanillaMultiplier(slider), 1.0E-12D);
		}
	}

	@Test
	void defaultSensitivityMatchesVanillaDefaultFeel() {
		assertEquals(1.0D, AimMath.vanillaMultiplier(0.5D), 1.0E-6D);
		assertEquals(0.15D, AimMath.vanillaEquivalentSensitivity() * 0.022D, 1.0E-12D);
	}

	@Test
	void snapAndClampRespectBounds() {
		assertEquals(1.235D, AimMath.snap(1.2346D, 0.005D), 1.0E-12D);
		assertEquals(0.05D, AimMath.clamp(0.0D, 0.05D, 30.0D), 0.0D);
		assertEquals(30.0D, AimMath.clamp(40.0D, 0.05D, 30.0D), 0.0D);
	}
}
