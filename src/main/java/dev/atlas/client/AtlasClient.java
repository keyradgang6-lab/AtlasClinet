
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
    private int scroll;

    public AtlasScreen(boolean assistantMode) {
        super(Text.literal(
            assistantMode ? "Atlas Smart Scanner" : "Atlas Utility"
        ));

        this.assistantMode = assistantMode;
    }

    @Override
    protected void init() {

        int left = width / 2 - 190;

        searchField = new TextFieldWidget(
            textRenderer,
            left + 12,
            48,
            250,
            20,
            Text.literal("Search")
        );

        searchField.setPlaceholder(
            Text.literal("Search modules or block IDs...")
        );

        searchField.setChangedListener(value -> search = value);

        addDrawableChild(searchField);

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
                        scroll = 0;
                    }
                ).dimensions(x, 76, 60, 20).build()
            );

            x += 62;
        }

        addDrawableChild(
            ButtonWidget.builder(
                Text.literal("Close"),
                button -> close()
            ).dimensions(width / 2 + 125, 18, 65, 20).build()
        );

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
                ).dimensions(left + 270, 48, 90, 20).build()
            );
        }
    }

    @Override
    public void render(
        DrawContext ctx,
        int mouseX,
        int mouseY,
        float delta
    ) {

        renderBackground(ctx);

        int left = width / 2 - 190;

        ctx.fill(
            left,
            12,
            left + 390,
            height - 12,
            0xEE111722
        );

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
                ? "Search blocks in nearby loaded chunks"
                : "Right Shift: Modules | Minus: Scanner",
            left + 12,
            34,
            0xFFB8C4D4
        );

        super.render(ctx, mouseX, mouseY, delta);

        if (!assistantMode) {

            List<AtlasModule> modules =
                AtlasClient.MODULES.filtered(category, search);

            int y = 106;

            for (
                int i = scroll;
                i < Math.min(modules.size(), scroll + 12);
                i++
            ) {

                AtlasModule module = modules.get(i);

                int color = module.enabled()
                    ? 0xFF4D91E8
                    : 0xFF34445A;

                ctx.fill(
                    left + 12,
                    y - 3,
                    left + 378,
                    y + 24,
                    color
                );

                ctx.drawTextWithShadow(
                    textRenderer,
                    module.name(),
                    left + 22,
                    y + 1,
                    0xFFFFFFFF
                );

                ctx.drawTextWithShadow(
                    textRenderer,
                    module.description(),
                    left + 150,
                    y + 1,
                    0xFFD7E1EE
                );

                ctx.drawTextWithShadow(
                    textRenderer,
                    module.enabled() ? "ON" : "OFF",
                    left + 342,
                    y + 1,
                    0xFFFFFFFF
                );

                y += 30;
            }

            ctx.drawTextWithShadow(
                textRenderer,
                "Click a row to toggle | Mouse wheel to scroll",
                left + 12,
                height - 28,
                0xFF9AA9BB
            );

        } else {

            int y = 110;

            ctx.drawTextWithShadow(
                textRenderer,
                "Search nearby loaded blocks.",
                left + 12,
                y,
                0xFFFFFFFF
            );

            y += 22;

            ctx.drawTextWithShadow(
                textRenderer,
                "Examples: diamond_ore, ancient_debris, chest, spawner",
                left + 12,
                y,
                0xFFB8C4D4
            );

            y += 28;

            ctx.drawTextWithShadow(
                textRenderer,
                "Latest matches:",
                left + 12,
                y,
                0xFFFF7777
            );

            y += 18;

            for (String result : AtlasClient.SCANNER.results()) {

                ctx.drawTextWithShadow(
                    textRenderer,
                    result,
                    left + 12,
                    y,
                    0xFFFFFFFF
                );

                y += 14;
            }

            if (AtlasClient.SCANNER.results().isEmpty()) {

                ctx.drawTextWithShadow(
                    textRenderer,
                    "No matches yet. Set a query and scan.",
                    left + 12,
                    y,
                    0xFFB8C4D4
                );
            }
        }
    }

    @Override
    public boolean mouseClicked(
        double mouseX,
        double mouseY,
        int button
    ) {

        if (!assistantMode && button == 0) {

            int left = width / 2 - 190;
            int y = 103;

            List<AtlasModule> modules =
                AtlasClient.MODULES.filtered(category, search);

            for (
                int i = scroll;
                i < Math.min(modules.size(), scroll + 12);
                i++
            ) {

                if (
                    mouseX >= left + 12 &&
                    mouseX <= left + 378 &&
                    mouseY >= y - 3 &&
                    mouseY <= y + 24
                ) {

                    modules.get(i).toggle(client);
                    return true;
                }

                y += 30;
            }
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    // Correct Minecraft 1.20.1 mouseScrolled signature
    @Override
    public boolean mouseScrolled(
        double mouseX,
        double mouseY,
        double amount
    ) {

        int maxScroll = Math.max(
            0,
            AtlasClient.MODULES.filtered(category, search).size() - 12
        );

        scroll = Math.max(
            0,
            Math.min(
                maxScroll,
                scroll + (amount < 0 ? 1 : -1)
            )
        );

        return true;
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
