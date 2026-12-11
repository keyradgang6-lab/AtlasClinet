package dev.atlas.client.module;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.MathHelper;

public final class ModuleManager {
    private final List<AtlasModule> modules = new ArrayList<>();
    private float savedGamma = -1f;

    public ModuleManager() {
        add(new AtlasModule("Coordinates", "Render", "Shows XYZ coordinates.") {});
        add(new AtlasModule("Fullbright", "Render", "Raises local gamma while enabled.") {
            @Override public void onEnable(MinecraftClient c) {
                savedGamma = c.options.getGamma().getValue().floatValue();
                c.options.getGamma().setValue(16.0);
            }
            @Override public void onDisable(MinecraftClient c) {
                if (savedGamma >= 0) c.options.getGamma().setValue((double) savedGamma);
            }
        });
        add(new AtlasModule("AutoSprint", "Movement", "Sprints while moving forward when possible.") {
            @Override public void tick(MinecraftClient c) {
                if (c.player != null && c.player.input.movementForward > 0.1f
                        && !c.player.isSneaking() && c.player.getHungerManager().getFoodLevel() > 6)
                    c.player.setSprinting(true);
            }
        });
        add(new AtlasModule("StatusHUD", "Render", "Displays enabled utility status.") {});
    }
    private void add(AtlasModule module) { modules.add(module); }
    public List<AtlasModule> all() { return Collections.unmodifiableList(modules); }
    public List<AtlasModule> filtered(String category, String query) {
        String q = query == null ? "" : query.toLowerCase();
        return modules.stream().filter(m -> (category.equals("All") || m.category().equals(category)))
                .filter(m -> m.name().toLowerCase().contains(q) || m.description().toLowerCase().contains(q))
                .toList();
    }
    public AtlasModule get(String name) { return modules.stream().filter(m -> m.name().equals(name)).findFirst().orElse(null); }
    public void tick(MinecraftClient client) { for (AtlasModule m : modules) if (m.enabled()) m.tick(client); }
    public void renderHud(DrawContext ctx) {
        MinecraftClient c = MinecraftClient.getInstance();
        if (c.player == null) return;
        int y = 8;
        AtlasModule coords = get("Coordinates");
        if (coords != null && coords.enabled()) {
            String s = String.format("XYZ %.1f / %.1f / %.1f", c.player.getX(), c.player.getY(), c.player.getZ());
            ctx.drawTextWithShadow(c.textRenderer, s, 8, y, 0xFFFFFF); y += 12;
        }
        AtlasModule status = get("StatusHUD");
        if (status != null && status.enabled()) {
            ctx.drawTextWithShadow(c.textRenderer, "ATLAS | " + modules.stream().filter(AtlasModule::enabled).count() + " modules active", 8, y, 0x75B9FF);
        }
    }
}
