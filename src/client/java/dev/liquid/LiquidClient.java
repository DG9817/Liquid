package dev.liquid;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

public final class LiquidClient implements ClientModInitializer {
    public static final LiquidSettings SETTINGS = new LiquidSettings();
    public static final FpsTracker FPS = new FpsTracker();
    public static final ProfileStore PROFILES = new ProfileStore();
    public static KeyMapping openKey;

    @Override public void onInitializeClient() {
        SETTINGS.load();
        PROFILES.load();
    }

    public static void onTick(Minecraft client) {
        if (client.level == null) FPS.clear();
        else FPS.sample(client.getFps());
        if (openKey != null) {
            while (openKey.consumeClick()) {
                if (client.gui.screen() == null) client.gui.setScreen(new LiquidScreen(null));
            }
        }
    }
}
