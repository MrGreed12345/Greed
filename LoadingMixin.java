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
        Art.draw(g, "greed_loading", w, h);
        int[] r = Art.rect(w, h);
        int y = r[1] + 632 * r[3] / 650, half = 130 * r[2] / 1290;
        g.fill(w/2 - half, y, w/2 + half, y + 4, 0xFF2A2210);
        g.fill(w/2 - half, y, w/2 - half + (int)(2 * half * currentProgress), y + 4, 0xFFFFC300);
    }
}
