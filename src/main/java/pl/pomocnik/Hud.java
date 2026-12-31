package pl.pomocnik;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public final class Hud {
    private static final EquipmentSlot[] ARMOR = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    private static final EquipmentSlot[] ALL = {
            EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND,
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

    public static void render(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;
        int y = 6;
        if (Feature.COORDS.active()) {
            String dir = switch (mc.player.getDirection()) {
                case NORTH -> "północ";
                case SOUTH -> "południe";
                case EAST -> "wschód";
                case WEST -> "zachód";
                default -> "";
            };
            var p = mc.player.blockPosition();
            y = line(g, "XYZ: " + p.getX() + " " + p.getY() + " " + p.getZ() + " (" + dir + ")", y);
        }
        if (Feature.FPS.active()) y = line(g, "FPS: " + mc.getFps(), y);
        if (Feature.CLOCK.active()) {
            long t = (mc.level.getDayTime() + 6000) % 24000;
            y = line(g, String.format("Godzina: %02d:%02d", t / 1000, (t % 1000) * 60 / 1000), y);
        }
        if (Feature.LIGHT.active()) {
            y = line(g, "Światło (blok): " + mc.level.getBrightness(
                    net.minecraft.world.level.LightLayer.BLOCK, mc.player.blockPosition()), y);
        }
        if (Feature.ARMOR.active()) {
            for (EquipmentSlot slot : ARMOR) {
                ItemStack s = mc.player.getItemBySlot(slot);
                if (s.isEmpty() || !s.isDamageableItem()) continue;
                g.renderItem(s, 6, y);
                line(g, (s.getMaxDamage() - s.getDamageValue()) + "/" + s.getMaxDamage(), 26, y + 4);
                y += 18;
            }
        }
        // tylko byt pod celownikiem: bez patrzenia przez ściany
        if (Feature.TARGET_INFO.active() && mc.crosshairPickEntity instanceof LivingEntity target
                && !target.isInvisibleTo(mc.player)) {
            int x = g.guiWidth() / 2 - 54;
            String hp = String.format("%s  ❤ %.1f / %.1f", target.getName().getString(),
                    (target.getHealth() + target.getAbsorptionAmount()) / 2, target.getMaxHealth() / 2);
            g.drawCenteredString(mc.font, hp, g.guiWidth() / 2, 20, 0xFFFF5555);
            for (EquipmentSlot slot : ALL) {
                ItemStack s = target.getItemBySlot(slot);
                if (!s.isEmpty()) {
                    g.renderItem(s, x, 32);
                    g.renderItemDecorations(mc.font, s, x, 32);
                }
                x += 18;
            }
        }
    }

    private static int line(GuiGraphics g, String text, int y) {
        line(g, text, 6, y);
        return y + 11;
    }

    private static void line(GuiGraphics g, String text, int x, int y) {
        g.drawString(Minecraft.getInstance().font, text, x, y, 0xFFFFFFFF);
    }
}
