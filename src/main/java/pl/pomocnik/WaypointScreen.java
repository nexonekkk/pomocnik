package pl.pomocnik;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public class WaypointScreen extends Screen {
    private EditBox name;
    private int icon;

    public WaypointScreen() { super(Component.literal("Znacznik")); }

    @Override
    protected void init() {

        String typed = name != null ? name.getValue() : "Dom";
        name = new EditBox(font, width / 2 - 80, 50, 160, 20, Component.literal("Nazwa"));
        name.setMaxLength(20);
        name.setValue(typed);
        addRenderableWidget(name);
        for (int i = 0; i < Waypoint.ICONS.length; i++) {
            int n = i;
            addRenderableWidget(Button.builder(Component.empty(), b -> icon = n)
                    .bounds(width / 2 - 95 + i * 24, 90, 22, 22).build());
        }
        addRenderableWidget(Button.builder(Component.literal("Dodaj w tym miejscu"), b -> {
            Waypoint.save(name.getValue().strip(), icon);
            onClose();
        }).bounds(width / 2 - 80, 130, 160, 20).build());
        int n = 0;
        for (Waypoint w : Waypoint.all()) {
            if (n == 8) break;
            addRenderableWidget(Button.builder(Component.literal("✖ " + w.name), b -> {
                Waypoint.remove(w.key);
                rebuildWidgets();
            }).bounds(width / 2 - 154 + (n % 4) * 78, 156 + (n / 4) * 22, 74, 20).build());
            n++;
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        g.drawCenteredString(font, "Nazwij miejsce i wybierz obrazek", width / 2, 30, 0xFFFFFFFF);
        for (int i = 0; i < Waypoint.ICONS.length; i++) {
            int x = width / 2 - 95 + i * 24;
            if (i == icon) g.fill(x, 113, x + 22, 116, 0xFF55FF55);
            g.renderItem(new ItemStack(Waypoint.ICONS[i]), x + 3, 93);
        }
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
