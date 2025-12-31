package com.dolphin2point0.prometheus;

import eu.midnightdust.lib.config.MidnightConfig;

public class Config extends MidnightConfig {
    public static final String VOICE_INTERACTION = "Voicechat Interaction";

    @Entry(category = VOICE_INTERACTION, min = -127.0, max = 0.0, isSlider = true)
    public static double breathThreshold = -30.0;
    @Entry(category = VOICE_INTERACTION, min = 0.0, max = 90.0, isSlider = true)
    public static double maxFacingAngle = 30.0;
    @Entry(category = VOICE_INTERACTION, min = 0.0, max = 100.0, isSlider = true)
    public static double breathHeatAmount = 30.0;
    @Entry(category = VOICE_INTERACTION, min = 0)
    public static int breathCooldown = 1;
    @Entry(category = VOICE_INTERACTION, min = 0)
    public static double heatLossPerSecond = 20;
    @Entry(category = VOICE_INTERACTION, min = 0)
    public static double veryHotCampfireHeat = 100;
}
