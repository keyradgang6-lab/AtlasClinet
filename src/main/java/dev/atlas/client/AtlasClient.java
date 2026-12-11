
package dev.atlas.client.gui;

import dev.atlas.client.AtlasClient;
import dev.atlas.client.module.AtlasModule;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

import java.util.List;

public final class AtlasScreen extends Screen {

    private final boolean assistantMode;

    private String category = "All";
    private String search = "";

    private TextFieldWidget searchField;

    private int page = 0;

    private static final int PAGE_SIZE = 8;

    public AtlasScreen(boolean assistantMode) {
        super(Text.literal(
            assistantMode ? "Atlas Smart Scanner" : "Atlas Utility Client"
        ));

        this.assistantMode = assistantMode;
    }

    @Override
    protected void init() {

        int left = width / 2 - 190;

        // Search field
        searchField = new TextFieldWidget(
            textRenderer,
            left + 12,
            48,
            250,
            20,
            Text.literal("Search")
        );

        searchField.setPlaceholder(
            Text.literal("Search modules or blocks...")
        );

        searchField.setChangedListener(value -> {
            search = value;
            page = 0;
        });

        addDrawableChild(searchField);

        // Category buttons
        String[] categories = {
            "All",
            "Movement",
            "Render",
            "World",
            "Player",
            "Misc"
        };

        int x = left + 12;

        for (String cat : categories) {

            final String selected = cat;

            addDrawableChild(
                ButtonWidget.builder(
                    Text.literal(cat),
                    button -> {
                        category = selected;
                        page = 0;
                    }
                )
                .dimensions(x, 76, 58, 20)
                .build()
            );

            x += 60;
        }

        // Close button
        addDrawableChild(
            ButtonWidget.builder(
                Text.literal("Close"),
                button -> close()
            )
            .dimensions(width / 2 + 125, 18, 65, 20)
            .build()
        );

        // Scanner button
        if (assistantMode) {

            addDrawableChild(
                ButtonWidget.builder(
                    Text.literal("Scan query"),
                    button -> {

                        String query = search.isBlank()
                            ? "diamond_ore"
                            : search;

                        AtlasClient.SCANNER.setQuery(query);

                        if (client != null && client.player != null) {
                            client.player.sendMessage(
                                Text.literal("Scanner query: " + query),
                                false
                            );
                        }
                    }
                )
                .dimensions(left + 270, 48, 90, 20)
                .build()
            );

        } else {

            // Previous page
            addDrawableChild(
                ButtonWidget.builder(
                    Text.literal("Previous"),
                    button -> changePage(-1)
                )
                .dimensions(left + 12, height - 42, 90, 22)
                .build()
            );

            // Next page
            addDrawableChild(
                ButtonWidget.builder(
                    Text.literal("Next"),
                    button -> changePage(1)
                )
                .dimensions(left + 288, height - 42, 90, 22)
                .build()
            );
        }
    }

    // Page navigation
    private void changePage(int direction) {

        List<AtlasModule> modules =
            AtlasClient.MODULES.filtered(category, search);

        int maxPage = Math.max(
            0,
            (modules.size() - 1) / PAGE_SIZE
        );

        page = Math.max(
            0,
            Math.min(maxPage, page + direction)
        );
    }

    // Main rendering
    @Override
    public void render(
        DrawContext ctx,
        int mouseX,
        int mouseY,
        float delta
    ) {

        renderBackground(ctx);

        int left = width / 2 - 190;

        // Main background
        ctx.fill(
            left,
            12,
            left + 390,
            height - 12,
            0xEE111722
        );

        // Header
        ctx.drawTextWithShadow(
            textRenderer,
            assistantMode
                ? "ATLAS | SMART SCANNER"
                : "ATLAS | MODULES",
            left + 12,
            18,
            0xFF8FC7FF
        );

        ctx.drawTextWithShadow(
            textRenderer,
            assistantMode
                ? "Nearby loaded-world scanner"
                : "Modular Minecraft utility client",
            left + 12,
            34,
            0xFFB8C4D4
        );

        super.render(ctx, mouseX, mouseY, delta);

        if (assistantMode) {
            renderScanner(ctx, left);
        } else {
            renderModules(ctx, left);
        }
    }

    // Module list
    private void renderModules(
        DrawContext ctx,
        int left
    ) {

        List<AtlasModule> modules =
            AtlasClient.MODULES.filtered(category, search);

        int start = page * PAGE_SIZE;

        int end = Math.min(
            modules.size(),
            start + PAGE_SIZE
        );

        int y = 106;

        for (int i = start; i < end; i++) {

            AtlasModule module = modules.get(i);

            int background = module.enabled()
                ? 0xFF315F9C
                : 0xFF34445A;

            // Module background
            ctx.fill(
                left + 12,
                y - 3,
                left + 378,
                y + 22,
                background
            );

            // Name
            ctx.drawTextWithShadow(
                textRenderer,
                module.name(),
                left + 22,
                y + 3,
                0xFFFFFFFF
            );

            // Description
            String description = module.description();

            if (description.length() > 25) {
                description =
                    description.substring(0, 25) + "...";
            }

            ctx.drawTextWithShadow(
                textRenderer,
                description,
                left + 145,
                y + 3,
                0xFFD7E1EE
            );

            // Status
            ctx.drawTextWithShadow(
                textRenderer,
                module.enabled() ? "ON" : "OFF",
                left + 342,
                y + 3,
                module.enabled()
                    ? 0xFF70FF9A
                    : 0xFFFF7777
            );

            y += 27;
        }

        if (modules.isEmpty()) {

            ctx.drawTextWithShadow(
                textRenderer,
                "No modules found.",
                left + 22,
                120,
                0xFFFFFFFF
            );
        }

        int maxPage = Math.max(
            0,
            (modules.size() - 1) / PAGE_SIZE
        );

        ctx.drawTextWithShadow(
            textRenderer,
            "Page " + (page + 1) + " / " + (maxPage + 1),
            width / 2 - 25,
            height - 35,
            0xFFB8C4D4
        );
    }

    // Scanner screen
    private void renderScanner(
        DrawContext ctx,
        int left
    ) {

        int y = 110;

        ctx.drawTextWithShadow(
            textRenderer,
            "ATLAS WORLD SCANNER",
            left + 12,
            y,
            0xFFFF7777
        );

        y += 25;

        ctx.drawTextWithShadow(
            textRenderer,
            "Search blocks in nearby loaded chunks.",
            left + 12,
            y,
            0xFFFFFFFF
        );

        y += 22;

        ctx.drawTextWithShadow(
            textRenderer,
            "Examples:",
            left + 12,
            y,
            0xFF8FC7FF
        );

        y += 17;

        ctx.drawTextWithShadow(
            textRenderer,
            "diamond_ore | ancient_debris | chest | spawner",
            left + 12,
            y,
            0xFFD7E1EE
        );

        y += 30;

        ctx.drawTextWithShadow(
            textRenderer,
            "LATEST RESULTS",
            left + 12,
            y,
            0xFFFF7777
        );

        y += 20;

        List<String> results =
            AtlasClient.SCANNER.results();

        if (results.isEmpty()) {

            ctx.drawTextWithShadow(
                textRenderer,
                "No matches found yet.",
                left + 12,
                y,
                0xFFB8C4D4
            );

        } else {

            for (String result : results) {

                if (y > height - 35) {
                    break;
                }

                ctx.drawTextWithShadow(
                    textRenderer,
                    result,
                    left + 12,
                    y,
                    0xFFFFFFFF
                );

                y += 16;
            }
        }
    }

    // Module click handling
    @Override
    public boolean mouseClicked(
        double mouseX,
        double mouseY,
        int button
    ) {

        if (!assistantMode && button == 0) {

            int left = width / 2 - 190;

            List<AtlasModule> modules =
                AtlasClient.MODULES.filtered(category, search);

            int start = page * PAGE_SIZE;

            int end = Math.min(
                modules.size(),
                start + PAGE_SIZE
            );

            int y = 103;

            for (int i = start; i < end; i++) {

                if (
                    mouseX >= left + 12 &&
                    mouseX <= left + 378 &&
                    mouseY >= y &&
                    mouseY <= y + 25
                ) {

                    modules.get(i).toggle(client);

                    return true;
                }

                y += 27;
            }
        }

        return super.mouseClicked(
            mouseX,
            mouseY,
            button
        );
    }

    // Keep game running behind GUI
    @Override
    public boolean shouldPause() {
        return false;
    }
}
