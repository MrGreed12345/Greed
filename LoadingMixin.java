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
        Logo.galaxy(g, w, h);
        Logo.full(g, w/2, h/2 - 80, 4, 6);
        g.fill(w/2 - 100, h/2 + 46, w/2 + 100, h/2 + 50, 0xFF2A2210);
        g.fill(w/2 - 100, h/2 + 46, w/2 - 100 + (int)(200 * currentProgress), h/2 + 50, Logo.GOLD);
    }
}
