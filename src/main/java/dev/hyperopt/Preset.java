package dev.hyperopt;

public enum Preset {
    LOW, BALANCED, NORMAL, AGGRESSIVE, MAXIMUM_PERFORMANCE;

    public Settings defaults() {
        Settings s = new Settings();
        if (this == LOW) return s;
        s.occlusionCulling = true;
        s.mobFreeze = true;
        if (this == BALANCED) {
            s.coneMarginDegrees = 25; s.throttleInterval = 4; s.particlePercent = 75;
            return s;
        }
        s.coneMarginDegrees = 18; s.occlusionMinDistance = 12; s.occlusionHideDelayChecks = 3;
        s.undergroundCulling = true; s.freezeDistance = 50; s.particlePercent = 50; s.animationDistance = 48;
        if (this == NORMAL) return s;
        s.coneMarginDegrees = 10; s.occlusionMinDistance = 8; s.occlusionHideDelayChecks = 2;
        s.undergroundMinDistance = 24; s.hideDecorEntityDistance = 28; s.hideDecorBlockEntityDistance = 28;
        s.freezeDistance = 36; s.particlePercent = 25; s.shadowDistance = 24; s.animationDistance = 32;
        s.weatherParticles = false; s.textureAnimationInterval = 2; s.displayTickInterval = 4;
        if (this == AGGRESSIVE) return s;
        s.coneMarginDegrees = 5; s.occlusionMinDistance = 4; s.occlusionHideDelayChecks = 1;
        s.undergroundMinDistance = 16; s.hideEntityDistance = 32; s.hideDecorEntityDistance = 24;
        s.hideBlockEntityDistance = 20; s.hideDecorBlockEntityDistance = 20; s.freezeDistance = 24;
        s.particlePercent = 5; s.shadowDistance = 12; s.nametagDistance = 16; s.animationDistance = 16;
        s.weatherRendering = false; s.clouds = false; s.stars = false;
        s.textureAnimationInterval = 4; s.displayTickInterval = 8;
        return s;
    }

    public static Preset parse(String name) {
        if (name.equalsIgnoreCase("max")) return MAXIMUM_PERFORMANCE;
        return valueOf(name.toUpperCase(java.util.Locale.ROOT));
    }
}
