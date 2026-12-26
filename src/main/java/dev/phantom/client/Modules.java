package dev.phantom.client;

import net.fabricmc.loader.api.FabricLoader;
import java.io.*;
import java.nio.file.*;
import java.util.*;

public final class Modules {
    private static final LinkedHashMap<String, Boolean> VALUES = new LinkedHashMap<>();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("phantom-client.properties");
    static {
        String[] names = {"Fullbright","ESP","Keystrokes","CPS Counter","Custom Crosshair","HUD","Zoom","Toggle Sprint","Hit Color","FPS Counter","Armor HUD","Coordinates","Target HUD","Silent Aim"};
        for (String name : names) VALUES.put(name, name.equals("HUD") || name.equals("FPS Counter"));
        load();
    }
    private Modules() {}
    public static boolean enabled(String name) { return VALUES.getOrDefault(name, false); }
    public static Set<String> names() { return Collections.unmodifiableSet(VALUES.keySet()); }
    public static boolean toggle(String name) {
        if (!VALUES.containsKey(name)) return false;
        VALUES.put(name, !VALUES.get(name)); save(); return VALUES.get(name);
    }
    private static void load() {
        if (!Files.exists(FILE)) return;
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(FILE)) {
            p.load(in);
            VALUES.replaceAll((k,v) -> Boolean.parseBoolean(p.getProperty(k, Boolean.toString(v))));
        } catch (IOException e) { System.err.println("[PHANTOM] Config load failed: " + e.getMessage()); }
    }
    private static void save() {
        Properties p = new Properties();
        VALUES.forEach((k,v) -> p.setProperty(k, Boolean.toString(v)));
        try {
            Files.createDirectories(FILE.getParent());
            try (OutputStream out = Files.newOutputStream(FILE)) { p.store(out, "PHANTOM CLIENT settings"); }
        } catch (IOException e) { System.err.println("[PHANTOM] Config save failed: " + e.getMessage()); }
    }
}
