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
        Waypoint old = Waypoint.get();
        String typed = name != null ? name.getValue() : old != null ? old.name : "Dom";
        if (name == null && old != null) icon = old.icon;
        name = new EditBox(font, width / 2 - 80, 50, 160, 20, Component.literal("Nazwa"));
        name.setMaxLength(20);
        name.setValue(typed);
        addRenderableWidget(name);
        for (int i = 0; i < Waypoint.ICONS.length; i++) {
            int n = i;
            addRenderableWidget(Button.builder(Component.empty(), b -> icon = n)
                    .bounds(width / 2 - 95 + i * 24, 90, 22, 22).build());
        }
        addRenderableWidget(Button.builder(Component.literal("Zapisz w tym miejscu"), b -> {
            Waypoint.save(name.getValue().strip(), icon);
            onClose();
        }).bounds(width / 2 - 80, 130, 160, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Usuń znacznik"), b -> {
            Waypoint.remove();
            onClose();
        }).bounds(width / 2 - 80, 154, 160, 20).build());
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
