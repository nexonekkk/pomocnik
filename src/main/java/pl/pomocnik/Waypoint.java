package pl.pomocnik;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.Properties;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

/** Jeden znacznik na świat lub serwer, zapisany w config/pomocnik.properties. */
public final class Waypoint {
    public static final Item[] ICONS = {Items.RED_BED, Items.CHEST, Items.DIAMOND, Items.CAMPFIRE,
            Items.IRON_PICKAXE, Items.WHEAT, Items.OBSIDIAN, Items.SKELETON_SKULL};
    public int x, y, z, icon;
    public String name, dimension;
    private static Properties data;

    private static Path file() {
        return Minecraft.getInstance().gameDirectory.toPath().resolve("config").resolve("pomocnik.properties");
    }

    private static Properties data() {
        if (data == null) {
            data = new Properties();
            try (Reader r = Files.newBufferedReader(file(), StandardCharsets.UTF_8)) {
                data.load(r);
            } catch (IOException ignored) { }
        }
        return data;
    }

    private static String world() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.getSingleplayerServer() != null) {
            return "swiat:" + mc.getSingleplayerServer().getWorldData().getLevelName();
        }
        return mc.getCurrentServer() != null ? "serwer:" + mc.getCurrentServer().ip : "inne";
    }

    public static Waypoint get() {
        String v = data().getProperty(world());
        if (v == null) return null;
        String[] p = v.split(";", 6);
        Waypoint w = new Waypoint();
        w.x = Integer.parseInt(p[0]);
        w.y = Integer.parseInt(p[1]);
        w.z = Integer.parseInt(p[2]);
        w.icon = Integer.parseInt(p[3]);
        w.dimension = p[4];
        w.name = p[5];
        return w;
    }

    public static void save(String name, int icon) {
        Minecraft mc = Minecraft.getInstance();
        var p = mc.player.blockPosition();
        data().setProperty(world(), p.getX() + ";" + p.getY() + ";" + p.getZ() + ";" + icon
                + ";" + mc.level.dimension() + ";" + name);
        write();
    }

    public static void remove() {
        data().remove(world());
        write();
    }

    private static void write() {
        try (Writer w = Files.newBufferedWriter(file(), StandardCharsets.UTF_8)) {
            data().store(w, "Pomocnik");
        } catch (IOException ignored) { }
    }
}
