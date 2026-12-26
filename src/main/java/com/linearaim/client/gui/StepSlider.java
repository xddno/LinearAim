package com.linearaim.client.gui;

import com.linearaim.client.config.AimMath;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.resources.I18n;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.Locale;
import java.util.function.DoubleConsumer;

/**
 * A GuiButton-based slider with a fixed step. Dragging updates the value immediately.
 */
@SideOnly(Side.CLIENT)
public class StepSlider extends GuiButton {
	private final double min;
	private final double max;
	private final double step;
	private final int decimals;
	private final String labelKey;
	private final DoubleConsumer onChange;

	private double currentValue;
	private boolean dragging;

	public StepSlider(int id, int x, int y, int width, int height, String labelKey,
					  double min, double max, double step, int decimals, double initial,
					  DoubleConsumer onChange) {
		super(id, x, y, width, height, "");
		this.min = min;
		this.max = max;
		this.step = step;
		this.decimals = decimals;
		this.labelKey = labelKey;
		this.onChange = onChange;
		setCurrentValue(initial);
	}

	@Override
	public boolean mousePressed(Minecraft mc, int mouseX, int mouseY) {
		if (super.mousePressed(mc, mouseX, mouseY)) {
			this.dragging = true;
			updateFromMouse(mouseX);
			return true;
		}
		return false;
	}

	@Override
	protected void mouseDragged(Minecraft mc, int mouseX, int mouseY) {
		if (this.visible && this.dragging) {
			updateFromMouse(mouseX);
		}
	}

	@Override
	public void mouseReleased(int mouseX, int mouseY) {
		this.dragging = false;
	}

	private void updateFromMouse(int mouseX) {
		double ratio = (double) (mouseX - (this.xPosition + 4)) / (double) Math.max(1, this.width - 8);
		ratio = AimMath.clamp(ratio, 0.0D, 1.0D);
		this.currentValue = AimMath.clamp(
				AimMath.snap(this.min + ratio * (this.max - this.min), this.step),
				this.min, this.max);
		updateDisplay();
		this.onChange.accept(this.currentValue);
	}

	/** Sync the slider position without firing the change callback. */
	public void setCurrentValue(double value) {
		this.currentValue = AimMath.clamp(AimMath.snap(value, this.step), this.min, this.max);
		updateDisplay();
	}

	public double getCurrentValue() {
		return this.currentValue;
	}

	private void updateDisplay() {
		this.displayString = I18n.format(this.labelKey) + ": "
				+ String.format(Locale.ROOT, "%." + this.decimals + "f", this.currentValue);
	}

	@Override
	public void drawButton(Minecraft mc, int mouseX, int mouseY) {
		super.drawButton(mc, mouseX, mouseY);
		if (this.visible && this.max > this.min) {
			int handleX = this.xPosition + 2
					+ (int) ((this.currentValue - this.min) / (this.max - this.min) * (this.width - 4));
			Gui.drawRect(handleX, this.yPosition + this.height - 3,
					handleX + 2, this.yPosition + this.height, 0xFFFFFFFF);
		}
	}
}
