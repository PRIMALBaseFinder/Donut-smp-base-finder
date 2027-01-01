package primal.basefinder.modules;

public enum Category {
    BASE_FINDER("Base Finder"), VISUALS("Visuals"), MOVEMENT("Movement"), WORLD("World"), SETTINGS("Settings");

    public final String title;
    Category(String title) { this.title = title; }
}
