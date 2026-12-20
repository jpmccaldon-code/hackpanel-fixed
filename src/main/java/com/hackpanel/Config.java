package com.hackpanel;

import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class Config {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("hackpanel.properties");

    private Config() {}

    public static void load() {
        try {
            if (!Files.exists(FILE)) return;
            Properties p = new Properties();
            try (var in = Files.newInputStream(FILE)) { p.load(in); }
            String a = p.getProperty("accent");
            if (a != null) {
                try { Theme.current = Theme.Accent.valueOf(a); } catch (Exception ignored) {}
            }
            for (Module m : Modules.ALL) {
                for (Setting s : m.settings) {
                    String v = p.getProperty(m.name + "." + s.name);
                    if (v == null) continue;
                    try {
                        if (s instanceof Setting.Bool b) b.value = Boolean.parseBoolean(v);
                        else if (s instanceof Setting.Num n) n.set(Double.parseDouble(v));
                    } catch (Exception ignored) {}
                }
            }
        } catch (Exception ignored) {}
    }

    public static void save() {
        try {
            Properties p = new Properties();
            p.setProperty("accent", Theme.current.name());
            for (Module m : Modules.ALL) {
                for (Setting s : m.settings) {
                    if (s instanceof Setting.Bool b) p.setProperty(m.name + "." + s.name, String.valueOf(b.value));
                    else if (s instanceof Setting.Num n) p.setProperty(m.name + "." + s.name, String.valueOf(n.value));
                }
            }
            try (var out = Files.newOutputStream(FILE)) { p.store(out, "Hack Panel settings"); }
        } catch (Exception ignored) {}
    }
}
