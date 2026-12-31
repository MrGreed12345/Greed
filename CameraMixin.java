package greed.mixin;
import greed.Greed;
import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
@Mixin(Camera.class)
public class CameraMixin {
    @ModifyArg(method = "setup", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;setRotation(FF)V"), index = 0)
    private float yaw(float v) { greed.Hooks.ran("Camera"); return Greed.looking ? v + Greed.lookYaw : v; }
    @ModifyArg(method = "setup", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;setRotation(FF)V"), index = 1)
    private float pitch(float v) { return Greed.looking ? Math.max(-90, Math.min(90, v + Greed.lookPitch)) : v; }
}
