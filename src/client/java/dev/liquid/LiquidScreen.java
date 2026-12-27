package dev.liquid;

import net.minecraft.client.CloudStatus;
import net.minecraft.client.PreferredGraphicsApi;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ParticleStatus;

public final class LiquidScreen extends Screen {
    private static final int PER_PAGE = 3;
    private final Screen parent;
    private int tab, page;
    private String preset = "FPS", selectedSave, notice = "";
    private boolean confirmingDelete;
    private int left, span, top;

    public LiquidScreen(Screen parent) {
        super(Component.literal("Liquid 2.0.2"));
        this.parent = parent;
    }
    private Button button(String text, int x, int y, int w, Runnable action) {
        return addRenderableWidget(Button.builder(Component.literal(text), b -> action.run())
            .bounds(x, y, w, 20).build());
    }
    private void refresh() { rebuildWidgets(); }
    private void changed(Runnable action) {
        action.run();
        minecraft.options.save();
        LiquidClient.SETTINGS.save();
        notice = "Settings saved";
        refresh();
    }
    private static <E extends Enum<E>> E next(E value, E[] values) {
        return values[(value.ordinal() + 1) % values.length];
    }
    @Override protected void init() {
        span = Math.min(360, width - 20);
        left = (width - span) / 2;
        top = Math.max(6, (height - 250) / 2);
        int quarter = (span - 12) / 4;
        String[] tabs = {"Profiles", "Saves", "Video", "Liquid"};
        for (int i = 0; i < tabs.length; i++) {
            final int index = i;
            button(tabs[i], left + i * (quarter + 4), top + 48, quarter, () -> {
                tab = index; notice = ""; confirmingDelete = false; refresh();
            }).active = tab != i;
        }
        if (tab == 0) profiles();
        if (tab == 1) saves();
        if (tab == 2) video();
        if (tab == 3) liquid();
        button("Done", left + span / 2 - 60, height - 24, 120, this::onClose);
    }
    private void profiles() {
        int y = top + 77;
        for (String name : ProfileStore.PRESETS) {
            button((name.equals(preset) ? "> " : "") + name, left, y, span,
                () -> { preset = name; notice = ""; refresh(); });
            y += 23;
        }
        int w = (span - 4) / 2;
        button("Apply preset", left, top + 147, w, () -> apply(preset));
        button("Save current", left + w + 4, top + 147, w, this::newSave);
        button("Saves (" + LiquidClient.PROFILES.savedNames().size() + ")", left, top + 171, span,
            () -> { tab = 1; notice = ""; refresh(); });
    }
    private void saves() {
        var names = LiquidClient.PROFILES.savedNames();
        int pages = Math.max(1, (names.size() + PER_PAGE - 1) / PER_PAGE);
        page = Math.max(0, Math.min(page, pages - 1));
        int start = page * PER_PAGE, end = Math.min(names.size(), start + PER_PAGE);
        if (start == end) selectedSave = null;
        else if (selectedSave == null || !names.subList(start, end).contains(selectedSave))
            selectedSave = names.get(start);
        int y = top + 77;
        for (int i = start; i < end; i++) {
            String name = names.get(i);
            button((name.equals(selectedSave) ? "> " : "") + name, left, y, span, () -> {
                selectedSave = name; confirmingDelete = false; notice = ""; refresh();
            });
            y += 23;
        }
        int w = (span - 8) / 3;
        button("< Previous", left, top + 147, w, () -> { page--; confirmingDelete = false; notice = ""; refresh(); })
            .active = page > 0;
        button((page + 1) + " / " + pages, left + w + 4, top + 147, w, () -> {}).active = false;
        button("Next >", left + (w + 4) * 2, top + 147, w, () -> { page++; confirmingDelete = false; notice = ""; refresh(); })
            .active = page + 1 < pages;
        if (confirmingDelete && selectedSave != null) {
            button("Confirm delete", left, top + 171, span / 2 - 2, () -> {
                boolean removed = LiquidClient.PROFILES.delete(selectedSave);
                if (removed) selectedSave = null;
                confirmingDelete = false;
                notice = removed ? "Profile deleted" : "Could not delete profile";
                refresh();
            });
            button("Cancel", left + span / 2 + 2, top + 171, span / 2 - 2,
                () -> { confirmingDelete = false; notice = ""; refresh(); });
        } else {
            button("Apply", left, top + 171, w, () -> apply(selectedSave)).active = selectedSave != null;
            button("Delete", left + w + 4, top + 171, w, () -> {
                confirmingDelete = true; notice = "Delete the selected profile?"; refresh();
            }).active = selectedSave != null;
            button("Save new", left + (w + 4) * 2, top + 171, w, this::newSave);
        }
    }
    private void newSave() { minecraft.gui.setScreen(new ProfileNameScreen(this)); }
    public void profileSaved(String name) {
        selectedSave = LiquidClient.PROFILES.resolveName(name.trim());
        int index = LiquidClient.PROFILES.savedNames().indexOf(selectedSave);
        page = Math.max(0, index / PER_PAGE);
        tab = 1; confirmingDelete = false; notice = "Profile saved";
        refresh();
    }
    private void apply(String name) {
        if (name == null) return;
        var previous = minecraft.options.preferredGraphicsBackend().get();
        LiquidClient.PROFILES.apply(name);
        notice = previous == minecraft.options.preferredGraphicsBackend().get()
            ? "Profile applied" : "Profile applied. Restart to switch graphics API";
        refresh();
    }
    private void video() {
        var o = minecraft.options;
        int w = (span - 4) / 2;
        int y = top + 77;
        button("Render distance: " + o.renderDistance().get(), left, y, w, () -> changed(() -> {
            int n = o.renderDistance().get(); o.renderDistance().set(n >= 32 ? 2 : Math.min(32, n + 2));
        }));
        button("Entities: " + Math.round(o.entityDistanceScaling().get() * 100) + "%", left + w + 4, y, w,
            () -> changed(() -> { double n = o.entityDistanceScaling().get();
                o.entityDistanceScaling().set(n >= 1.5 ? 0.5 : Math.min(1.5, n + 0.25)); }));
        button("FPS limit: " + o.framerateLimit().get(), left, y + 24, w, () -> changed(() -> {
            int n = o.framerateLimit().get(); o.framerateLimit().set(n >= 260 ? 30 : Math.min(260, n + 30));
        }));
        button("Particles: " + o.particles().get().name(), left + w + 4, y + 24, w,
            () -> changed(() -> o.particles().set(next(o.particles().get(), ParticleStatus.values()))));
        button("Clouds: " + o.cloudStatus().get().name(), left, y + 48, w,
            () -> changed(() -> o.cloudStatus().set(next(o.cloudStatus().get(), CloudStatus.values()))));
        button("Biome blend: " + o.biomeBlendRadius().get(), left + w + 4, y + 48, w,
            () -> changed(() -> o.biomeBlendRadius().set((o.biomeBlendRadius().get() + 1) % 8)));
        button("Graphics API: " + o.preferredGraphicsBackend().get().name(), left, y + 72, span,
            () -> { changed(() -> o.preferredGraphicsBackend().set(
                next(o.preferredGraphicsBackend().get(), PreferredGraphicsApi.values())));
                notice = "Restart Minecraft to switch graphics API"; });
    }
    private void liquid() {
        var s = LiquidClient.SETTINGS;
        int y = top + 77;
        button("Particle budget per tick: " + s.particleBudget, left, y, span,
            () -> changed(() -> s.particleBudget = s.particleBudget >= 1000 ? 0 : Math.min(1000, s.particleBudget + 40)));
        button("Weather particles: " + (s.weatherParticles ? "On" : "Off"), left, y + 24, span,
            () -> changed(() -> s.weatherParticles = !s.weatherParticles));
    }
    @Override public void extractRenderState(GuiGraphicsExtractor g) {
        super.extractRenderState(g);
        var fps = LiquidClient.FPS;
        g.centeredText(font, "Liquid 2.0.2", width / 2, top, 0xFF75CFFF);
        String stats = fps.count() == 0 ? "FPS tracker · Join a world to sample"
            : "FPS " + fps.current() + "  |  Avg " + fps.average() + "  |  Min " + fps.min() + "  |  Max " + fps.max();
        g.centeredText(font, stats, width / 2, top + 14, 0xFFFFFFFF);
        int graphY = top + 42, max = Math.max(60, fps.max());
        for (int i = 0; i < fps.count(); i++) {
            int x = left + i * span / 100, right = left + (i + 1) * span / 100;
            int h = Math.max(1, (int)((long)fps.oldest(i) * 12 / max));
            g.fill(x, graphY - h, Math.max(x + 1, right - 1), graphY, 0xFF43B9F1);
        }
        if (tab == 1 && LiquidClient.PROFILES.savedNames().isEmpty())
            g.centeredText(font, "No saved profiles yet", width / 2, top + 92, 0xFFCCCCCC);
        if (!notice.isEmpty())
            g.centeredText(font, notice, width / 2, Math.min(height - 37, top + 200), 0xFF9BDFFF);
    }
    @Override public void onClose() { minecraft.gui.setScreen(parent); }
    @Override public boolean isPauseScreen() { return false; }
}
