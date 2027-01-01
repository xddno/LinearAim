package com.linearaim.client;

import com.linearaim.client.config.LinearAimConfig;
import com.linearaim.core.AimMath;
import com.linearaim.core.LinearAimSettings;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommand;
import net.minecraft.command.ICommandSender;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentText;

import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Client-side command, for example:
 * <pre>
 *   /linearaim
 *   /linearaim sensitivity 6.25
 *   /linearaim y_scale 1.0
 *   /linearaim m_yaw 0.022
 *   /linearaim m_pitch 0.022
 *   /linearaim invertY true
 *   /linearaim enabled false
 *   /linearaim reset
 * </pre>
 */
public final class LinearAimCommand implements ICommand {
	@Override
	public String getCommandName() {
		return "linearaim";
	}

	@Override
	public String getCommandUsage(ICommandSender sender) {
		return "/linearaim <sensitivity|y_scale|m_yaw|m_pitch|invertY|enabled|reset> [value]";
	}

	@Override
	public List<String> getCommandAliases() {
		return Collections.emptyList();
	}

	@Override
	public void processCommand(ICommandSender sender, String[] args) throws CommandException {
		LinearAimSettings config = LinearAimConfig.get();
		if (args.length == 0) {
			printAll(sender, config);
			return;
		}

		String command = args[0].toLowerCase(Locale.ROOT);
		if ("reset".equals(command)) {
			config.resetToDefaults();
			config.save();
			message(sender, "[LinearAim] reset to defaults");
			printAll(sender, config);
			return;
		}

		if (args.length < 2) {
			message(sender, "[LinearAim] " + getCommandUsage(sender));
			return;
		}

		if ("sensitivity".equals(command)) {
			Double value = parseDouble(sender, args[1]);
			if (value != null) {
				config.sensitivity = AimMath.clamp(
						AimMath.snap(value, LinearAimConfig.SENSITIVITY_STEP),
						LinearAimConfig.MIN_SENSITIVITY, LinearAimConfig.MAX_SENSITIVITY);
				config.save();
				reply(sender, "sensitivity", config.getSensitivity(), 3);
			}
		} else if ("y_scale".equals(command)) {
			Double value = parseDouble(sender, args[1]);
			if (value != null) {
				config.sensitivityYScale = AimMath.clamp(
						AimMath.snap(value, LinearAimConfig.Y_SCALE_STEP),
						LinearAimConfig.MIN_Y_SCALE, LinearAimConfig.MAX_Y_SCALE);
				config.save();
				reply(sender, "sensitivity_y_scale", config.getSensitivityYScale(), 2);
			}
		} else if ("m_yaw".equals(command)) {
			Double value = parseDouble(sender, args[1]);
			if (value != null) {
				config.mYaw = AimMath.clamp(
						AimMath.snap(value, LinearAimConfig.M_STEP),
						LinearAimConfig.MIN_M, LinearAimConfig.MAX_M);
				config.save();
				reply(sender, "m_yaw", config.getMYaw(), 3);
			}
		} else if ("m_pitch".equals(command)) {
			Double value = parseDouble(sender, args[1]);
			if (value != null) {
				config.mPitch = AimMath.clamp(
						AimMath.snap(value, LinearAimConfig.M_STEP),
						LinearAimConfig.MIN_M, LinearAimConfig.MAX_M);
				config.save();
				reply(sender, "m_pitch", config.getMPitch(), 3);
			}
		} else if ("inverty".equals(command)) {
			Boolean value = parseBoolean(sender, args[1]);
			if (value != null) {
				config.invertY = value;
				config.save();
				message(sender, "[LinearAim] invertY " + (config.invertY ? "on" : "off"));
			}
		} else if ("enabled".equals(command)) {
			Boolean value = parseBoolean(sender, args[1]);
			if (value != null) {
				config.enabled = value;
				config.save();
				message(sender, "[LinearAim] " + (config.enabled
						? "linear sensitivity enabled"
						: "vanilla sensitivity restored"));
			}
		} else {
			message(sender, "[LinearAim] " + getCommandUsage(sender));
		}
	}

	private static Double parseDouble(ICommandSender sender, String text) {
		try {
			return Double.parseDouble(text);
		} catch (NumberFormatException exception) {
			message(sender, "[LinearAim] expected a number, got: " + text);
			return null;
		}
	}

	private static Boolean parseBoolean(ICommandSender sender, String text) {
		if ("true".equalsIgnoreCase(text)) {
			return Boolean.TRUE;
		}
		if ("false".equalsIgnoreCase(text)) {
			return Boolean.FALSE;
		}
		message(sender, "[LinearAim] expected true or false, got: " + text);
		return null;
	}

	private static void message(ICommandSender sender, String text) {
		sender.addChatMessage(new ChatComponentText(text));
	}

	private static void reply(ICommandSender sender, String name, double value, int decimals) {
		message(sender, "[LinearAim] " + name + " = "
				+ String.format(Locale.ROOT, "%." + decimals + "f", value));
	}

	private static void printAll(ICommandSender sender, LinearAimSettings config) {
		message(sender, "[LinearAim]");
		reply(sender, "sensitivity", config.getSensitivity(), 3);
		reply(sender, "sensitivity_y_scale", config.getSensitivityYScale(), 2);
		reply(sender, "m_yaw", config.getMYaw(), 3);
		reply(sender, "m_pitch", config.getMPitch(), 3);
		message(sender, "[LinearAim] invertY = " + config.invertY);
		message(sender, "[LinearAim] enabled = " + config.enabled);
	}

	@Override
	public boolean canCommandSenderUseCommand(ICommandSender sender) {
		return true;
	}

	@Override
	public List<String> addTabCompletionOptions(ICommandSender sender, String[] args, BlockPos pos) {
		return null;
	}

	@Override
	public boolean isUsernameIndex(String[] args, int index) {
		return false;
	}

	@Override
	public int compareTo(ICommand other) {
		return getCommandName().compareTo(other.getCommandName());
	}
}
