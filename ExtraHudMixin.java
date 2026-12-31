package greed.mixin;
import greed.*;
import net.minecraft.client.gui.Gui;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(Gui.class)
public class ExtraHudMixin {
    @Inject(method = "renderScoreboardSidebar", at = @At("HEAD"), cancellable = true)
    private void scoreboard(CallbackInfo ci) { Hooks.ran("Scoreboard"); if (Config.c.on.contains("Hide Scoreboard")) ci.cancel(); }
}
