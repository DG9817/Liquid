package dev.liquid;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;

public final class ParticleBudget {
    private static int used;
    public static void reset() { used = 0; }
    public static boolean allow(ParticleOptions options) {
        var type = options.getType();
        boolean weather = type == ParticleTypes.RAIN || type == ParticleTypes.SPLASH || type == ParticleTypes.SNOWFLAKE;
        if (weather && !LiquidClient.SETTINGS.weatherParticles) return false;
        boolean limited = weather || type == ParticleTypes.ASH || type == ParticleTypes.WHITE_ASH || type == ParticleTypes.CLOUD;
        return !limited || used++ < LiquidClient.SETTINGS.particleBudget;
    }
}
