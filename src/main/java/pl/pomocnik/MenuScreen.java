package pl.pomocnik;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class MenuScreen extends Screen {
    public MenuScreen() { super(Component.literal("Pomocnik")); }

    @Override
    protected void init() {
        int y = 30;
        for (Feature f : Feature.values()) {
            Button button = Button.builder(text(f), b -> {
                f.enabled = !f.enabled;
                b.setMessage(text(f));
            }).bounds(width / 2 - 110, y, 220, 20).build();
            button.active = f.allowed();
            addRenderableWidget(button);
            y += 22;
        }
        addRenderableWidget(Button.builder(Component.literal("Zamknij"), b -> onClose())
                .bounds(width / 2 - 50, y + 4, 100, 20).build());
    }

    private static Component text(Feature f) {
        String state = !f.allowed() ? "tylko własny świat" : f.enabled ? "WŁ." : "WYŁ.";
        return Component.literal(f.label + ": " + state);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        g.drawCenteredString(font, title, width / 2, 12, 0xFFFFFFFF);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
