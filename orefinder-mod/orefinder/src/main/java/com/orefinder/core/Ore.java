package com.orefinder.core;

import java.util.Set;

/** Every ore the player can choose, with its glow colour (0xRRGGBB). */
public enum Ore {
    DIAMOND("Diamond", 0x2EE6FF, "diamond_ore", "deepslate_diamond_ore"),
    GOLD("Gold", 0xFFD21F, "gold_ore", "deepslate_gold_ore", "nether_gold_ore"),
    IRON("Iron", 0xFFAD85, "iron_ore", "deepslate_iron_ore"),
    COAL("Coal", 0x8C8C8C, "coal_ore", "deepslate_coal_ore"),
    EMERALD("Emerald", 0x1FFF5A, "emerald_ore", "deepslate_emerald_ore"),
    REDSTONE("Redstone", 0xFF1F1F, "redstone_ore", "deepslate_redstone_ore"),
    LAPIS("Lapis", 0x2F55FF, "lapis_ore", "deepslate_lapis_ore"),
    COPPER("Copper", 0xFF7A1F, "copper_ore", "deepslate_copper_ore"),
    QUARTZ("Nether Quartz", 0xFFF4E8, "nether_quartz_ore"),
    ANCIENT_DEBRIS("Ancient Debris", 0xC04CFF, "ancient_debris");

    private final String displayName;
    private final int rgb;
    private final Set<String> blockIds;

    Ore(String displayName, int rgb, String... names) {
        this.displayName = displayName;
        this.rgb = rgb;
        String[] ids = new String[names.length];
        for (int i = 0; i < names.length; i++) ids[i] = "minecraft:" + names[i];
        this.blockIds = Set.of(ids);
    }

    public String displayName() { return displayName; }
    public int rgb() { return rgb; }
    public Set<String> blockIds() { return blockIds; }
    public boolean matches(String blockId) { return blockIds.contains(blockId); }

    /** The glow colour with the given opacity (0-255), as 0xAARRGGBB. */
    public int argb(int alpha) { return (alpha << 24) | rgb; }
}
