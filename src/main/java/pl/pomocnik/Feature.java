package pl.pomocnik;

import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

public enum Feature {
    NIGHT_VISION("Noktowizor", Items.GOLDEN_CARROT),
    BRIGHT("Jasność", Items.GLOWSTONE),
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
    WAYPOINT("Znacznik", Items.COMPASS),
    PACKS("Texturepacki", Items.PAINTING),
    ZOOM("Zoom (klawisz C)", Items.SPYGLASS),
    FREELOOK("Kamera 360 (F5)", Items.ENDER_EYE),
    C_GOLDEN_APPLE("Refile", Items.GOLDEN_APPLE, mc -> "" + mc.player.getInventory().countItem(Items.GOLDEN_APPLE)),
    C_ENCHANTED_GOLDEN_APPLE("Koxy", Items.ENCHANTED_GOLDEN_APPLE, mc -> "" + mc.player.getInventory().countItem(Items.ENCHANTED_GOLDEN_APPLE)),
    C_ENDER_PEARL("Perły", Items.ENDER_PEARL, mc -> "" + mc.player.getInventory().countItem(Items.ENDER_PEARL)),
    C_COBWEB("Pajęczyny", Items.COBWEB, mc -> "" + mc.player.getInventory().countItem(Items.COBWEB)),
    C_END_CRYSTAL("Kryształy", Items.END_CRYSTAL, mc -> "" + mc.player.getInventory().countItem(Items.END_CRYSTAL)),
    C_OBSIDIAN("Obsydian", Items.OBSIDIAN, mc -> "" + mc.player.getInventory().countItem(Items.OBSIDIAN)),
    C_FIREWORK_ROCKET("Rakiety", Items.FIREWORK_ROCKET, mc -> "" + mc.player.getInventory().countItem(Items.FIREWORK_ROCKET)),
    C_EXPERIENCE_BOTTLE("Butelki XP", Items.EXPERIENCE_BOTTLE, mc -> "" + mc.player.getInventory().countItem(Items.EXPERIENCE_BOTTLE)),
    C_COBBLESTONE("Bruk", Items.COBBLESTONE, mc -> "" + mc.player.getInventory().countItem(Items.COBBLESTONE)),
    C_IRON_INGOT("Żelazo", Items.IRON_INGOT, mc -> "" + mc.player.getInventory().countItem(Items.IRON_INGOT)),
    C_GOLD_INGOT("Złoto", Items.GOLD_INGOT, mc -> "" + mc.player.getInventory().countItem(Items.GOLD_INGOT)),
    C_DIAMOND("Diamenty", Items.DIAMOND, mc -> "" + mc.player.getInventory().countItem(Items.DIAMOND)),
    C_EMERALD("Szmaragdy", Items.EMERALD, mc -> "" + mc.player.getInventory().countItem(Items.EMERALD)),
    C_COAL("Węgiel", Items.COAL, mc -> "" + mc.player.getInventory().countItem(Items.COAL)),
    C_NETHERITE_INGOT("Netheryt", Items.NETHERITE_INGOT, mc -> "" + mc.player.getInventory().countItem(Items.NETHERITE_INGOT)),
    HEALTH("Moje życie", Items.APPLE, mc -> "" + ((int) Math.ceil(mc.player.getHealth()))),
    DEFENSE("Punkty zbroi", Items.SHIELD, mc -> "" + (mc.player.getArmorValue())),
    AIR("Powietrze", Items.PUFFERFISH, mc -> "" + (Math.max(0, mc.player.getAirSupply() / 20))),
    SATURATION("Pasek nasycenia", Items.BREAD),
    YAW("Obrót", Items.RECOVERY_COMPASS, mc -> "" + ((int) Mth.wrapDegrees(mc.player.getYRot()))),
    PITCH("Nachylenie", Items.SPECTRAL_ARROW, mc -> "" + ((int) mc.player.getXRot())),
    CHUNK("Chunk", Items.GRASS_BLOCK, mc -> "" + ((mc.player.blockPosition().getX() >> 4) + " " + (mc.player.blockPosition().getZ() >> 4))),
    MEMORY("Pamięć RAM", Items.COMPARATOR, mc -> "" + ((Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory()) / 1048576 + " MB"));

    public Function<Minecraft, String> value;
    public final String label;
    public final Item icon;
    public boolean enabled;

    Feature(String label, Item icon) {
        this.label = label;
        this.icon = icon;
    }

    Feature(String label, Item icon, Function<Minecraft, String> value) {
        this(label, icon);
        this.value = value;
    }

    private static java.nio.file.Path file() {
        return net.fabricmc.loader.api.FabricLoader.getInstance().getConfigDir().resolve("pomocnik-ustawienia.properties");
    }

    /** Jasność gry sprzed włączenia przycisku, zapamiętana także po restarcie. */
    public static Double savedGamma;

    public static void load() {
        var p = new java.util.Properties();
        try (var in = java.nio.file.Files.newInputStream(file())) {
            p.load(in);
        } catch (java.io.IOException e) {
            return;
        }
        for (Feature f : values()) f.enabled = Boolean.parseBoolean(p.getProperty(f.name()));
        String gamma = p.getProperty("gamma");
        if (gamma != null) savedGamma = Double.valueOf(gamma);
    }

    public static void save() {
        var p = new java.util.Properties();
        for (Feature f : values()) p.setProperty(f.name(), "" + f.enabled);
        if (savedGamma != null) p.setProperty("gamma", "" + savedGamma);
        try (var out = java.nio.file.Files.newOutputStream(file())) {
            p.store(out, "Pomocnik");
        } catch (java.io.IOException ignored) { }
    }

    // noktowizor daje przewagę, więc tylko we własnym świecie
    public boolean allowed() { return (this != NIGHT_VISION && this != FREELOOK) || Pomocnik.ownWorld(); }
    public boolean active() { return enabled && allowed(); }
}
