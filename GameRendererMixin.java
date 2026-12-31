package greed.mixin;
import greed.Config;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void fov(Camera cam, float pt, boolean world, CallbackInfoReturnable<Float> cir) { greed.Hooks.ran("FOV");
        if (world) cir.setReturnValue((float)Math.min(170, cir.getReturnValueF() * Config.c.fov * (greed.Extras.zoom ? 1 / Config.c.zoomAmount : 1)));
    }
}
