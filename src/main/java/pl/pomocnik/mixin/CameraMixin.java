package pl.pomocnik.mixin;

import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;
import pl.pomocnik.Pomocnik;

@Mixin(Camera.class)
public class CameraMixin {
    @ModifyArgs(method = "setup", require = 0,
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;setRotation(FF)V", ordinal = 0))
    private void pomocnik$rotate0(Args args) {
        pomocnik$apply(args);
    }

    @ModifyArgs(method = "setup", require = 0,
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;setRotation(FF)V", ordinal = 1))
    private void pomocnik$rotate1(Args args) {
        pomocnik$apply(args);
    }

    // 0 to jazda wagonikiem, 1 to zwykły widok
    private static void pomocnik$apply(Args args) {
        if (Pomocnik.freelook()) {
            args.set(0, (float) args.get(0) + Pomocnik.lookYaw);
            args.set(1, Math.max(-90f, Math.min(90f, (float) args.get(1) + Pomocnik.lookPitch)));
        }
    }
}
