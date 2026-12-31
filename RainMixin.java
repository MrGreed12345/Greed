package greed.mixin;
import greed.Config;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(Level.class)
public class RainMixin {
    @Inject(method = "getRainLevel", at = @At("HEAD"), cancellable = true)
    private void rain(float pt, CallbackInfoReturnable<Float> cir) {
        if ((Object)this instanceof ClientLevel) greed.Hooks.ran("Rain");
        if (Config.c.on.contains("No Rain") && (Object)this instanceof ClientLevel) cir.setReturnValue(0f);
    }
}
