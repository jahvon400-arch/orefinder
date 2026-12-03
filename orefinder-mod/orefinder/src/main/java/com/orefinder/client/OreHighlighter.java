package com.orefinder.client;

import com.orefinder.core.ChunkScanner;
import com.orefinder.core.Ore;
import com.orefinder.core.Settings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.List;

/** Looks for the chosen ore and draws the see-through glow. */
final class OreHighlighter {
    private static final int RESCAN_TICKS = 10; // twice a second, so mined ores disappear quickly
    private static final int MAX_BOXES = 1500;

    private List<ChunkScanner.Pos> ores = List.of();
    private int ticksUntilScan = 0;
    private int lastChunkX, lastChunkZ;
    private ClientLevel lastLevel;
    private int age = 0;

    void clear() {
        ores = List.of();
        ticksUntilScan = 0;
        lastLevel = null;
    }

    void tick(Minecraft client, Settings settings) {
        ClientLevel level = client.level;
        int chunkX = SectionPos.blockToSectionCoord(client.player.getBlockX());
        int chunkZ = SectionPos.blockToSectionCoord(client.player.getBlockZ());

        if (--ticksUntilScan <= 0 || chunkX != lastChunkX || chunkZ != lastChunkZ || level != lastLevel) {
            ores = find(client, settings, chunkX, chunkZ);
            ticksUntilScan = RESCAN_TICKS;
            lastChunkX = chunkX;
            lastChunkZ = chunkZ;
            lastLevel = level;
        }
        draw(client, settings, chunkX, chunkZ);
    }

    private List<ChunkScanner.Pos> find(Minecraft client, Settings settings, int centerX, int centerZ) {
        ClientLevel level = client.level;
        Ore ore = settings.ore;
        List<ChunkScanner.Pos> found = new ArrayList<>();
        for (int cx = centerX - settings.radius; cx <= centerX + settings.radius; cx++) {
            for (int cz = centerZ - settings.radius; cz <= centerZ + settings.radius; cz++) {
                if (!level.hasChunk(cx, cz)) continue;
                ChunkScanner.scan(view(level.getChunk(cx, cz), ore), cx, cz, found);
            }
        }
        return ChunkScanner.nearest(found, client.player.getBlockX(), client.player.getBlockY(),
                client.player.getBlockZ(), MAX_BOXES);
    }

    private static boolean matches(BlockState state, Ore ore) {
        return ore.matches(BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString());
    }

    private static ChunkScanner.ChunkView view(LevelChunk chunk, Ore ore) {
        LevelChunkSection[] sections = chunk.getSections();
        return new ChunkScanner.ChunkView() {
            @Override public int sectionCount() { return sections.length; }

            @Override public int sectionMinY(int i) {
                return SectionPos.sectionToBlockCoord(chunk.getSectionYFromSectionIndex(i));
            }

            @Override public boolean mightContain(int i) {
                return !sections[i].hasOnlyAir() && sections[i].maybeHas(state -> matches(state, ore));
            }

            @Override public boolean isTarget(int i, int x, int y, int z) {
                return matches(sections[i].getBlockState(x, y, z), ore);
            }
        };
    }

    private void draw(Minecraft client, Settings settings, int chunkX, int chunkZ) {
        Ore ore = settings.ore;
        // A slow pulse (about 2 seconds) makes the boxes look like they glow.
        double wave = (Math.sin(++age * Math.PI / 20.0) + 1.0) / 2.0;
        int fillAlpha = 50 + (int) (60 * wave);
        GizmoStyle glow = GizmoStyle.strokeAndFill(ore.argb(255), 2.5F, ore.argb(fillAlpha));

        try (Gizmos.TemporaryCollection ignored = client.collectPerTickGizmos()) {
            for (ChunkScanner.Pos p : ores) {
                // "Always on top" is what lets you see the glow through stone.
                Gizmos.cuboid(new AABB(new BlockPos(p.x(), p.y(), p.z())).deflate(0.02), glow).setAlwaysOnTop();
            }
            // Faint outline of the searched area, one block-layer tall at your feet.
            int minX = (chunkX - settings.radius) * 16;
            int minZ = (chunkZ - settings.radius) * 16;
            int size = (settings.radius * 2 + 1) * 16;
            int y = client.player.getBlockY();
            Gizmos.cuboid(new AABB(minX, y, minZ, minX + size, y + 1, minZ + size),
                    GizmoStyle.stroke(ore.argb(90)));
        }
    }
}
