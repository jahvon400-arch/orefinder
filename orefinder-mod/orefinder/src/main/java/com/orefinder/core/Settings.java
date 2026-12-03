package com.orefinder.core;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** The saved choices: which single ore, and how many chunks around the player. */
public final class Settings {
    public Ore ore = Ore.DIAMOND;
    /** 0 = only the chunk you stand in, 1 = 3x3 chunks. */
    public int radius = 0;

    /** A missing or damaged file simply gives the defaults. */
    public static Settings load(Path file) {
        Settings s = new Settings();
        if (!Files.exists(file)) return s;
        Properties p = new Properties();
        try (Reader in = Files.newBufferedReader(file)) {
            p.load(in);
        } catch (IOException | IllegalArgumentException e) {
            return s;
        }
        try {
            s.ore = Ore.valueOf(p.getProperty("ore", s.ore.name()));
        } catch (IllegalArgumentException ignored) {
            // unknown ore name: keep the default
        }
        s.radius = "1".equals(p.getProperty("radius")) ? 1 : 0;
        return s;
    }

    public void save(Path file) throws IOException {
        Properties p = new Properties();
        p.setProperty("ore", ore.name());
        p.setProperty("radius", Integer.toString(radius));
        try (Writer out = Files.newBufferedWriter(file)) {
            p.store(out, "Ore Finder");
        }
    }
}
