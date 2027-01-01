package primal.basefinder.modules;

import java.util.ArrayList;
import java.util.List;
import static primal.basefinder.modules.Category.*;

public final class Modules {
    public static final List<Module> ALL = new ArrayList<>();
    private static final int PURPLE = 0xFFB070FF, GOLD = 0xFFFFB000, GREEN = 0xFF40E070,
            CYAN = 0xFF40D0FF, RED = 0xFFFF5050, WHITE = 0xFFFFFFFF;

    public static final Module STORAGE = add("Storage ESP", BASE_FINDER, "Outline loaded storage blocks")
            .bool("Chests", true).bool("Trapped chests", true).bool("Ender chests", true).bool("Barrels", true)
            .color("Chest colour", GOLD).color("Trapped colour", RED).color("Ender colour", PURPLE)
            .color("Barrel colour", GREEN).num("Range", 64, 16, 256, 16).bool("Labels", false);
    public static final Module CHEST = add("Chest ESP", BASE_FINDER, "Normal, double and trapped chests only");
    public static final Module ENDER = add("Ender Chest ESP", BASE_FINDER, "Ender chests only");
    public static final Module FINDER = add("Block Finder", BASE_FINDER, "Find blocks in loaded chunks")
            .text("Blocks", "spawner,beacon").color("Colour", CYAN).num("Radius", 64, 16, 128, 16)
            .bool("Coordinates", true);
    public static final Module STRUCTURES = add("Structure Finder", BASE_FINDER, "Locate (singleplayer only)")
            .panel().bool("Village", true).bool("Mineshaft", false).bool("Shipwreck", false)
            .bool("Ruined portal", false).bool("Ocean ruin", false);
    public static final Module MARKERS = add("Base Markers", BASE_FINDER, "Your saved locations").on()
            .bool("In-world labels", true);
    public static final Module SEARCH = add("Search Settings", BASE_FINDER, "Shared highlight settings").panel()
            .num("Line width", 2, 1, 8, 1).num("Visual distance", 128, 32, 256, 16);

    public static final Module FULLBRIGHT = add("Fullbright", VISUALS, "Brighten dark areas")
            .num("Brightness", 12, 1, 16, 1);
    public static final Module ENTITIES = add("Entity ESP", VISUALS, "Outline visible entities")
            .bool("Players", true).bool("Mobs", true).bool("Other", false).color("Player colour", RED)
            .color("Mob colour", GREEN).color("Other colour", WHITE).num("Range", 64, 16, 192, 16);
    public static final Module BLOCKS = add("Block ESP", VISUALS, "Highlight selected blocks")
            .text("Blocks", "diamond_ore,deepslate_diamond_ore").color("Colour", CYAN)
            .num("Radius", 32, 16, 96, 16);
    public static final Module OUTLINE = add("Custom Outlines", VISUALS, "Outline the targeted block")
            .color("Colour", PURPLE).num("Thickness", 3, 1, 8, 1);
    public static final Module VISUAL = add("Visual Settings", VISUALS, "Shared visual options").panel()
            .bool("Through walls", true);

    public static final Module FREECAM = add("Freecam", MOVEMENT, "Free camera for authorised testing")
            .num("Camera speed", 10, 2, 40, 2).num("Sensitivity", 1, 0.2, 3, 0.2)
            .num("Sprint boost", 2, 1, 5, 0.5);

    public static final Module ZOOM = add("Zoom", VISUALS, "Narrow the view. Set a keybind")
            .num("Zoom FOV", 30, 30, 60, 5);
    public static final Module SPRINT = add("Auto Sprint", MOVEMENT, "Sprint while walking forward");
    public static final Module FLY = add("Fly", MOVEMENT, "Double-tap jump to fly (singleplayer)");
    public static final Module SPEED = add("Speed", MOVEMENT, "Move faster (singleplayer)").num("Level", 2, 1, 5, 1);
    public static final Module JUMP = add("High Jump", MOVEMENT, "Jump higher (singleplayer)").num("Level", 2, 1, 5, 1);
    public static final Module HASTE = add("Fast Mine", WORLD, "Mine faster (singleplayer)").num("Level", 2, 1, 5, 1);
    public static final Module BREATHING = add("Water Breathing", WORLD, "Never drown (singleplayer)");
    public static final Module RESISTANCE = add("Damage Resist", WORLD, "Take less damage (singleplayer)")
            .num("Level", 2, 1, 4, 1);
    public static final List<Module> SINGLEPLAYER = List.of(FLY, SPEED, JUMP, HASTE, BREATHING, RESISTANCE);

    public static final Module COORDS = hud("Coordinates", WORLD, 34);
    public static final Module BIOME = hud("Biome Information", WORLD, 46);
    public static final Module DIMENSION = hud("Dimension Information", WORLD, 58);
    public static final Module BLOCK_INFO = hud("Block Information", WORLD, 70);
    public static final Module WORLD_INFO = hud("World Information", WORLD, 94);

    public static final Module GUI = add("GUI Settings", SETTINGS, "Menu appearance").panel()
            .num("Opacity", 0.9, 0.3, 1, 0.1).color("Accent colour", PURPLE)
            .color("Background colour", 0xFF141418).bool("Animations", true);
    public static final Module LOGO = hud("HUD Logo", SETTINGS, 4);
    public static final Module FPS = hud("HUD FPS", SETTINGS, 18);
    public static final Module ENABLED = hud("HUD Module List", SETTINGS, 118);
    public static final Module HUD = add("HUD Style", SETTINGS, "Text colour, size and shadow").panel()
            .color("Text colour", WHITE).num("Text scale", 1, 0.5, 2, 0.25).bool("Text shadow", true).bool("Background", true);
    public static final Module KEYBINDS = add("Keybinds", SETTINGS, "Menu key").panel();
    public static final Module CONFIG = add("Configuration", SETTINGS, "Save, load, reset").panel()
            .bool("Autosave", true);
    public static final Module PERFORMANCE = add("Performance Settings", SETTINGS, "Limit scanning").panel()
            .num("Scan interval (ticks)", 20, 5, 100, 5).num("Max boxes", 500, 100, 2000, 100);

    private static Module add(String name, Category c, String description) {
        Module m = new Module(name, c, description);
        ALL.add(m);
        return m;
    }

    private static Module hud(String name, Category c, int y) {
        return add(name, c, "HUD element").on().num("X", 4, 0, 4000, 1).num("Y", y, 0, 4000, 1);
    }
}
