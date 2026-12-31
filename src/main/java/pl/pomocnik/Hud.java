package pl.pomocnik;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;

public final class Hud {
    private static net.minecraft.core.BlockPos start;
    private static final long START = System.currentTimeMillis();
    private static final EquipmentSlot[] ARMOR = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

    public static void render(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        var player = mc.player;
        if (player == null || mc.level == null) return;
        int y = 6;
        var pos = player.blockPosition();
        if (Feature.COORDS.active()) {
            y = line(g, "XYZ: " + pos.getX() + " " + pos.getY() + " " + pos.getZ()
                    + " [" + player.getDirection().getName() + "]", y);
        }
        if (Feature.FPS.active()) y = line(g, "FPS: " + mc.getFps(), y);
        if (Feature.PING.active() && mc.getConnection() != null) {
            var info = mc.getConnection().getPlayerInfo(player.getUUID());
            if (info != null) y = line(g, "Ping: " + info.getLatency() + " ms", y);
        }
        long time = mc.level.getDayTime();
        if (Feature.CLOCK.active()) {
            long t = (time + 6000) % 24000;
            y = line(g, String.format("W grze: %02d:%02d", t / 1000, (t % 1000) * 60 / 1000), y);
        }
        if (Feature.DAY.active()) y = line(g, "Dzień: " + (time / 24000 + 1), y);
        if (Feature.REAL_TIME.active()) {
            y = line(g, "Godzina: " + LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")), y);
        }
        if (Feature.SESSION.active()) {
            y = line(g, "Grasz: " + (System.currentTimeMillis() - START) / 60000 + " min", y);
        }
        if (Feature.LIGHT.active()) {
            y = line(g, "Światło: " + mc.level.getBrightness(LightLayer.BLOCK, pos), y);
        }
        if (Feature.SPEED.active()) {
            double dx = player.getX() - player.xo;
            double dz = player.getZ() - player.zo;
            y = line(g, String.format("Prędkość: %.1f bl./s", Math.sqrt(dx * dx + dz * dz) * 20), y);
        }
        if (Feature.BIOME.active()) {
            y = line(g, "Biom: " + mc.level.getBiome(pos).getRegisteredName().replace("minecraft:", ""), y);
        }
        if (Feature.DIMENSION.active()) {
            String dim = mc.level.dimension() == Level.NETHER ? "Nether"
                    : mc.level.dimension() == Level.END ? "End" : "Zwykły świat";
            y = line(g, "Wymiar: " + dim, y);
        }
        if (Feature.NETHER_XYZ.active()) {
            boolean nether = mc.level.dimension() == Level.NETHER;
            int x = nether ? pos.getX() * 8 : Math.floorDiv(pos.getX(), 8);
            int z = nether ? pos.getZ() * 8 : Math.floorDiv(pos.getZ(), 8);
            y = line(g, (nether ? "W zwykłym świecie: " : "W Netherze: ") + x + " " + z, y);
        }
        if (Feature.XP.active()) y = line(g, "Poziom XP: " + player.experienceLevel, y);
        if (Feature.FOOD.active()) y = line(g, "Głód: " + player.getFoodData().getFoodLevel() + "/20", y);
        if (Feature.SLOTS.active()) {
            int free = 0;
            for (int i = 0; i < 36; i++) if (player.getInventory().getItem(i).isEmpty()) free++;
            y = line(g, "Wolne sloty: " + free, y);
        }
        if (Feature.TOTEMS.active()) {
            y = line(g, "Totemy: " + player.getInventory().countItem(Items.TOTEM_OF_UNDYING), y);
        }
        if (Feature.PLAYERS.active() && mc.getConnection() != null) {
            y = line(g, "Gracze online: " + mc.getConnection().getOnlinePlayers().size(), y);
        }
        if (Feature.EFFECTS.active()) {
            for (var e : player.getActiveEffects()) {
                String time2 = e.isInfiniteDuration() ? "∞" : e.getDuration() / 20 + " s";
                y = line(g, e.getEffect().value().getDisplayName().getString() + ": " + time2, y);
            }
        }
        if (!Feature.DISTANCE.enabled) start = null;
        else {
            if (start == null) start = pos;
            y = line(g, String.format("Od punktu: %.0f bl.", Math.sqrt(pos.distSqr(start))), y);
        }
        if (Feature.ARMOR.active()) {
            for (EquipmentSlot slot : ARMOR) y = item(g, player.getItemBySlot(slot), y);
        }
        if (Feature.HAND.active()) y = item(g, player.getMainHandItem(), y);
        if (Feature.ARROWS.active()) {
            g.renderItem(new ItemStack(Items.ARROW), 6, y);
            line(g, "x " + player.getInventory().countItem(Items.ARROW), 26, y + 4);
        }
        if (Feature.KEYS.active()) {
            int x = g.guiWidth() - 66;
            key(g, mc.options.keyUp, "W", x + 20, 6);
            key(g, mc.options.keyLeft, "A", x, 26);
            key(g, mc.options.keyDown, "S", x + 20, 26);
            key(g, mc.options.keyRight, "D", x + 40, 26);
        }
    }

    private static void key(GuiGraphics g, KeyMapping key, String name, int x, int y) {
        g.fill(x, y, x + 18, y + 18, key.isDown() ? 0xCC55FF55 : 0x88000000);
        g.drawCenteredString(Minecraft.getInstance().font, name, x + 9, y + 5, 0xFFFFFFFF);
    }

    private static int item(GuiGraphics g, ItemStack s, int y) {
        if (s.isEmpty() || !s.isDamageableItem()) return y;
        g.renderItem(s, 6, y);
        line(g, (s.getMaxDamage() - s.getDamageValue()) + "/" + s.getMaxDamage(), 26, y + 4);
        return y + 18;
    }

    private static int line(GuiGraphics g, String text, int y) {
        line(g, text, 6, y);
        return y + 11;
    }

    private static void line(GuiGraphics g, String text, int x, int y) {
        g.drawString(Minecraft.getInstance().font, text, x, y, 0xFFFFFFFF);
    }
}
