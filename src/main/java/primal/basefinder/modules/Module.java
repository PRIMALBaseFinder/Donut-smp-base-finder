package primal.basefinder.modules;

import java.util.ArrayList;
import java.util.List;

public class Module {
    public static final List<Module> ALL = new ArrayList<>();
    public static final Module LOGO = add("Logo", Category.SETTINGS);
    public static final Module FPS = add("FPS", Category.SETTINGS);
    public static final Module COORDS = add("Coordinates", Category.WORLD);
    public static final Module BIOME = add("Biome", Category.WORLD);
    public static final Module DIMENSION = add("Dimension", Category.WORLD);
    public static final Module BLOCK = add("Block Information", Category.WORLD);

    public final String name;
    public final Category category;
    public boolean enabled = true;

    private Module(String name, Category category) { this.name = name; this.category = category; }

    private static Module add(String name, Category category) {
        Module m = new Module(name, category);
        ALL.add(m);
        return m;
    }
}
