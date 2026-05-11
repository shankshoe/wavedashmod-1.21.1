package com.wavedashmod.config;

import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.serializer.GsonConfigSerializer;

public class WavedashConfigManager {

    public static void init() {
        AutoConfig.register(
                WavedashConfig.class,
                GsonConfigSerializer::new
        );
    }

    public static WavedashConfig get() {
        return AutoConfig.getConfigHolder(WavedashConfig.class).getConfig();
    }
}