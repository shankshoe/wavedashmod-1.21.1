package com.wavedashmod;

import net.fabricmc.api.ModInitializer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.wavedashmod.Serverhandling.ServerSideHandling;
import com.wavedashmod.config.WavedashConfig;
import com.wavedashmod.config.WavedashConfigManager;

import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.serializer.GsonConfigSerializer;

public class Wavedashmod implements ModInitializer {
	public static final String MOD_ID = "wavedashmod";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		LOGGER.info("Selecting fox, final destination, 4 stocks, no items");
		WavedashConfigManager.init();
		ServerSideHandling.register();
	}
}