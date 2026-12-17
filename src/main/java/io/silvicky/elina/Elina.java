package io.silvicky.elina;

import io.silvicky.elina.command.CommandRoot;
import io.silvicky.elina.flybreak.FlyBreakSync;
import io.silvicky.elina.tabtps.ElinaTabTPSPlatform;
import io.silvicky.elina.webmap.api.APIEntry;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.server.MinecraftServer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Elina implements ModInitializer {
	// This logger is used to write text to the console and the log file.
	// It is considered best practice to use your mod id as the logger's name.
	// That way, it's clear which mod wrote info, warnings, and errors.
	public static final String MOD_ID = "elina";
	public static MinecraftServer server=null;
    public static final Logger LOGGER = LoggerFactory.getLogger("elina");
	@Override
	public void onInitialize() {
		// This code runs as soon as Minecraft is in a mod-load-ready state.
		// However, some things (like resources) may still be uninitialized.
		// Proceed with mild caution.
		LOGGER.info("Loading Elina...");
		CommandRegistrationCallback.EVENT.register((dispatcher, _, _) -> CommandRoot.register(dispatcher));
		APIEntry.register();
		FlyBreakSync.register();
		ElinaTabTPSPlatform.initialize();
	}
}