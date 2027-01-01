package pl.pomocnik;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.social.SocialInteractionsScreen;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import org.lwjgl.glfw.GLFW;

public class Pomocnik implements ClientModInitializer {
    private boolean comboWasDown;
    private Integer oldFov;
    public static float lookYaw, lookPitch;

    public static boolean freelook() {
        return Feature.FREELOOK.active() && !Minecraft.getInstance().options.getCameraType().isFirstPerson();
    }

    // zoom w zakresie zwykłego suwaka FOV (najmniej 30)
    private void zoom(Minecraft mc) {
        boolean held = Feature.ZOOM.enabled && mc.screen == null
                && InputConstants.isKeyDown(mc.getWindow(), GLFW.GLFW_KEY_C);
        if (held && oldFov == null) {
            oldFov = mc.options.fov().get();
            mc.options.fov().set(30);
        } else if (!held && oldFov != null) {
            mc.options.fov().set(oldFov);
            oldFov = null;
        }
    }

    @Override
    public void onInitializeClient() {
        Feature.load();
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("pomocnik", "hud"), Hud::render);
    }

    /** Funkcje dające przewagę działają tylko we własnym świecie (także udostępnionym w LAN). */
    public static boolean ownWorld() {
        return Minecraft.getInstance().hasSingleplayerServer();
    }

    private void tick(Minecraft mc) {
        boolean combo = InputConstants.isKeyDown(mc.getWindow(), GLFW.GLFW_KEY_O)
                && InputConstants.isKeyDown(mc.getWindow(), GLFW.GLFW_KEY_P);
        // P otwiera domyślnie ekran interakcji społecznych, więc go też zastępujemy
        if (combo && !comboWasDown && mc.player != null
                && (mc.screen == null || mc.screen instanceof SocialInteractionsScreen)) {
            mc.setScreen(new MenuScreen());
        }
        comboWasDown = combo;
        nightVision(mc);
        brightness(mc);
        zoom(mc);
        if (!freelook()) lookYaw = lookPitch = 0;
    }

    // zwykły suwak jasności z ustawień gry, najwyżej 100%
    private void brightness(Minecraft mc) {
        if (Feature.BRIGHT.enabled && Feature.savedGamma == null) {
            Feature.savedGamma = mc.options.gamma().get();
            Feature.save();
            mc.options.gamma().set(1.0);
        } else if (!Feature.BRIGHT.enabled && Feature.savedGamma != null) {
            mc.options.gamma().set(Feature.savedGamma);
            Feature.savedGamma = null;
            Feature.save();
        }
    }

    private void nightVision(Minecraft mc) {
        if (mc.player == null) return;
        MobEffectInstance current = mc.player.getEffect(MobEffects.NIGHT_VISION);
        // nasz efekt rozpoznajemy po nieskończonym czasie i braku cząsteczek
        boolean ours = current != null && current.isInfiniteDuration() && !current.isVisible();
        // mocniejsza jasność tylko we własnym świecie; na serwerach zostaje suwak 100%
        boolean wanted = Feature.NIGHT_VISION.active() || (Feature.BRIGHT.enabled && ownWorld());
        if (wanted && current == null) {
            mc.player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION,
                    MobEffectInstance.INFINITE_DURATION, 0, false, false, false));
        } else if (!wanted && ours) {
            mc.player.removeEffect(MobEffects.NIGHT_VISION);
        }
    }
}
