package com.wavedashmod.config;

import me.shedaniel.autoconfig.ConfigData;
import me.shedaniel.autoconfig.annotation.Config;

@Config(name = "wavedashmod")
public class WavedashConfig implements ConfigData {

    // AIR PHASE
    public int airPhaseDuration = 5;

    // SHIFT LOCK
    public int shiftLockDuration = 2;

    // GROUND SLIDE
    public int slidePhaseDuration = 5;

    // MOVEMENT
    public double traction = 1.4;
    public double maxSlideSpeed = 1.0;
    public double maxBoostSpeed = 1.0;

    // BOOST
    public double boostStrength = 0.7;
    public double downwardForce = -0.7;
}