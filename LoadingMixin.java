package greed.mixin;
import greed.Art;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.LoadingOverlay;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(LoadingOverlay.class)
public class LoadingMixin {
    @Shadow private float currentProgress;
    @Inject(method = "render", at = @At("TAIL"))
    private void greed(GuiGraphics g, int mx, int my, float d, CallbackInfo ci) {
        int w = g.guiWidth(), h = g.guiHeight();
        g.fill(0, 0, w, h, 0xFF121215);
        Art.logo(g, w / 2, h / 2 - 72);
        g.fill(w / 2 - 80, h / 2 + 58, w / 2 + 80, h / 2 + 60, 0xFF2C2C32);
        g.fill(w / 2 - 80, h / 2 + 58, w / 2 - 80 + (int)(160 * currentProgress), h / 2 + 60, 0xFFD9AA35);
    }
}
