package primal.basefinder.modules;

import java.util.LinkedHashMap;
import java.util.Map;

public class Module {
    public final String name, description;
    public final Category category;
    public final Map<String, Setting> settings = new LinkedHashMap<>();
    public boolean toggleable = true;
    public boolean enabled;
    public int key;

    Module(String name, Category category, String description) {
        this.name = name;
        this.category = category;
        this.description = description;
    }

    Module on() { enabled = true; return this; }
    Module panel() { toggleable = false; return this; }
    Module bool(String n, boolean v) { settings.put(n, new Setting(n, v, 0, 0, 0)); return this; }
    Module num(String n, double v, double min, double max, double step) {
        settings.put(n, new Setting(n, v, min, max, step));
        return this;
    }
    Module color(String n, int v) { settings.put(n, new Setting(n, v, 0, 0, 0)); return this; }
    Module text(String n, String v) { settings.put(n, new Setting(n, v, 0, 0, 0)); return this; }

    public boolean flag(String n) { return (Boolean) settings.get(n).value; }
    public double value(String n) { return (Double) settings.get(n).value; }
    public int argb(String n) { return (Integer) settings.get(n).value; }
    public String string(String n) { return (String) settings.get(n).value; }

    public void toggle() {
        if (toggleable) enabled = !enabled;
    }
}
