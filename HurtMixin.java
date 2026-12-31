package greed.mixin;
import greed.*;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(GameRenderer.class)
public class HurtMixin {
    @Inject(method = "bobHurt", at = @At("HEAD"), cancellable = true)
    private void hurt(CallbackInfo ci) { Hooks.ran("HurtCam"); if (Config.c.on.contains("No Hurt Camera")) ci.cancel(); }
}
