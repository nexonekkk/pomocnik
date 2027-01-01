package pl.pomocnik.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.pomocnik.Pomocnik;

@Mixin(Entity.class)
public class EntityMixin {
    // mysz obraca samą kamerę zamiast postaci
    @Inject(method = "turn", at = @At("HEAD"), cancellable = true, require = 0)
    private void pomocnik$turn(double x, double y, CallbackInfo ci) {
        if ((Object) this == Minecraft.getInstance().player && Pomocnik.freelook()) {
            Pomocnik.lookYaw += (float) x * 0.15f;
            Pomocnik.lookPitch = Math.max(-90, Math.min(90, Pomocnik.lookPitch + (float) y * 0.15f));
            ci.cancel();
        }
    }
}
