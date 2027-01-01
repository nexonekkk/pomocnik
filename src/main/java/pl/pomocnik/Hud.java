package pl.pomocnik;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.Vec3;

public final class Hud {
    private static final long START = System.currentTimeMillis();
    private static final EquipmentSlot[] ARMOR = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

    private static int cx, cy;

    public static void render(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        var player = mc.player;
        if (player == null || mc.level == null) return;
        cx = 4;
        cy = 4;
        var pos = player.blockPosition();
        var dim = mc.level.dimension();
        var inv = player.getInventory();
        long time = mc.level.getDayTime();
        if (Feature.COORDS.active()) put(g, Items.FILLED_MAP, pos.getX() + " " + pos.getY() + " " + pos.getZ());
        if (Feature.FPS.active()) put(g, Items.REDSTONE, "" + mc.getFps());
        if (Feature.PING.active() && mc.getConnection() != null) {
            var info = mc.getConnection().getPlayerInfo(player.getUUID());
            if (info != null) put(g, Items.ENDER_PEARL, "" + info.getLatency());
        }
        if (Feature.CLOCK.active()) {
            long t = (time + 6000) % 24000;
            put(g, Items.CLOCK, String.format("%02d:%02d", t / 1000, (t % 1000) * 60 / 1000));
        }
        if (Feature.DAY.active()) put(g, Items.SUNFLOWER, "" + (time / 24000 + 1));
        if (Feature.REAL_TIME.active()) put(g, Items.PAPER, LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")));
        if (Feature.SESSION.active()) put(g, Items.SAND, (System.currentTimeMillis() - START) / 60000 + "m");
        if (Feature.LIGHT.active()) put(g, Items.TORCH, "" + mc.level.getBrightness(LightLayer.BLOCK, pos));
        if (Feature.SPEED.active()) {
            double dx = player.getX() - player.xo, dz = player.getZ() - player.zo;
            put(g, Items.FEATHER, String.format("%.1f", Math.sqrt(dx * dx + dz * dz) * 20));
        }
        if (Feature.BIOME.active()) {
            put(g, Items.OAK_SAPLING, mc.level.getBiome(pos).getRegisteredName().replace("minecraft:", ""));
        }
        if (Feature.DIMENSION.active()) {
            put(g, dim == Level.NETHER ? Items.NETHERRACK : dim == Level.END ? Items.END_STONE : Items.GRASS_BLOCK, "");
        }
        if (Feature.NETHER_XYZ.active()) {
            boolean nether = dim == Level.NETHER;
            int x = nether ? pos.getX() * 8 : Math.floorDiv(pos.getX(), 8);
            int z = nether ? pos.getZ() * 8 : Math.floorDiv(pos.getZ(), 8);
            put(g, Items.OBSIDIAN, x + " " + z);
        }
        if (Feature.XP.active()) put(g, Items.EXPERIENCE_BOTTLE, "" + player.experienceLevel);
        if (Feature.FOOD.active()) put(g, Items.COOKED_BEEF, "" + player.getFoodData().getFoodLevel());
        if (Feature.SLOTS.active()) {
            int free = 0;
            for (int i = 0; i < 36; i++) if (inv.getItem(i).isEmpty()) free++;
            put(g, Items.CHEST, "" + free);
        }
        if (Feature.PLAYERS.active() && mc.getConnection() != null) {
            put(g, Items.PLAYER_HEAD, "" + mc.getConnection().getOnlinePlayers().size());
        }
        if (Feature.EFFECTS.active()) {
            int ey = g.guiHeight() / 2 - player.getActiveEffects().size() * 9;
            for (var e : player.getActiveEffects()) {
                g.blitSprite(RenderPipelines.GUI_TEXTURED, Gui.getMobEffectSprite(e.getEffect()), 4, ey, 16, 16);
                int sec = e.getDuration() / 20;
                line(g, e.isInfiniteDuration() ? "∞" : String.format("%d:%02d", sec / 60, sec % 60), 23, ey + 4);
                ey += 18;
            }
        }
        if (Feature.SATURATION.active() && !player.isCreative() && !player.isSpectator()) saturation(g, player);
        for (Feature f : Feature.values()) {
            if (f.value != null && f.active()) put(g, f.icon, f.value.apply(mc));
        }
        if (Feature.HAND.active()) {
            ItemStack s = player.getMainHandItem();
            if (s.isDamageableItem()) put(g, s.getItem(), "" + (s.getMaxDamage() - s.getDamageValue()));
        }
        if (Feature.ARROWS.active()) put(g, Items.ARROW, "" + inv.countItem(Items.ARROW));

        int w = g.guiWidth(), bottom = g.guiHeight() - 19;
        if (Feature.ARMOR.active()) {
            for (int i = 0; i < ARMOR.length; i++) {
                ItemStack s = player.getItemBySlot(ARMOR[i]);
                if (s.isEmpty()) continue;
                g.renderItem(s, w / 2 + 95 + i * 16, bottom);
                g.renderItemDecorations(mc.font, s, w / 2 + 95 + i * 16, bottom);
            }
        }
        if (Feature.TOTEMS.active()) {
            ItemStack totem = new ItemStack(Items.TOTEM_OF_UNDYING);
            g.renderItem(totem, w / 2 - 140, bottom);
            g.renderItemDecorations(mc.font, totem, w / 2 - 140, bottom,
                    "" + inv.countItem(Items.TOTEM_OF_UNDYING));
        }
        if (Feature.KEYS.active()) {
            int x = w - 66;
            key(g, mc.options.keyUp, "W", x + 20, 6);
            key(g, mc.options.keyLeft, "A", x, 26);
            key(g, mc.options.keyDown, "S", x + 20, 26);
            key(g, mc.options.keyRight, "D", x + 40, 26);
        }
        waypoint(g, delta.getGameTimeDeltaPartialTick(true));
    }

    // złoty pasek nad głodem; wyżej, gdy widać bąbelki powietrza
    private static void saturation(GuiGraphics g, net.minecraft.world.entity.player.Player player) {
        float value = player.getFoodData().getSaturationLevel();
        int y = g.guiHeight() - (player.getAirSupply() < player.getMaxAirSupply() ? 59 : 49);
        for (int i = 0; i < 10; i++) {
            int x = g.guiWidth() / 2 + 82 - i * 8;
            icon(g, "hud/food_empty", x, y, 0xFFFFFFFF);
            if (value >= i * 2 + 2) icon(g, "hud/food_full", x, y, 0xFFFFDD33);
            else if (value > i * 2) icon(g, "hud/food_half", x, y, 0xFFFFDD33);
        }
    }

    private static void icon(GuiGraphics g, String name, int x, int y, int color) {
        g.blitSprite(RenderPipelines.GUI_TEXTURED, Identifier.withDefaultNamespace(name), x, y, 9, 9, color);
    }

    private static void put(GuiGraphics g, Item icon, String value) {
        if (cy > g.guiHeight() - 60) {
            cy = 4;
            cx += 92;
        }
        g.renderItem(new ItemStack(icon), cx, cy);
        line(g, value, cx + 19, cy + 4);
        cy += 18;
    }

    /** Ikona, nazwa i odległość w kierunku zapisanego miejsca, widoczne także zza bloków. */
    private static void waypoint(GuiGraphics g, float partial) {
        String dim = Minecraft.getInstance().level.dimension().toString();
        for (Waypoint p : Waypoint.all()) {
            if (p.dimension.equals(dim)) marker(g, p, partial);
        }
    }

    private static void marker(GuiGraphics g, Waypoint p, float partial) {        Minecraft mc = Minecraft.getInstance();
        var d = new Vec3(p.x + 0.5, p.y + 1.0, p.z + 0.5).subtract(mc.player.getEyePosition(partial));
        var forward = mc.player.getViewVector(partial);
        double yaw = Math.toRadians(mc.player.getViewYRot(partial));
        var right = new Vec3(-Math.cos(yaw), 0, -Math.sin(yaw));
        var up = right.cross(forward);
        double depth = d.dot(forward);
        double focal = g.guiHeight() / 2.0 / Math.tan(Math.toRadians(mc.options.fov().get()) / 2);
        int w = g.guiWidth(), h = g.guiHeight();
        double x = w / 2.0 + d.dot(right) / Math.max(depth, 0.1) * focal;
        double y = h / 2.0 - d.dot(up) / Math.max(depth, 0.1) * focal;
        if (depth <= 0) x = d.dot(right) > 0 ? w : 0;
        int sx = (int) Math.max(30, Math.min(w - 30, x));
        int sy = (int) Math.max(20, Math.min(h - 70, y));
        g.renderItem(new ItemStack(Waypoint.ICONS[p.icon]), sx - 8, sy - 18);
        g.drawCenteredString(mc.font, p.name, sx, sy, 0xFFFFFF55);
        g.drawCenteredString(mc.font, (int) d.length() + " m", sx, sy + 10, 0xFFFFFFFF);
    }

    private static void key(GuiGraphics g, KeyMapping key, String name, int x, int y) {
        g.fill(x, y, x + 18, y + 18, key.isDown() ? 0xCC55FF55 : 0x88000000);
        g.drawCenteredString(Minecraft.getInstance().font, name, x + 9, y + 5, 0xFFFFFFFF);
    }

    private static void line(GuiGraphics g, String text, int x, int y) {
        g.drawString(Minecraft.getInstance().font, text, x, y, 0xFFFFFFFF);
    }
}
