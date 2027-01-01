package com.linearaim.client.gui;

import com.linearaim.client.config.LinearAimConfig;
import com.linearaim.core.AimMath;
import com.linearaim.core.LinearAimSettings;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.resources.I18n;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.lwjgl.input.Keyboard;

import java.io.IOException;
import java.util.Locale;

/**
 * LinearAim configuration screen, split into a basic and an advanced page.
 */
@SideOnly(Side.CLIENT)
public class LinearAimConfigScreen extends GuiScreen {
	private static final int ROW_WIDTH = 200;
	private static final int PAGE_BASIC = 0;
	private static final int PAGE_ADVANCED = 1;

	private static final int TAB_BASIC = 0;
	private static final int TAB_ADVANCED = 1;
	private static final int SENSITIVITY_SLIDER = 10;
	private static final int SENSITIVITY_MINUS = 11;
	private static final int SENSITIVITY_PLUS = 12;
	private static final int SENSITIVITY_APPLY = 13;
	private static final int YAW_SLIDER = 20;
	private static final int PITCH_SLIDER = 21;
	private static final int Y_SCALE_SLIDER = 22;
	private static final int INVERT_BUTTON = 23;
	private static final int ENABLED_BUTTON = 24;
	private static final int RESET_BUTTON = 30;
	private static final int DONE_BUTTON = 31;

	private final GuiScreen parent;
	private final LinearAimSettings config = LinearAimConfig.get();

	private int page = PAGE_BASIC;
	private int top;

	private StepSlider sensitivitySlider;
	private StepSlider yawSlider;
	private StepSlider pitchSlider;
	private StepSlider yScaleSlider;
	private GuiTextField sensitivityBox;
	private GuiButton invertButton;
	private GuiButton enabledButton;

	public LinearAimConfigScreen(GuiScreen parent) {
		this.parent = parent;
	}

	@Override
	public void initGui() {
		this.buttonList.clear();
		int cx = this.width / 2;
		this.top = Math.max(4, (this.height - 212) / 2);
		this.sensitivitySlider = null;
		this.yawSlider = null;
		this.pitchSlider = null;
		this.yScaleSlider = null;
		this.sensitivityBox = null;
		this.invertButton = null;
		this.enabledButton = null;

		addTabs(cx);
		if (this.page == PAGE_BASIC) {
			initBasicPage(cx);
		} else {
			initAdvancedPage(cx);
		}

		int bottomY = Math.min(this.top + 178, this.height - 42);
		this.buttonList.add(new GuiButton(RESET_BUTTON, cx - 101, bottomY, 100, 20,
				I18n.format("linearaim.button.reset")));
		this.buttonList.add(new GuiButton(DONE_BUTTON, cx + 1, bottomY, 100, 20,
				I18n.format("linearaim.button.done")));
	}

	private void addTabs(int cx) {
		int tabY = this.top + 18;
		GuiButton basicTab = new GuiButton(TAB_BASIC, cx - 101, tabY, 100, 18,
				I18n.format("linearaim.tab.basic"));
		basicTab.enabled = this.page != PAGE_BASIC;
		this.buttonList.add(basicTab);

		GuiButton advancedTab = new GuiButton(TAB_ADVANCED, cx + 1, tabY, 100, 18,
				I18n.format("linearaim.tab.advanced"));
		advancedTab.enabled = this.page != PAGE_ADVANCED;
		this.buttonList.add(advancedTab);
	}

	private void initBasicPage(int cx) {
		int y0 = this.top + 46;

		this.sensitivitySlider = new StepSlider(SENSITIVITY_SLIDER, cx - ROW_WIDTH / 2 + 2, y0,
				ROW_WIDTH - 4, 20, "linearaim.option.sensitivity",
				LinearAimConfig.MIN_SENSITIVITY, LinearAimConfig.MAX_SENSITIVITY,
				LinearAimConfig.SENSITIVITY_STEP, 3, this.config.getSensitivity(),
				value -> {
					this.config.sensitivity = value;
					this.config.save();
					syncSensitivityBox(false);
				});
		this.buttonList.add(this.sensitivitySlider);

		this.buttonList.add(new GuiButton(SENSITIVITY_MINUS, cx - ROW_WIDTH / 2 - 22, y0, 20, 20, "-"));
		this.buttonList.add(new GuiButton(SENSITIVITY_PLUS, cx + ROW_WIDTH / 2 + 2, y0, 20, 20, "+"));

		int y1 = y0 + 26;
		this.sensitivityBox = new GuiTextField(0, this.fontRendererObj,
				cx - ROW_WIDTH / 2, y1, ROW_WIDTH - 66, 20);
		this.sensitivityBox.setMaxStringLength(12);
		this.sensitivityBox.setText(format(this.config.getSensitivity(), 3));
		this.sensitivityBox.setCursorPositionEnd();
		this.buttonList.add(new GuiButton(SENSITIVITY_APPLY, cx + ROW_WIDTH / 2 - 62, y1, 62, 20,
				I18n.format("linearaim.button.apply")));
	}

	private void initAdvancedPage(int cx) {
		int y0 = this.top + 46;

		this.yawSlider = new StepSlider(YAW_SLIDER, cx - ROW_WIDTH / 2, y0, ROW_WIDTH, 20,
				"linearaim.option.mYaw", LinearAimConfig.MIN_M, LinearAimConfig.MAX_M,
				LinearAimConfig.M_STEP, 3, this.config.getMYaw(),
				value -> {
					this.config.mYaw = value;
					this.config.save();
				});
		this.buttonList.add(this.yawSlider);

		int y1 = y0 + 24;
		this.pitchSlider = new StepSlider(PITCH_SLIDER, cx - ROW_WIDTH / 2, y1, ROW_WIDTH, 20,
				"linearaim.option.mPitch", LinearAimConfig.MIN_M, LinearAimConfig.MAX_M,
				LinearAimConfig.M_STEP, 3, this.config.getMPitch(),
				value -> {
					this.config.mPitch = value;
					this.config.save();
				});
		this.buttonList.add(this.pitchSlider);

		int y2 = y1 + 24;
		this.yScaleSlider = new StepSlider(Y_SCALE_SLIDER, cx - ROW_WIDTH / 2, y2, ROW_WIDTH, 20,
				"linearaim.option.yScale", LinearAimConfig.MIN_Y_SCALE, LinearAimConfig.MAX_Y_SCALE,
				LinearAimConfig.Y_SCALE_STEP, 2, this.config.getSensitivityYScale(),
				value -> {
					this.config.sensitivityYScale = value;
					this.config.save();
				});
		this.buttonList.add(this.yScaleSlider);

		this.invertButton = new GuiButton(INVERT_BUTTON, cx - ROW_WIDTH / 2, y2 + 26,
				ROW_WIDTH, 20, invertLabel());
		this.buttonList.add(this.invertButton);

		this.enabledButton = new GuiButton(ENABLED_BUTTON, cx - ROW_WIDTH / 2, y2 + 50,
				ROW_WIDTH, 20, enabledLabel());
		this.buttonList.add(this.enabledButton);
	}

	private String invertLabel() {
		return I18n.format("linearaim.option.invertY") + ": "
				+ I18n.format(this.config.invertY ? "linearaim.on" : "linearaim.off");
	}

	private String enabledLabel() {
		return I18n.format("linearaim.option.enabled") + ": "
				+ I18n.format(this.config.enabled ? "linearaim.on" : "linearaim.off");
	}

	private void switchPage(int newPage) {
		if (this.page != newPage) {
			this.page = newPage;
			this.buttonList.clear();
			initGui();
		}
	}

	private void nudge(double delta) {
		this.config.nudgeSensitivity(delta);
		this.config.save();
		if (this.sensitivitySlider != null) {
			this.sensitivitySlider.setCurrentValue(this.config.getSensitivity());
		}
		syncSensitivityBox(true);
	}

	private void applySensitivityText() {
		if (this.sensitivityBox == null) {
			return;
		}
		try {
			double parsed = Double.parseDouble(this.sensitivityBox.getText().trim());
			if (parsed > 0.0D) {
				this.config.sensitivity = AimMath.clamp(
						AimMath.snap(parsed, LinearAimConfig.SENSITIVITY_STEP),
						LinearAimConfig.MIN_SENSITIVITY, LinearAimConfig.MAX_SENSITIVITY);
				this.config.save();
				if (this.sensitivitySlider != null) {
					this.sensitivitySlider.setCurrentValue(this.config.getSensitivity());
				}
			}
		} catch (NumberFormatException ignored) {
			// Intermediate input such as "1." or an empty field.
		}
	}

	private void commitSensitivityBox() {
		applySensitivityText();
		syncSensitivityBox(true);
	}

	private void syncSensitivityBox(boolean force) {
		if (this.sensitivityBox == null || (this.sensitivityBox.isFocused() && !force)) {
			return;
		}
		this.sensitivityBox.setText(format(this.config.getSensitivity(), 3));
		this.sensitivityBox.setCursorPositionEnd();
	}

	private static String format(double value, int decimals) {
		return String.format(Locale.ROOT, "%." + decimals + "f", value);
	}

	@Override
	protected void actionPerformed(GuiButton button) throws IOException {
		switch (button.id) {
			case TAB_BASIC:
				switchPage(PAGE_BASIC);
				break;
			case TAB_ADVANCED:
				switchPage(PAGE_ADVANCED);
				break;
			case SENSITIVITY_MINUS:
				nudge(-LinearAimConfig.SENSITIVITY_STEP);
				break;
			case SENSITIVITY_PLUS:
				nudge(LinearAimConfig.SENSITIVITY_STEP);
				break;
			case SENSITIVITY_APPLY:
				commitSensitivityBox();
				break;
			case INVERT_BUTTON:
				this.config.invertY = !this.config.invertY;
				this.config.save();
				this.invertButton.displayString = invertLabel();
				break;
			case ENABLED_BUTTON:
				this.config.enabled = !this.config.enabled;
				this.config.save();
				this.enabledButton.displayString = enabledLabel();
				break;
			case RESET_BUTTON:
				this.config.resetToDefaults();
				this.config.save();
				this.buttonList.clear();
				initGui();
				break;
			case DONE_BUTTON:
				this.mc.displayGuiScreen(this.parent);
				break;
			default:
				break;
		}
	}

	@Override
	protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
		if (this.sensitivityBox != null) {
			this.sensitivityBox.mouseClicked(mouseX, mouseY, mouseButton);
		}
		super.mouseClicked(mouseX, mouseY, mouseButton);
	}

	@Override
	protected void keyTyped(char typedChar, int keyCode) throws IOException {
		if (keyCode == Keyboard.KEY_ESCAPE) {
			this.mc.displayGuiScreen(this.parent);
			return;
		}

		if (this.sensitivityBox != null && this.sensitivityBox.isFocused()
				&& this.sensitivityBox.textboxKeyTyped(typedChar, keyCode)) {
			applySensitivityText();
			return;
		}

		if (this.page == PAGE_BASIC && keyCode == Keyboard.KEY_LEFT) {
			nudge(-LinearAimConfig.SENSITIVITY_STEP);
			return;
		}
		if (this.page == PAGE_BASIC && keyCode == Keyboard.KEY_RIGHT) {
			nudge(LinearAimConfig.SENSITIVITY_STEP);
			return;
		}

		super.keyTyped(typedChar, keyCode);
	}

	@Override
	public void updateScreen() {
		super.updateScreen();
		if (this.sensitivityBox != null) {
			this.sensitivityBox.updateCursorCounter();
		}
	}

	@Override
	public void drawScreen(int mouseX, int mouseY, float partialTicks) {
		super.drawScreen(mouseX, mouseY, partialTicks);

		int cx = this.width / 2;
		drawCenteredString(this.fontRendererObj, I18n.format("linearaim.title"), cx, this.top + 4, 0xFFFFFF);

		String hint;
		if (!this.config.enabled) {
			hint = I18n.format("linearaim.hint.disabled");
		} else if (this.page == PAGE_BASIC) {
			hint = I18n.format("linearaim.hint.enabled",
					format(this.config.getSensitivity(), 3),
					format(this.config.degreesPerCount(), 3));
		} else {
			hint = I18n.format("linearaim.hint.advanced",
					format(this.config.getPitchScale(), 2));
		}
		drawCenteredString(this.fontRendererObj, hint, cx, this.height - 16, 0xFFA0A0A0);

		if (this.sensitivityBox != null) {
			this.sensitivityBox.drawTextBox();
		}
	}

	@Override
	public void onGuiClosed() {
		this.config.save();
	}
}
