package pl.pomocnik;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public class MenuScreen extends Screen {
    private final List<Button> buttons = new ArrayList<>();
    private final long opened = System.currentTimeMillis();

    public MenuScreen() { super(Component.literal("✦ Pomocnik ✦")); }

    @Override
    protected void init() {
        buttons.clear();
        for (Feature f : Feature.values()) {
            int i = f.ordinal();
            Button b = Button.builder(text(f), btn -> {
                if (f == Feature.WAYPOINT) {
                    minecraft.setScreen(new WaypointScreen());
                    return;
                }
                f.enabled = !f.enabled;
                btn.setMessage(text(f));
            }).bounds(columnX(i), 30 + (i / 3) * 20, 104, 18).build();
            b.active = f.allowed();
            buttons.add(addRenderableWidget(b));
        }
        addRenderableWidget(Button.builder(Component.literal("Zamknij"), b -> onClose())
                .bounds(width / 2 - 50, 214, 100, 20).build());
    }

    private int columnX(int i) { return width / 2 - 158 + (i % 3) * 106; }

    private static Component text(Feature f) {
        String mark = f == Feature.WAYPOINT ? "§e➤ " : !f.allowed() ? "§7✖ " : f.enabled ? "§a✔ " : "§c○ ";
        return Component.literal("    " + mark + "§r" + f.label);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        long now = System.currentTimeMillis();
        // przyciski wsuwają się z boków, jeden rząd po drugim
        for (int i = 0; i < buttons.size(); i++) {
            float t = Math.max(0, Math.min(1, (now - opened - (i / 3) * 40) / 300f));
            float left = (1 - t) * (1 - t) * (1 - t);
            int side = i % 3 == 0 ? -1 : 1;
            buttons.get(i).setX(columnX(i) + (int) (side * left * width / 2));
        }
        super.render(g, mouseX, mouseY, delta);
        for (Feature f : Feature.values()) {
            Button b = buttons.get(f.ordinal());
            int jump = b.isHovered() ? (int) (Math.abs(Math.sin(now / 150.0)) * 3) : 0;
            g.renderItem(new ItemStack(f.icon), b.getX() + 3, b.getY() + 1 - jump);
        }
        int color = java.awt.Color.HSBtoRGB((now % 4000) / 4000f, 0.6f, 1f);
        g.drawCenteredString(font, title, width / 2, 12, color);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
