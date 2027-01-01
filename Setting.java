package primal.basefinder.modules;

/** value is a Boolean, Double, Integer (ARGB colour) or String. */
public class Setting {
    public final String name;
    public final Object initial;
    public final double min, max, step;
    public Object value;

    Setting(String name, Object value, double min, double max, double step) {
        this.name = name;
        this.value = value;
        this.initial = value;
        this.min = min;
        this.max = max;
        this.step = step;
    }
}
