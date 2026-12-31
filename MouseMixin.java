package greed.mixin;
import greed.Greed;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
@Mixin(MouseHandler.class)
public class MouseMixin {
    @Redirect(method = "turnPlayer", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;turn(DD)V"))
    private void look(LocalPlayer p, double x, double y) { greed.Hooks.ran("Mouse");
        if (!Greed.looking) { p.turn(x, y); return; }
        Greed.lookYaw += (float)x * 0.15f;
        Greed.lookPitch = Math.max(-90, Math.min(90, Greed.lookPitch + (float)y * 0.15f));
    }
}
