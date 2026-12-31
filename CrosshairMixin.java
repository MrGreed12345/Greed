package greed.mixin;
import greed.*;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(Gui.class)
public class CrosshairMixin {
    @Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true)
    private void crosshair(GuiGraphics g, DeltaTracker d, CallbackInfo ci) { greed.Hooks.ran("Crosshair");
        if (!Config.c.customCross || !Minecraft.getInstance().options.getCameraType().isFirstPerson()) return;
        CrosshairScreen.cross(g, g.guiWidth() / 2, g.guiHeight() / 2, Config.c.crossSize);
        ci.cancel();
    }
}
