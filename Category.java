package primal.basefinder.modules;

public enum Category {
    BASE_FINDER("Base Finder", "compass"), VISUALS("Visuals", "eye"), MOVEMENT("Movement", "boots"),
    WORLD("World", "grass"), SETTINGS("Settings", "repeater");

    public final String title;
    public final String icon;
    Category(String title, String icon) { this.title = title; this.icon = icon; }
}
