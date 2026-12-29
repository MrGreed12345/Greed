package greed.mixin;
import greed.*;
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
        g.fill(0, 0, w, h, 0xFF07070B);
        Logo.draw(g, w/2, h/2 - 30, 8);
        g.fill(w/2 - 100, h/2 + 30, w/2 + 100, h/2 + 34, 0xFF222230);
        g.fill(w/2 - 100, h/2 + 30, w/2 - 100 + (int)(200 * currentProgress), h/2 + 34, Config.accentColor());
    }
}
