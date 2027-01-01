package primal.basefinder.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;
import primal.basefinder.modules.Module;
import primal.basefinder.modules.Modules;
import primal.basefinder.modules.Setting;

public final class Config {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path DIR = FabricLoader.getInstance().getConfigDir().resolve("primalbasefinder");
    public static final List<Marker> MARKERS = new ArrayList<>();

    public static void load() {
        try {
            Path file = DIR.resolve("modules.json");
            if (Files.exists(file)) apply(JsonParser.parseString(Files.readString(file)).getAsJsonObject());
        } catch (Exception e) {
            System.err.println("[PRIMAL] Bad module config, keeping defaults: " + e);
        }
        try {
            Path file = DIR.resolve("markers.json");
            if (!Files.exists(file)) return;
            Marker[] read = GSON.fromJson(Files.readString(file), Marker[].class);
            MARKERS.clear();
            if (read != null) for (Marker m : read) if (m != null) MARKERS.add(m);
        } catch (Exception e) {
            System.err.println("[PRIMAL] Bad marker file: " + e);
        }
    }

    private static void apply(JsonObject root) {
        for (Module m : Modules.ALL) {
            if (!root.has(m.name)) continue;
            JsonObject o = root.getAsJsonObject(m.name);
            if (o.has("enabled") && m.toggleable) m.enabled = o.get("enabled").getAsBoolean();
            if (o.has("key")) m.key = o.get("key").getAsInt();
            // Freecam never starts on by itself
            if (m == Modules.FREECAM) m.enabled = false;
            for (Setting s : m.settings.values()) {
                JsonElement v = o.get(s.name);
                if (v == null) continue;
                if (s.initial instanceof Boolean) s.value = v.getAsBoolean();
                else if (s.initial instanceof Integer) s.value = v.getAsInt();
                else if (s.initial instanceof Double) s.value = MathHelper.clamp(v.getAsDouble(), s.min, s.max);
                else s.value = v.getAsString();
            }
        }
    }

    public static void autosave() {
        if (Modules.CONFIG.flag("Autosave")) save();
    }

    public static void save() {
        JsonObject root = new JsonObject();
        for (Module m : Modules.ALL) {
            JsonObject o = new JsonObject();
            o.addProperty("enabled", m.enabled);
            o.addProperty("key", m.key);
            for (Setting s : m.settings.values()) o.add(s.name, GSON.toJsonTree(s.value));
            root.add(m.name, o);
        }
        write("modules.json", root);
    }

    public static void saveMarkers() { write("markers.json", MARKERS); }

    private static void write(String name, Object data) {
        try {
            Files.createDirectories(DIR);
            Files.writeString(DIR.resolve(name), GSON.toJson(data));
        } catch (IOException e) {
            System.err.println("[PRIMAL] Could not save " + name + ": " + e);
        }
    }

    public static void reset() {
        for (Module m : Modules.ALL) {
            m.key = 0;
            for (Setting s : m.settings.values()) s.value = s.initial;
        }
    }

    /** Identifies the current save or server so markers do not leak between them. */
    public static String worldId() {
        MinecraftClient c = MinecraftClient.getInstance();
        if (c.getServer() != null) return "sp:" + c.getServer().getSaveProperties().getLevelName();
        return c.getCurrentServerEntry() != null ? "mp:" + c.getCurrentServerEntry().address : "unknown";
    }

    public static List<Marker> visibleMarkers() {
        MinecraftClient c = MinecraftClient.getInstance();
        if (c.world == null) return List.of();
        String id = worldId(), dim = c.world.getRegistryKey().getValue().toString();
        return MARKERS.stream().filter(m -> id.equals(m.world) && dim.equals(m.dimension)).toList();
    }
}
