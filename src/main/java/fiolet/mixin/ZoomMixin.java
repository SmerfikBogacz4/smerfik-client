package fiolet.mixin;

import fiolet.Fiolet;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class ZoomMixin {
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void zoom(Camera camera, float delta, boolean changing, CallbackInfoReturnable<Float> cir) {
        if (Fiolet.ON[4] && Fiolet.zoom.isPressed()) cir.setReturnValue(cir.getReturnValue() / 4f);
    }
}
