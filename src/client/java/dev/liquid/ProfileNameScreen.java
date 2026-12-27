package dev.liquid;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class ProfileNameScreen extends Screen {
    private final LiquidScreen parent;
    private EditBox name;
    private String error = "";
    private String pendingReplace;
    public ProfileNameScreen(LiquidScreen parent) {
        super(Component.literal("Save Liquid profile"));
        this.parent = parent;
    }
    @Override protected void init() {
        String previous = name == null ? "" : name.getValue();
        int x = width / 2 - 100, y = height / 2 - 25;
        name = addRenderableWidget(new EditBox(font, x, y, 200, 20, Component.literal("Profile name")));
        name.setMaxLength(24);
        name.setValue(previous);
        setInitialFocus(name);
        pendingReplace = null;
        var save = addRenderableWidget(Button.builder(Component.literal("Save"), b -> {
            String value = name.getValue().trim();
            String resolved = LiquidClient.PROFILES.resolveName(value);
            if (LiquidClient.PROFILES.isCustom(resolved) && !resolved.equals(pendingReplace)) {
                pendingReplace = resolved;
                b.setMessage(Component.literal("Replace"));
                error = "Profile exists. Click Replace to confirm.";
                return;
            }
            if (LiquidClient.PROFILES.saveCurrent(value)) {
                parent.profileSaved(value);
                minecraft.gui.setScreen(parent);
            } else error = "Invalid name, profile limit reached, or save failed";
        }).bounds(x, y + 26, 98, 20).build());
        name.setResponder(value -> {
            pendingReplace = null;
            error = "";
            save.setMessage(Component.literal("Save"));
        });
        addRenderableWidget(Button.builder(Component.literal("Cancel"), b -> onClose())
            .bounds(x + 102, y + 26, 98, 20).build());
    }
    @Override public void extractRenderState(GuiGraphicsExtractor g) {
        super.extractRenderState(g);
        g.centeredText(font, "Save current settings", width / 2, height / 2 - 43, 0xFFFFFFFF);
        g.centeredText(font, error, width / 2, height / 2 + 30, 0xFFFF8888);
    }
    @Override public void onClose() { minecraft.gui.setScreen(parent); }
    @Override public boolean isPauseScreen() { return false; }
}
