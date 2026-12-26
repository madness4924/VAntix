package dev.vantix;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;

final class Config {
    private static Path path() {
        return FabricLoader.getInstance().getConfigDir().resolve("vantix.properties");
    }

    static void load() {
        if (!Files.exists(path())) return;
        Properties p = new Properties();
        try (Reader in = Files.newBufferedReader(path())) {
            p.load(in);
        } catch (IOException | IllegalArgumentException e) {
            VantixClient.LOG.warn("Config not loaded", e);
            return;
        }
        for (Module m : Module.values()) {
            m.enabled = Boolean.parseBoolean(p.getProperty(m.name(), Boolean.toString(m.enabled)));
            for (Module.Setting s : m.settings) {
                String raw = p.getProperty(m.name() + "." + s.name);
                if (raw == null) continue;
                try {
                    s.set(Double.parseDouble(raw));
                } catch (NumberFormatException e) {
                    VantixClient.LOG.warn("Bad config value for {}", s.name);
                }
            }
        }
    }

    static void save() {
        Properties p = new Properties();
        for (Module m : Module.values()) {
            p.setProperty(m.name(), Boolean.toString(m.enabled));
            for (Module.Setting s : m.settings) p.setProperty(m.name() + "." + s.name, Double.toString(s.get()));
        }
        try (Writer out = Files.newBufferedWriter(path())) {
            p.store(out, "VAntix");
        } catch (IOException e) {
            VantixClient.LOG.warn("Config not saved", e);
        }
    }
}
