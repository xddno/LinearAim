package com.linearaim.client;

import com.linearaim.LinearAim;
import com.linearaim.client.gui.LinearAimConfigScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.client.ClientCommandHandler;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.lwjgl.input.Keyboard;

/**
 * Forge 1.8.9 client entry point. Runtime dependencies are limited to Minecraft and Forge.
 */
@SideOnly(Side.CLIENT)
public final class LinearAimClient {
	private static KeyBinding openConfigKey;

	private LinearAimClient() {
	}

	public static void init() {
		openConfigKey = new KeyBinding(
				"key.linearaim.open_config",
				Keyboard.KEY_F10,
				"key.categories.linearaim");
		ClientRegistry.registerKeyBinding(openConfigKey);
		ClientCommandHandler.instance.registerCommand(new LinearAimCommand());
		MinecraftForge.EVENT_BUS.register(new LinearAimClient());
		LinearAim.LOGGER.info("LinearAim loaded: vanilla sensitivity is now controlled linearly");
	}

	@SubscribeEvent
	public void onClientTick(TickEvent.ClientTickEvent event) {
		if (event.phase != TickEvent.Phase.END) {
			return;
		}

		Minecraft minecraft = Minecraft.getMinecraft();
		while (openConfigKey.isPressed()) {
			if (minecraft.thePlayer != null) {
				minecraft.displayGuiScreen(new LinearAimConfigScreen(null));
			}
		}
	}
}
