package com.orefinder.core;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Finds matching blocks in a chunk. Has no Minecraft code, so it can be tested on its own. */
public final class ChunkScanner {
    private ChunkScanner() {}

    public record Pos(int x, int y, int z) {
        long distanceSquared(int px, int py, int pz) {
            long dx = x - px, dy = y - py, dz = z - pz;
            return dx * dx + dy * dy + dz * dz;
        }
    }

    /** A chunk is a stack of 16x16x16 sections. */
    public interface ChunkView {
        int sectionCount();
        /** World Y of the lowest block in this section (can be negative). */
        int sectionMinY(int section);
        /** False lets the scanner skip all 4096 blocks of a section. */
        boolean mightContain(int section);
        /** x, y, z are 0-15 inside the section. */
        boolean isTarget(int section, int x, int y, int z);
    }

    public static void scan(ChunkView chunk, int chunkX, int chunkZ, List<Pos> out) {
        for (int s = 0; s < chunk.sectionCount(); s++) {
            if (!chunk.mightContain(s)) continue;
            int minY = chunk.sectionMinY(s);
            for (int y = 0; y < 16; y++) {
                for (int z = 0; z < 16; z++) {
                    for (int x = 0; x < 16; x++) {
                        if (chunk.isTarget(s, x, y, z)) {
                            out.add(new Pos(chunkX * 16 + x, minY + y, chunkZ * 16 + z));
                        }
                    }
                }
            }
        }
    }

    /** Keeps at most {@code max} positions, the closest ones, so huge coal veins cannot cause lag. */
    public static List<Pos> nearest(List<Pos> found, int px, int py, int pz, int max) {
        if (found.size() <= max) return List.copyOf(found);
        List<Pos> sorted = new ArrayList<>(found);
        sorted.sort(Comparator.comparingLong(p -> p.distanceSquared(px, py, pz)));
        return List.copyOf(sorted.subList(0, max));
    }
}
