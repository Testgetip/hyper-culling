package dev.hyperopt;

/** One preset profile. Every field is editable in config/hyperopt.json and in the Cloth screen.
 *  Distances are blocks. For hide* distances 0 = off. For shadow/nametag/animation, 1024 = never disabled. */
public class Settings {
    public boolean viewConeCulling = true;
    public int coneMarginDegrees = 45;
    public boolean occlusionCulling = false;
    public int occlusionMinDistance = 16;
    public int occlusionHideDelayChecks = 4;
    public int occlusionRecheckMillis = 100;
    public boolean undergroundCulling = false;
    public int undergroundMinDistance = 32;
    public int entityDistancePercent = 100;
    public int hideEntityDistance = 0;
    public int hideDecorEntityDistance = 0;
    public int hideBlockEntityDistance = 0;
    public int hideDecorBlockEntityDistance = 0;
    public boolean mobFreeze = false;
    public int freezeDistance = 64;
    /** 0 = no AI at all beyond freezeDistance; N = run AI one tick in N. */
    public int throttleInterval = 0;
    public int particlePercent = 100;
    public boolean keepCriticalParticles = true;
    public int shadowDistance = 1024;
    public int nametagDistance = 1024;
    public int animationDistance = 1024;
    public boolean weatherParticles = true;
    public boolean weatherRendering = true;
    public boolean clouds = true;
    public boolean stars = true;
    /** 1 = vanilla, N = update animated textures every Nth tick, 0 = freeze them. */
    public int textureAnimationInterval = 1;
    /** Same scale, for ambient block sounds and particles. */
    public int displayTickInterval = 1;
}
