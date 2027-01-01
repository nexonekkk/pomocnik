package pl.pomocnik;

import java.util.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public class MenuScreen extends Screen {
    private static final int PER_PAGE = 24;
    private final Map<Button, Feature> buttons = new LinkedHashMap<>();
    private long opened = System.currentTimeMillis();
    private String query = "";
    private int page;

    public MenuScreen() { super(Component.literal("Pomocnik")); }

    @Override
    protected void init() {
        buttons.clear();
        EditBox search = new EditBox(font, width / 2 - 90, 20, 180, 16, Component.literal("Szukaj"));
        search.setHint(Component.literal("Wpisz nazwę moda..."));
        search.setValue(query);
        search.setResponder(text -> {
            if (text.equals(query)) return;
            query = text;
            page = 0;
            rebuildWidgets();
        });
        addRenderableWidget(search);
        setInitialFocus(search);

        List<Feature> found = Arrays.stream(Feature.values())
                .filter(f -> f.label.toLowerCase().contains(query.toLowerCase())).toList();
        int pages = Math.max(1, (found.size() + PER_PAGE - 1) / PER_PAGE);
        int from = page * PER_PAGE;
        for (int i = 0; from + i < found.size() && i < PER_PAGE; i++) {
            Feature f = found.get(from + i);
            Button b = Button.builder(text(f), btn -> {
                if (f == Feature.WAYPOINT) {
                    minecraft.setScreen(new WaypointScreen());
                    return;
                }
                if (f == Feature.PACKS) {
                    minecraft.setScreen(new PackScreen());
                    return;
                }
                f.enabled = !f.enabled;
                Feature.save();
                btn.setMessage(text(f));
            }).bounds(column(i), 42 + (i / 3) * 20, 104, 18).build();
            b.active = f.allowed();
            buttons.put(addRenderableWidget(b), f);
        }
        addRenderableWidget(Button.builder(Component.literal("Strona " + (page + 1) + "/" + pages + " ▶"), b -> {
            page = (page + 1) % pages;
            opened = System.currentTimeMillis();
            rebuildWidgets();
        }).bounds(width / 2 - 104, 208, 100, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Zamknij"), b -> onClose())
                .bounds(width / 2 + 4, 208, 100, 20).build());
    }

    private int column(int i) { return width / 2 - 158 + (i % 3) * 106; }

    private static Component text(Feature f) {
        String mark = (f == Feature.WAYPOINT || f == Feature.PACKS) ? "§e➤ " : !f.allowed() ? "§7✖ " : f.enabled ? "§a✔ " : "§c○ ";
        return Component.literal("    " + mark + "§r" + f.label);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        long now = System.currentTimeMillis();
        int i = 0;
        for (Button b : buttons.keySet()) {
            float t = Math.max(0, Math.min(1, (now - opened - (i / 3) * 40) / 300f));
            float left = (1 - t) * (1 - t) * (1 - t);
            b.setX(column(i) + (int) ((i % 3 == 0 ? -1 : 1) * left * width / 2));
            i++;
        }
        super.render(g, mouseX, mouseY, delta);
        buttons.forEach((b, f) -> g.renderItem(new ItemStack(f.icon), b.getX() + 3, b.getY() + 1));
        int color = java.awt.Color.HSBtoRGB((now % 4000) / 4000f, 0.6f, 1f);
        g.drawCenteredString(font, title, width / 2, 8, color);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
