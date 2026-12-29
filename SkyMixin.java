package greed.mixin;
import greed.Config;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SkyRenderer;
import net.minecraft.client.renderer.state.SkyRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(SkyRenderer.class)
public class SkyMixin {
    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void sky(ClientLevel level, float pt, Camera cam, SkyRenderState state, CallbackInfo ci) {
        if (Config.c.sky != 0) state.skyColor = 0xFF000000 | Config.SKIES[Math.floorMod(Config.c.sky, 7)];
    }
}
