package vis.mixin;

import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vis.Mod;
import vis.Visual;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void vis$zoom(CallbackInfoReturnable<Float> cir) {
        if (Mod.ZOOM.on && Visual.zooming()) cir.setReturnValue(cir.getReturnValueF() / 4f);
    }

    @Inject(method = "tiltViewWhenHurt", at = @At("HEAD"), cancellable = true)
    private void vis$noHurtCam(CallbackInfo ci) {
        if (Mod.NO_HURT_CAM.on) ci.cancel();
    }
}
