package com.linearaim;

import com.linearaim.client.LinearAimClient;
import com.linearaim.client.config.LinearAimConfig;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(
		modid = LinearAim.MOD_ID,
		name = "LinearAim",
		version = BuildInfo.VERSION,
		clientSideOnly = true,
		acceptableRemoteVersions = "*",
		acceptedMinecraftVersions = "[1.8.9]"
)
public final class LinearAim {
	public static final String MOD_ID = "linearaim";
	public static final Logger LOGGER = LogManager.getLogger(MOD_ID);

	@Mod.EventHandler
	public void preInit(FMLPreInitializationEvent event) {
		LinearAimConfig.setConfigDirectory(event.getModConfigurationDirectory().toPath());
	}

	@Mod.EventHandler
	public void init(FMLInitializationEvent event) {
		LinearAimClient.init();
	}
}
