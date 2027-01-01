package pl.pomocnik;

import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Włączanie i wyłączanie paczek z folderu resourcepacks. */
public class PackScreen extends Screen {
    private static final int PER_PAGE = 7;
    private int page;

    public PackScreen() { super(Component.literal("Texturepacki")); }

    @Override
    protected void init() {
        var repo = minecraft.getResourcePackRepository();
        repo.reload();
        List<String> ids = repo.getAvailableIds().stream().filter(id -> id.startsWith("file/")).sorted().toList();
        int pages = Math.max(1, (ids.size() + PER_PAGE - 1) / PER_PAGE);
        if (page >= pages) page = 0;
        for (int i = 0; i < PER_PAGE && page * PER_PAGE + i < ids.size(); i++) {
            String id = ids.get(page * PER_PAGE + i);
            boolean on = repo.getSelectedIds().contains(id);
            String label = (on ? "§a✔ " : "§c○ ") + "§r" + id.substring(5);
            addRenderableWidget(Button.builder(Component.literal(label), b -> {
                if (on) repo.removePack(id);
                else repo.addPack(id);
                // zapisuje wybór w opcjach i przeładowuje tekstury
                minecraft.options.updateResourcePacks(repo);
                rebuildWidgets();
            }).bounds(width / 2 - 130, 32 + i * 22, 260, 20).build());
        }
        addRenderableWidget(Button.builder(Component.literal("Strona " + (page + 1) + "/" + pages + " ▶"), b -> {
            page++;
            rebuildWidgets();
        }).bounds(width / 2 - 104, 208, 100, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Wróć"), b -> minecraft.setScreen(new MenuScreen()))
                .bounds(width / 2 + 4, 208, 100, 20).build());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        g.drawCenteredString(font, title, width / 2, 12, 0xFFFFFFFF);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
