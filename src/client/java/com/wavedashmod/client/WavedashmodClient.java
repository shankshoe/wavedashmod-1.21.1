package com.wavedashmod.client;

import com.wavedashmod.client.input.WavedashInputHandler;

import net.fabricmc.api.ClientModInitializer;

public class WavedashmodClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		WavedashInputHandler handler = new WavedashInputHandler();
		handler.register();
	}
}