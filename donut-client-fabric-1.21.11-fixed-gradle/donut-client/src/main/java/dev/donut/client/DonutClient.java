package dev.donut.client;

import dev.donut.client.gui.ClickGuiScreen;
import dev.donut.client.module.ModuleManager;
import dev.donut.client.render.BlockHighlighter;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

public final class DonutClient implements ClientModInitializer {
    public static final String MOD_ID = "donut_client";
    private static KeyMapping openGuiKey;

    @Override
    public void onInitializeClient() {
        ModuleManager.load();
        openGuiKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.donut_client.open_gui",
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                KeyMapping.Category.MISC
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openGuiKey.consumeClick()) {
                Minecraft.getInstance().setScreen(new ClickGuiScreen());
            }
        });

        ClientTickEvents.END_CLIENT_TICK.register(BlockHighlighter::collect);
    }
}
