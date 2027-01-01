package primal.basefinder.config;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;
import primal.basefinder.modules.Module;

public final class Config {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("primalbasefinder.properties");

    public static void load() {
        if (!Files.exists(FILE)) return;
        Properties p = new Properties();
        try (Reader in = Files.newBufferedReader(FILE)) {
            p.load(in);
            for (Module m : Module.ALL) m.enabled = Boolean.parseBoolean(p.getProperty(m.name, "true"));
        } catch (IOException | IllegalArgumentException e) {
            System.err.println("[PRIMAL] Bad config, using defaults: " + e);
        }
    }

    public static void save() {
        Properties p = new Properties();
        for (Module m : Module.ALL) p.setProperty(m.name, Boolean.toString(m.enabled));
        try (Writer out = Files.newBufferedWriter(FILE)) {
            p.store(out, "PRIMAL BASEFINDER");
        } catch (IOException e) {
            System.err.println("[PRIMAL] Could not save config: " + e);
        }
    }
}
