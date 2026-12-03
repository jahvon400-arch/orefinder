package com.orefinder.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.orefinder.core.Ore;
import com.orefinder.core.Settings;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.io.IOException;
import java.nio.file.Path;

public final class OreFinderClient implements ClientModInitializer {
    private static final Path CONFIG = FabricLoader.getInstance().getConfigDir().resolve("orefinder.properties");
    private static final OreHighlighter HIGHLIGHTER = new OreHighlighter();
    private static Settings settings = new Settings();
    private static boolean enabled = false;

    @Override
    public void onInitializeClient() {
        settings = Settings.load(CONFIG);

        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("orefinder", "main"));
        KeyMapping toggleKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.orefinder.toggle", InputConstants.Type.KEYBOARD, InputConstants.KEY_Y, category));
        KeyMapping menuKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.orefinder.menu", InputConstants.Type.KEYBOARD, InputConstants.KEY_U, category));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleKey.consumeClick()) {
                setEnabled(!enabled);
                announce(client);
            }
            while (menuKey.consumeClick()) {
                client.gui.setScreen(new OreMenuScreen(client.gui.screen()));
            }
            if (client.level == null || client.player == null) {
                // Leaving a world always switches the finder off.
                enabled = false;
                HIGHLIGHTER.clear();
                return;
            }
            if (enabled) HIGHLIGHTER.tick(client, settings);
        });
    }

    private static void announce(Minecraft client) {
        if (client.player == null) return;
        String text = enabled ? "Ore Finder ON: " + settings.ore.displayName() : "Ore Finder OFF";
        client.player.sendOverlayMessage(Component.literal(text));
    }

    static Settings settings() { return settings; }
    static boolean isEnabled() { return enabled; }

    static void setEnabled(boolean value) {
        enabled = value;
        HIGHLIGHTER.clear();
    }

    static void choose(Ore ore, int radius) {
        settings.ore = ore;
        settings.radius = radius;
        HIGHLIGHTER.clear();
        try {
            settings.save(CONFIG);
        } catch (IOException e) {
            System.err.println("[Ore Finder] Could not save settings: " + e.getMessage());
        }
    }
}
