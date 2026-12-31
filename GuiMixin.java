package greed.mixin;
import greed.Config;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(Gui.class)
public class GuiMixin {
    @Inject(method = "renderItemHotbar", at = @At("HEAD"))
    private void hotbarStart(GuiGraphics g, DeltaTracker d, CallbackInfo ci) { greed.Hooks.ran("Hotbar"); g.pose().pushMatrix(); g.pose().translate(Config.c.hotbarX, Config.c.hotbarY); }
    @Inject(method = "renderItemHotbar", at = @At("RETURN"))
    private void hotbarEnd(GuiGraphics g, DeltaTracker d, CallbackInfo ci) { g.pose().popMatrix(); }
    @Inject(method = "renderEffects", at = @At("HEAD"))
    private void fxStart(GuiGraphics g, DeltaTracker d, CallbackInfo ci) { greed.Hooks.ran("Effects"); g.pose().pushMatrix(); g.pose().translate(Config.c.effectsX, Config.c.effectsY); }
    @Inject(method = "renderEffects", at = @At("RETURN"))
    private void fxEnd(GuiGraphics g, DeltaTracker d, CallbackInfo ci) { g.pose().popMatrix(); }
}
