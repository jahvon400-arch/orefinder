package com.orefinder.client;

import com.orefinder.core.Ore;
import com.orefinder.core.Settings;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** The menu: pick exactly one ore, the search area, and on/off. */
public final class OreMenuScreen extends Screen {
    private static final int W = 150, H = 20, GAP = 4;
    private final Screen parent;

    public OreMenuScreen(Screen parent) {
        super(Component.literal("Ore Finder"));
        this.parent = parent;
    }

    private int left() { return width / 2 - W - GAP / 2; }
    private int top() { return Math.max(24, height / 2 - 96); }
    private int cellX(int i) { return left() + (i % 2) * (W + GAP); }
    private int cellY(int i) { return top() + (i / 2) * (H + GAP); }

    @Override
    protected void init() {
        Settings settings = OreFinderClient.settings();
        Ore[] ores = Ore.values();
        for (int i = 0; i < ores.length; i++) {
            Ore ore = ores[i];
            String label = ore == settings.ore ? "> " + ore.displayName() + " <" : ore.displayName();
            addRenderableWidget(Button.builder(Component.literal(label), button -> {
                OreFinderClient.choose(ore, settings.radius);
                rebuildWidgets();
            }).bounds(cellX(i), cellY(i), W, H).build());
        }

        int y = cellY(ores.length) + 6;
        String area = settings.radius == 0 ? "Area: this chunk" : "Area: 3x3 chunks";
        addRenderableWidget(Button.builder(Component.literal(area), button -> {
            OreFinderClient.choose(settings.ore, settings.radius == 0 ? 1 : 0);
            rebuildWidgets();
        }).bounds(cellX(0), y, W, H).build());

        String power = OreFinderClient.isEnabled() ? "Finder: ON" : "Finder: OFF";
        Button powerButton = addRenderableWidget(Button.builder(Component.literal(power), button -> {
            OreFinderClient.setEnabled(!OreFinderClient.isEnabled());
            rebuildWidgets();
        }).bounds(cellX(1), y, W, H).build());
        // Can't switch on from the title screen: there is no world to search.
        powerButton.active = minecraft.level != null;

        addRenderableWidget(Button.builder(Component.literal("Done"), button -> onClose())
                .bounds(width / 2 - W / 2, y + H + GAP, W, H).build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        graphics.centeredText(font, title, width / 2, top() - 14, 0xFFFFFFFF);
        // A colour square on each button shows what that ore will glow like.
        Ore[] ores = Ore.values();
        for (int i = 0; i < ores.length; i++) {
            int x = cellX(i) + 6, y = cellY(i) + 5;
            graphics.fill(x, y, x + 10, y + 10, ores[i].argb(255));
        }
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(parent);
    }
}
