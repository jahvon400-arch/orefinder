import com.orefinder.core.*;
import java.nio.file.*;
import java.util.*;

public class CoreTest {
    static int checks = 0;
    static void check(boolean ok, String what) {
        checks++;
        if (!ok) throw new AssertionError("FAILED: " + what);
    }

    /** Fake chunk shaped like the Overworld: 24 sections from Y -64 to 319. */
    static class Fake implements ChunkScanner.ChunkView {
        final Map<String, String> blocks = new HashMap<>();
        final Ore ore;
        int blocksRead = 0;
        Fake(Ore ore) { this.ore = ore; }
        void put(int x, int y, int z, String id) {
            blocks.put(Math.floorDiv(y + 64, 16) + ":" + x + ":" + Math.floorMod(y + 64, 16) + ":" + z, "minecraft:" + id);
        }
        public int sectionCount() { return 24; }
        public int sectionMinY(int s) { return -64 + s * 16; }
        public boolean mightContain(int s) {
            return blocks.entrySet().stream().anyMatch(e -> e.getKey().startsWith(s + ":") && ore.matches(e.getValue()));
        }
        public boolean isTarget(int s, int x, int y, int z) {
            blocksRead++;
            return ore.matches(blocks.getOrDefault(s + ":" + x + ":" + y + ":" + z, "minecraft:stone"));
        }
    }

    public static void main(String[] args) throws Exception {
        for (Ore ore : Ore.values()) {
            Fake chunk = new Fake(ore);
            int y = -64;
            for (String id : ore.blockIds()) chunk.put(3, y++, 5, id.substring(10));
            List<ChunkScanner.Pos> out = new ArrayList<>();
            ChunkScanner.scan(chunk, 0, 0, out);
            check(out.size() == ore.blockIds().size(), ore + " finds all its variants");
            for (Ore other : Ore.values())
                if (other != ore) check(Collections.disjoint(ore.blockIds(), other.blockIds()), ore + " overlaps " + other);
            check((ore.argb(255) >>> 24) == 255 && (ore.argb(80) & 0xFFFFFF) == ore.rgb(), ore + " colour");
        }

        Fake chunk = new Fake(Ore.DIAMOND);
        chunk.put(0, -64, 0, "deepslate_diamond_ore");
        chunk.put(15, 319, 15, "diamond_ore");
        chunk.put(7, -1, 7, "diamond_ore");
        chunk.put(8, 12, 8, "gold_ore");
        chunk.put(9, 12, 9, "diamond_block");
        List<ChunkScanner.Pos> out = new ArrayList<>();
        ChunkScanner.scan(chunk, -2, 3, out);
        check(out.size() == 3, "only the chosen ore is found");
        check(out.contains(new ChunkScanner.Pos(-32, -64, 48)), "negative chunk, world bottom");
        check(out.contains(new ChunkScanner.Pos(-17, 319, 63)), "world top, far corner");
        check(out.contains(new ChunkScanner.Pos(-25, -1, 55)), "just below Y 0");
        check(chunk.blocksRead == 3 * 4096, "sections without the ore are skipped");

        List<ChunkScanner.Pos> many = new ArrayList<>();
        for (int i = 3000; i > 0; i--) many.add(new ChunkScanner.Pos(i, 0, 0));
        List<ChunkScanner.Pos> near = ChunkScanner.nearest(many, 0, 0, 0, 1500);
        check(near.size() == 1500 && near.get(0).x() == 1 && near.get(1499).x() == 1500, "keeps the closest");
        check(ChunkScanner.nearest(out, 0, 0, 0, 1500).size() == 3, "small lists untouched");

        Path dir = Files.createTempDirectory("orefinder");
        Path file = dir.resolve("o.properties");
        check(Settings.load(file).ore == Ore.DIAMOND, "default when no file");
        Settings s = new Settings();
        s.ore = Ore.EMERALD;
        s.radius = 1;
        s.save(file);
        check(Settings.load(file).ore == Ore.EMERALD && Settings.load(file).radius == 1, "choice is remembered");
        Files.writeString(file, "ore=BANANA\nradius=999\n");
        check(Settings.load(file).ore == Ore.DIAMOND && Settings.load(file).radius == 0, "bad file gives defaults");
        Files.writeString(file, "ore=\\uZZZZ");
        check(Settings.load(file).ore == Ore.DIAMOND, "corrupt file does not crash");

        System.out.println("ALL " + checks + " CHECKS PASSED");
    }
}
