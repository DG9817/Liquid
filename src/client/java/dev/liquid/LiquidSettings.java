package dev.liquid;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;

public final class LiquidSettings {
    public int particleBudget = 120;
    public boolean weatherParticles = true;
    private Path path() { return FabricLoader.getInstance().getConfigDir().resolve("liquid.properties"); }
    public void load() {
        Properties p = new Properties();
        try {
            if (Files.exists(path())) try (var in = Files.newInputStream(path())) { p.load(in); }
            particleBudget = Math.max(0, Math.min(1000, Integer.parseInt(p.getProperty("particleBudget", "120"))));
            weatherParticles = Boolean.parseBoolean(p.getProperty("weatherParticles", "true"));
        } catch (IOException | NumberFormatException e) {
            System.err.println("[Liquid] Could not load settings: " + e);
        }
    }
    public void save() {
        Properties p = new Properties();
        p.setProperty("particleBudget", Integer.toString(particleBudget));
        p.setProperty("weatherParticles", Boolean.toString(weatherParticles));
        try {
            Files.createDirectories(path().getParent());
            try (var out = Files.newOutputStream(path())) { p.store(out, "Liquid settings"); }
        } catch (IOException e) { System.err.println("[Liquid] Could not save settings: " + e); }
    }
}
