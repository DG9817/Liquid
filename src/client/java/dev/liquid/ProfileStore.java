package dev.liquid;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.StandardCopyOption;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;

public final class ProfileStore {
    public static final List<String> PRESETS = List.of("FPS", "Balanced", "Quality");
    private final LinkedHashMap<String, VideoProfile> custom = new LinkedHashMap<>();
    private Path path() { return FabricLoader.getInstance().getConfigDir().resolve("liquid-profiles.properties"); }
    public void load() {
        custom.clear();
        Properties p = new Properties();
        try {
            if (Files.exists(path())) try (var in = Files.newInputStream(path())) { p.load(in); }
            for (String key : p.stringPropertyNames()) {
                if (!validName(key) || custom.size() >= 20) continue;
                try { custom.put(key, VideoProfile.decode(p.getProperty(key))); }
                catch (RuntimeException e) { System.err.println("[Liquid] Skipped invalid profile " + key); }
            }
        } catch (IOException | IllegalArgumentException e) { System.err.println("[Liquid] Could not load profiles: " + e); }
    }
    public boolean validName(String name) {
        return name != null && name.matches("[A-Za-z0-9 _-]{1,24}") && !name.isBlank()
            && PRESETS.stream().noneMatch(p -> p.equalsIgnoreCase(name));
    }
    public List<String> names() {
        var names = new java.util.ArrayList<>(PRESETS);
        names.addAll(savedNames());
        return names;
    }
    public List<String> savedNames() {
        return custom.keySet().stream()
            .sorted(Comparator.comparing((String s) -> s, String.CASE_INSENSITIVE_ORDER)
                .thenComparing(Comparator.naturalOrder())).toList();
    }
    public String resolveName(String name) {
        if (custom.containsKey(name)) return name;
        return savedNames().stream().filter(s -> s.equalsIgnoreCase(name)).findFirst().orElse(name);
    }
    public boolean isCustom(String name) { return custom.containsKey(name); }
    public boolean saveCurrent(String name) {
        if (name == null) return false;
        name = resolveName(name.trim());
        if (!validName(name) || (!custom.containsKey(name) && custom.size() >= 20)) return false;
        var previous = custom.put(name, VideoProfile.capture());
        if (write()) return true;
        if (previous == null) custom.remove(name); else custom.put(name, previous);
        return false;
    }
    public void apply(String name) {
        if (PRESETS.contains(name)) VideoProfile.preset(name).apply();
        else if (custom.containsKey(name)) custom.get(name).apply();
    }
    public boolean delete(String name) {
        var previous = custom.remove(name);
        if (previous == null) return false;
        if (write()) return true;
        custom.put(name, previous);
        return false;
    }
    private boolean write() {
        Properties p = new Properties();
        custom.forEach((name, profile) -> p.setProperty(name, profile.encode()));
        try {
            Files.createDirectories(path().getParent());
            Path temp = path().resolveSibling("liquid-profiles.tmp");
            try (var out = Files.newOutputStream(temp)) { p.store(out, "Liquid video profiles"); }
            try {
                Files.move(temp, path(), StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temp, path(), StandardCopyOption.REPLACE_EXISTING);
            }
            return true;
        } catch (IOException e) { System.err.println("[Liquid] Could not save profiles: " + e); return false; }
    }
}
