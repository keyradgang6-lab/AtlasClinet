
package dev.atlas.client;

import dev.atlas.client.gui.AtlasScreen;
import dev.atlas.client.module.ModuleManager;
import dev.atlas.client.scan.NearbyScanner;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;

import org.lwjgl.glfw.GLFW;

public final class AtlasClient implements ClientModInitializer {

    public static ModuleManager MODULES;
    public static NearbyScanner SCANNER;

    private static KeyBinding clickGuiKey;
    private static KeyBinding assistantKey;

    @Override
    public void onInitializeClient() {

        MODULES = new ModuleManager();
        SCANNER = new NearbyScanner();

        clickGuiKey = KeyBindingHelper.registerKeyBinding(
            new KeyBinding(
                "key.atlasutility.clickgui",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "category.atlasutility"
            )
        );

        assistantKey = KeyBindingHelper.registerKeyBinding(
            new KeyBinding(
                "key.atlasutility.assistant",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_MINUS,
                "category.atlasutility"
            )
        );

        ClientTickEvents.END_CLIENT_TICK.register(client -> {

            while (clickGuiKey.wasPressed()) {
                client.setScreen(new AtlasScreen(false));
            }

            while (assistantKey.wasPressed()) {
                client.setScreen(new AtlasScreen(true));
            }

            MODULES.tick(client);
            SCANNER.tick(client);
        });

        HudRenderCallback.EVENT.register((drawContext, tickDelta) -> {

            MinecraftClient client = MinecraftClient.getInstance();

            if (client.player == null) {
                return;
            }

            MODULES.renderHud(drawContext);
            SCANNER.renderHud(drawContext);
        });
    }
}
