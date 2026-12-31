package pl.pomocnik;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

public enum Feature {
    NIGHT_VISION("Noktowizor", Items.GOLDEN_CARROT),
    BRIGHT("Jasność 100%", Items.GLOWSTONE),
    COORDS("Współrzędne", Items.FILLED_MAP),
    FPS("Licznik FPS", Items.REDSTONE),
    PING("Ping", Items.ENDER_PEARL),
    CLOCK("Czas w grze", Items.CLOCK),
    DAY("Numer dnia", Items.SUNFLOWER),
    REAL_TIME("Prawdziwy czas", Items.PAPER),
    SESSION("Czas sesji", Items.SAND),
    LIGHT("Poziom światła", Items.TORCH),
    SPEED("Prędkość", Items.FEATHER),
    ARMOR("Moja zbroja", Items.IRON_CHESTPLATE),
    HAND("Trwałość w ręce", Items.DIAMOND_PICKAXE),
    ARROWS("Liczba strzał", Items.ARROW),
    KEYS("Klawisze WASD", Items.LEVER),
    BIOME("Biom", Items.OAK_SAPLING),
    DIMENSION("Wymiar", Items.OBSIDIAN),
    NETHER_XYZ("XYZ Nether", Items.NETHERRACK),
    XP("Poziom XP", Items.EXPERIENCE_BOTTLE),
    FOOD("Głód", Items.COOKED_BEEF),
    SLOTS("Wolne sloty", Items.CHEST),
    TOTEMS("Totemy", Items.TOTEM_OF_UNDYING),
    PLAYERS("Gracze online", Items.PLAYER_HEAD),
    EFFECTS("Efekty", Items.POTION),
    DISTANCE("Dystans", Items.COMPASS);

    public final String label;
    public final Item icon;
    public boolean enabled;

    Feature(String label, Item icon) {
        this.label = label;
        this.icon = icon;
    }

    // noktowizor daje przewagę, więc tylko we własnym świecie
    public boolean allowed() { return this != NIGHT_VISION || Pomocnik.ownWorld(); }
    public boolean active() { return enabled && allowed(); }
}
