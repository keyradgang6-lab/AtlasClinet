package dev.atlas.client.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

public abstract class AtlasModule {
    private final String name;
    private final String category;
    private final String description;
    private boolean enabled;

    protected AtlasModule(String name, String category, String description) {
        this.name = name; this.category = category; this.description = description;
    }
    public String name() { return name; }
    public String category() { return category; }
    public String description() { return description; }
    public boolean enabled() { return enabled; }
    public void toggle(MinecraftClient client) { setEnabled(!enabled, client); }
    public void setEnabled(boolean value, MinecraftClient client) {
        if (enabled == value) return;
        enabled = value;
        if (client.player != null) client.player.sendMessage(
                Text.literal(name + (enabled ? " enabled" : " disabled")), true);
        if (enabled) onEnable(client); else onDisable(client);
    }
    public void tick(MinecraftClient client) {}
    public void onEnable(MinecraftClient client) {}
    public void onDisable(MinecraftClient client) {}
}
