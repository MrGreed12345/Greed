package greed.mixin;
import greed.Config;
import net.minecraft.client.renderer.fog.FogRenderer;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
@Mixin(FogRenderer.class)
public class FogMixin {
    @ModifyVariable(method = "updateBuffer", at = @At("HEAD"), argsOnly = true, ordinal = 1)
    private float envEnd(float v) { return (float)(v * Config.c.fog); }
    @ModifyVariable(method = "updateBuffer", at = @At("HEAD"), argsOnly = true, ordinal = 3)
    private float distEnd(float v) { return (float)(v * Config.c.fog); }
    @ModifyVariable(method = "updateBuffer", at = @At("HEAD"), argsOnly = true)
    private Vector4f color(Vector4f v) {
        if (Config.c.sky == 0) return v;
        int s = Config.SKIES[Math.floorMod(Config.c.sky, 7)];
        return new Vector4f((s >> 16 & 255)/255f, (s >> 8 & 255)/255f, (s & 255)/255f, v.w);
    }
}
