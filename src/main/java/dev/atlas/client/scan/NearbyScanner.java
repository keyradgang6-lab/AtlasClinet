package dev.atlas.client.scan;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.block.Blocks;

public final class NearbyScanner {
    private String query = "diamond_ore";
    private final List<String> results = new ArrayList<>();
    private int cursor;
    private int cooldown;

    public void setQuery(String query) {
        this.query = query == null ? "" : query.trim().toLowerCase();
        results.clear(); cursor = 0;
    }
    public String query() { return query; }
    public List<String> results() { return List.copyOf(results); }

    // Bounded incremental scan: only reads blocks in the player's already-loaded nearby world.
    public void tick(MinecraftClient client) {
        if (client.player == null || client.world == null || query.isBlank()) return;
        if (++cooldown < 5) return;
        cooldown = 0;
        BlockPos origin = client.player.getBlockPos();
        int radius = 12;
        int volume = (radius * 2 + 1) * (radius * 2 + 1) * 9;
        for (int n = 0; n < 96; n++) {
            int i = cursor++ % volume;
            int x = (i % 25) - radius;
            int z = ((i / 25) % 25) - radius;
            int y = ((i / 625) % 9) - 4;
            BlockPos p = origin.add(x, y, z);
            if (!client.world.isChunkLoaded(p)) continue;
            Identifier id = Registries.BLOCK.getId(client.world.getBlockState(p).getBlock());
            String full = id.toString();
            if (full.contains(query) && results.size() < 8) {
                String line = full + " @ " + p.getX() + " " + p.getY() + " " + p.getZ();
                if (!results.contains(line)) results.add(line);
            }
        }
    }
    public void renderHud(DrawContext ctx) {
        MinecraftClient c = MinecraftClient.getInstance();
        if (c.player == null || results.isEmpty()) return;
        int x = c.getWindow().getScaledWidth() - 250;
        int y = 12;
        ctx.fill(x - 6, y - 5, x + 244, y + 14 + results.size() * 12, 0xAA101722);
        ctx.drawTextWithShadow(c.textRenderer, "ATLAS SCAN: " + query, x, y, 0xFF7777);
        y += 14;
        for (String result : results) {
            ctx.drawTextWithShadow(c.textRenderer, result, x, y, 0xFFFFFF);
            y += 12;
        }
    }
}
