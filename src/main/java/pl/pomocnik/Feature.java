package pl.pomocnik;

public enum Feature {
    NIGHT_VISION("Widzenie w ciemności", true),
    TARGET_INFO("Serca i ekwipunek celu", true),
    COORDS("Współrzędne i kierunek", false),
    FPS("Licznik FPS", false),
    CLOCK("Zegar świata", false),
    LIGHT("Poziom światła", false),
    ARMOR("Wytrzymałość mojej zbroi", false);

    public final String label;
    public final boolean ownWorldOnly;
    public boolean enabled;

    Feature(String label, boolean ownWorldOnly) {
        this.label = label;
        this.ownWorldOnly = ownWorldOnly;
    }

    public boolean allowed() { return !ownWorldOnly || Pomocnik.ownWorld(); }
    public boolean active() { return enabled && allowed(); }
}
