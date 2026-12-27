package dev.liquid;

import net.minecraft.client.CloudStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.PreferredGraphicsApi;
import net.minecraft.server.level.ParticleStatus;

public record VideoProfile(int distance, double entities, int cap, ParticleStatus particles,
        CloudStatus clouds, int blend, PreferredGraphicsApi backend, int budget, boolean weather) {
    public static VideoProfile capture() {
        var o = Minecraft.getInstance().options;
        return new VideoProfile(o.renderDistance().get(), o.entityDistanceScaling().get(),
            o.framerateLimit().get(), o.particles().get(), o.cloudStatus().get(),
            o.biomeBlendRadius().get(), o.preferredGraphicsBackend().get(),
            LiquidClient.SETTINGS.particleBudget, LiquidClient.SETTINGS.weatherParticles);
    }
    public void apply() {
        var o = Minecraft.getInstance().options;
        o.renderDistance().set(distance);
        o.entityDistanceScaling().set(entities);
        o.framerateLimit().set(cap);
        o.particles().set(particles);
        o.cloudStatus().set(clouds);
        o.biomeBlendRadius().set(blend);
        o.preferredGraphicsBackend().set(backend);
        LiquidClient.SETTINGS.particleBudget = budget;
        LiquidClient.SETTINGS.weatherParticles = weather;
        LiquidClient.SETTINGS.save();
        o.save();
    }
    public String encode() {
        return distance + "," + entities + "," + cap + "," + particles + "," + clouds + ","
            + blend + "," + backend + "," + budget + "," + weather;
    }
    public static VideoProfile decode(String value) {
        String[] v = value.split(",", -1);
        if (v.length != 9) throw new IllegalArgumentException("Invalid profile");
        int distance = Integer.parseInt(v[0]), cap = Integer.parseInt(v[2]), blend = Integer.parseInt(v[5]);
        double entities = Double.parseDouble(v[1]);
        int budget = Integer.parseInt(v[7]);
        if (distance < 2 || distance > 32 || !Double.isFinite(entities) || entities < 0.5 || entities > 5
            || cap < 10 || cap > 260 || blend < 0 || blend > 7 || budget < 0 || budget > 1000
            || !(v[8].equals("true") || v[8].equals("false")))
            throw new IllegalArgumentException("Profile values out of range");
        return new VideoProfile(distance, entities, cap, ParticleStatus.valueOf(v[3]),
            CloudStatus.valueOf(v[4]), blend, PreferredGraphicsApi.valueOf(v[6]), budget,
            Boolean.parseBoolean(v[8]));
    }
    public static VideoProfile preset(String name) {
        var backend = Minecraft.getInstance().options.preferredGraphicsBackend().get();
        return switch (name) {
            case "FPS" -> new VideoProfile(8, 0.75, 260, ParticleStatus.MINIMAL, CloudStatus.OFF, 0, backend, 40, false);
            case "Quality" -> new VideoProfile(20, 1.0, 120, ParticleStatus.ALL, CloudStatus.FANCY, 5, backend, 250, true);
            default -> new VideoProfile(12, 1.0, 120, ParticleStatus.DECREASED, CloudStatus.FAST, 3, backend, 120, true);
        };
    }
}
